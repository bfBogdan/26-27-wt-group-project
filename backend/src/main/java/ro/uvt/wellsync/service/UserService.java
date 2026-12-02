package ro.uvt.wellsync.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ro.uvt.wellsync.dto.UserDto;
import ro.uvt.wellsync.dto.UserResponseDto;
import ro.uvt.wellsync.model.User;
import ro.uvt.wellsync.repository.HabitLogRepository;
import ro.uvt.wellsync.repository.UserRepository;

import java.util.List;
import java.util.UUID;

@Service
public class UserService {

    private static final String EMAIL_REGEX = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";

    private final UserRepository userRepository;
    private final HabitLogRepository habitLogRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, HabitLogRepository habitLogRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.habitLogRepository = habitLogRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Operation: Get all users
    public List<UserResponseDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserResponseDto::fromUser)
                .toList();
    }

    // Operation: Get a specific user by id
    public UserResponseDto getUserById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + id));
        return UserResponseDto.fromUser(user);
    }

    // Operation: Create a new user
    @Transactional
    public UserResponseDto createUser(UserDto dto) {
        if (dto == null
                || dto.getEmail() == null || dto.getEmail().isBlank()
                || dto.getPassword() == null || dto.getPassword().length() < 8) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valid email and password (min 8 chars) are required.");
        }

        String normalizedEmail = dto.getEmail().trim().toLowerCase();
        if (!normalizedEmail.matches(EMAIL_REGEX)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid email format.");
        }

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists.");
        }

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));

        User saved = userRepository.save(user);
        return UserResponseDto.fromUser(saved);
    }

    // Operation: Update data of a specific user
    @Transactional
    public UserResponseDto updateUser(UUID id, UserDto dto) {
        if (dto == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required.");
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + id));

        boolean changed = false;

        if (dto.getEmail() != null && !dto.getEmail().isBlank()) {
            String normalizedEmail = dto.getEmail().trim().toLowerCase();
            if (!normalizedEmail.matches(EMAIL_REGEX)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid email format.");
            }
            if (!normalizedEmail.equals(user.getEmail())) {
                if (userRepository.existsByEmail(normalizedEmail)) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists.");
                }
                user.setEmail(normalizedEmail);
                changed = true;
            }
        }

        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            if (dto.getPassword().length() < 8) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password must have at least 8 characters.");
            }
            user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
            changed = true;
        }

        if (!changed) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No valid fields provided for update.");
        }

        User updated = userRepository.save(user);
        return UserResponseDto.fromUser(updated);
    }

    // Operation: Delete a specific user
    @Transactional
    public void deleteUser(UUID id) {
        if (!userRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + id);
        }
        userRepository.deleteById(id);
    }

    // Operation: Delete all check-in history of a specific user (keeps account, habits and categories)
    @Transactional
    public void deleteHistory(UUID id) {
        if (!userRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + id);
        }
        habitLogRepository.deleteAllByUserId(id);
    }
}