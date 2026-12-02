package ro.uvt.wellsync.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ro.uvt.wellsync.model.Habit;
import ro.uvt.wellsync.model.HabitLog;
import ro.uvt.wellsync.repository.HabitLogRepository;
import ro.uvt.wellsync.repository.HabitRepository;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class HabitCsvService {
    private static final String HEADER = "habit_id,date,amount";
    private final HabitService habitService;
    private final HabitRepository habits;
    private final HabitLogRepository logs;

    public HabitCsvService(HabitService habitService, HabitRepository habits, HabitLogRepository logs) {
        this.habitService = habitService;
        this.habits = habits;
        this.logs = logs;
    }

    public String exportHistory(UUID userId) {
        habitService.requireUser(userId);
        StringBuilder csv = new StringBuilder(HEADER).append("\r\n");
        for (HabitLog log : logs.findHistory(userId)) {
            csv.append(log.getHabitId()).append(',').append(log.getCompletedDate()).append(',')
                    .append(log.getCompletedAmount()).append("\r\n");
        }
        return csv.toString();
    }

    @Transactional
    public ImportReport importHistory(UUID userId, String csv) {
        habitService.requireUser(userId);
        List<String> lines = csv.replaceFirst("^\uFEFF", "").lines().toList();
        if (lines.isEmpty() || !String.join(",", fields(lines.getFirst())).equals(HEADER)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Expected CSV columns: " + HEADER + ".");
        }

        var ownedIds = habits.findByUserIdOrderByNameAsc(userId).stream()
                .map(Habit::getId).collect(Collectors.toSet());
        LocalDate today = LocalDate.now();
        List<RowIssue> issues = new ArrayList<>();
        int imported = 0;
        int skipped = 0;
        int invalid = 0;
        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).isBlank()) continue;
            int line = i + 1;
            String[] row = fields(lines.get(i));
            if (row.length != 3) {
                issues.add(new RowIssue(line, "Expected three columns."));
                invalid++;
                continue;
            }

            try {
                int habitId = Integer.parseInt(row[0]);
                LocalDate date = LocalDate.parse(row[1]);
                int amount = Integer.parseInt(row[2]);
                if (!ownedIds.contains(habitId)) {
                    issues.add(new RowIssue(line, "Habit ID does not match an existing habit for this user."));
                    invalid++;
                } else if (date.getYear() < 1 || date.isAfter(today) || amount < 0) {
                    issues.add(new RowIssue(line, "Use a past or current date and a nonnegative amount."));
                    invalid++;
                } else if (logs.importLog(userId, habitId, date, amount) == 1) {
                    imported++;
                } else {
                    issues.add(new RowIssue(line, "A log already exists for this habit and date, or the habit was removed."));
                    skipped++;
                }
            } catch (NumberFormatException | DateTimeParseException ex) {
                issues.add(new RowIssue(line, "Use integer habit IDs and amounts, and dates in YYYY-MM-DD format."));
                invalid++;
            }
        }
        return new ImportReport(imported, skipped, invalid, issues);
    }

    // These columns contain only IDs, dates, and amounts. Spreadsheet exports may quote them.
    private String[] fields(String line) {
        String[] parts = line.split(",", -1);
        for (int i = 0; i < parts.length; i++) {
            String field = parts[i].strip();
            if (field.length() >= 2 && field.charAt(0) == '"' && field.charAt(field.length() - 1) == '"') {
                field = field.substring(1, field.length() - 1);
            }
            parts[i] = field;
        }
        return parts;
    }

    public record RowIssue(int line, String message) {}
    public record ImportReport(int imported, int skipped, int invalid, List<RowIssue> issues) {}
}
