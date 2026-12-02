package ro.uvt.wellsync.service;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ro.uvt.wellsync.dto.CategoryResponseDto;
import ro.uvt.wellsync.dto.HabitDto;
import ro.uvt.wellsync.dto.HabitLogDto;
import ro.uvt.wellsync.dto.HabitLogResponseDto;
import ro.uvt.wellsync.dto.HabitResponseDto;
import ro.uvt.wellsync.model.Habit;
import ro.uvt.wellsync.model.HabitLog;
import ro.uvt.wellsync.repository.HabitLogRepository;
import ro.uvt.wellsync.repository.HabitRepository;
import ro.uvt.wellsync.repository.UserRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class HabitService {

    private static final int NAME_MAX_LENGTH = 60;
    private static final int DAILY_TARGET_MAX = 1000;

    private final HabitRepository habitRepository;
    private final HabitLogRepository habitLogRepository;
    private final UserRepository userRepository;

    public HabitService(HabitRepository habitRepository, HabitLogRepository habitLogRepository, UserRepository userRepository) {
        this.habitRepository = habitRepository;
        this.habitLogRepository = habitLogRepository;
        this.userRepository = userRepository;
    }

    public List<CategoryResponseDto> getCategories(UUID userId) {
        requireUser(userId);
        return habitRepository.findCategoriesByUserId(userId);
    }

    // Operation: Get all habits of a user for a specific day
    public List<HabitResponseDto> getHabits(UUID userId, LocalDate date) {
        requireUser(userId);
        LocalDate day = date != null ? date : LocalDate.now();

        List<Habit> habits = habitRepository.findByUserIdOrderByNameAsc(userId);
        if (habits.isEmpty()) {
            return List.of();
        }

        List<Integer> habitIds = habits.stream().map(Habit::getId).toList();
        Map<Integer, HabitLog> logsByHabit = habitLogRepository.findByHabitIdInAndCompletedDate(habitIds, day).stream()
                .collect(Collectors.toMap(HabitLog::getHabitId, Function.identity()));

        return habits.stream()
                .map(habit -> HabitResponseDto.fromHabit(habit, day, logsByHabit.get(habit.getId())))
                .toList();
    }

    // Operation: Create a new habit
    @Transactional
    public HabitResponseDto createHabit(UUID userId, HabitDto dto) {
        requireUser(userId);
        if (dto == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required.");
        }

        String name = validateName(dto.getName());
        int dailyTarget = dto.getDailyTarget() != null ? validateDailyTarget(dto.getDailyTarget()) : 1;
        if (dto.getCategoryId() != null) {
            validateCategory(dto.getCategoryId(), userId);
        }

        if (habitRepository.existsByUserIdAndNameIgnoreCase(userId, name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A habit with this name already exists.");
        }

        Habit habit = new Habit();
        habit.setUserId(userId);
        habit.setName(name);
        habit.setDailyTarget(dailyTarget);
        habit.setCategoryId(dto.getCategoryId());

        Habit saved = saveHabit(habit);
        return HabitResponseDto.fromHabit(saved, LocalDate.now(), null);
    }

    // Operation: Update data of a specific habit
    @Transactional
    public HabitResponseDto updateHabit(UUID userId, Integer habitId, HabitDto dto) {
        requireUser(userId);
        if (dto == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required.");
        }

        Habit habit = findOwnedHabit(habitId, userId);
        boolean changed = false;

        if (dto.getName() != null) {
            String name = validateName(dto.getName());
            if (!name.equalsIgnoreCase(habit.getName())
                    && habitRepository.existsByUserIdAndNameIgnoreCase(userId, name)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "A habit with this name already exists.");
            }
            habit.setName(name);
            changed = true;
        }

        if (dto.getDailyTarget() != null) {
            habit.setDailyTarget(validateDailyTarget(dto.getDailyTarget()));
            changed = true;
        }

        Integer categoryId = dto.getCategoryId();
        if (dto.isClearCategory() && categoryId != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Choose a category or clear it, but do not request both.");
        }
        if (categoryId != null) {
            validateCategory(categoryId, userId);
        }
        if (dto.isClearCategory() || categoryId != null) {
            habit.setCategoryId(categoryId);
            changed = true;
        }

        if (!changed) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No valid fields provided for update.");
        }

        Habit updated = saveHabit(habit);
        LocalDate today = LocalDate.now();
        HabitLog todayLog = habitLogRepository.findByHabitIdAndCompletedDate(updated.getId(), today).orElse(null);
        return HabitResponseDto.fromHabit(updated, today, todayLog);
    }

    // Operation: Delete a specific habit
    @Transactional
    public void deleteHabit(UUID userId, Integer habitId) {
        requireUser(userId);
        Habit habit = findOwnedHabit(habitId, userId);
        habitRepository.delete(habit);
    }

    @Transactional
    public HabitResponseDto advanceToday(UUID userId, Integer habitId, LocalDate date, boolean complete) {
        requireUser(userId);
        if (!LocalDate.now().equals(date)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The day has changed. Reload Today to log progress.");
        }

        Habit habit = habitRepository.lockByIdAndUserId(habitId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Habit not found: " + habitId));
        int target = habit.getDailyTarget();
        HabitLog log = habitLogRepository.advanceProgress(habitId, date, complete ? target : 1, target);
        return HabitResponseDto.fromHabit(habit, date, log);
    }

    // Operation: Check a habit for a day
    @Transactional
    public HabitLogResponseDto checkHabit(UUID userId, Integer habitId, HabitLogDto dto) {
        requireUser(userId);
        Habit habit = findOwnedHabit(habitId, userId);

        LocalDate today = LocalDate.now();
        LocalDate date = dto != null && dto.getDate() != null ? dto.getDate() : today;
        if (date.isAfter(today)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A habit cannot be checked for a future date.");
        }

        int amount = dto != null && dto.getAmount() != null ? dto.getAmount() : habit.getDailyTarget();
        if (amount < 1 || amount > habit.getDailyTarget()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Amount must be between 1 and the daily target (" + habit.getDailyTarget() + ").");
        }

        if (habitLogRepository.existsByHabitIdAndCompletedDate(habitId, date)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This habit is already checked for " + date + ".");
        }

        HabitLog log = new HabitLog();
        log.setHabitId(habitId);
        log.setCompletedDate(date);
        log.setCompletedAmount(amount);

        try {
            return HabitLogResponseDto.fromHabitLog(habitLogRepository.save(log));
        } catch (RuntimeException ex) {
            if (isDuplicateKey(ex)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "This habit is already checked for " + date + ".");
            }
            throw ex;
        }
    }

    // Operation: Uncheck a habit for a day
    @Transactional
    public void uncheckHabit(UUID userId, Integer habitId, LocalDate date) {
        requireUser(userId);
        findOwnedHabit(habitId, userId);

        HabitLog log = habitLogRepository.findByHabitIdAndCompletedDate(habitId, date)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Habit is not checked for " + date + "."));
        habitLogRepository.delete(log);
    }

    // userId is required until we have sessions
    void requireUser(UUID userId) {
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Parameter 'userId' is required.");
        }
        if (!userRepository.existsById(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + userId);
        }
    }

    // Habit must exist and belong to the user
    private Habit findOwnedHabit(Integer habitId, UUID userId) {
        return habitRepository.findByIdAndUserId(habitId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Habit not found: " + habitId));
    }

    private String validateName(String rawName) {
        String name = rawName != null ? rawName.trim() : "";
        if (name.isEmpty() || name.length() > NAME_MAX_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Habit name is required and must have at most " + NAME_MAX_LENGTH + " characters.");
        }
        return name;
    }

    private int validateDailyTarget(int dailyTarget) {
        if (dailyTarget < 1 || dailyTarget > DAILY_TARGET_MAX) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Daily target must be between 1 and " + DAILY_TARGET_MAX + ".");
        }
        return dailyTarget;
    }

    private void validateCategory(Integer categoryId, UUID userId) {
        if (!habitRepository.categoryBelongsToUser(categoryId, userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found: " + categoryId);
        }
    }

    private Habit saveHabit(Habit habit) {
        try {
            return habitRepository.save(habit);
        } catch (RuntimeException ex) {
            if (isDuplicateKey(ex)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "A habit with this name already exists.");
            }
            throw ex;
        }
    }

    // Checks if the error comes from a unique constraint
    private static boolean isDuplicateKey(Throwable ex) {
        for (Throwable t = ex; t != null; t = t.getCause()) {
            if (t instanceof DuplicateKeyException) {
                return true;
            }
        }
        return false;
    }
}
