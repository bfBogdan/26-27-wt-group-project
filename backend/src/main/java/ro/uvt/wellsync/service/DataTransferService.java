package ro.uvt.wellsync.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import ro.uvt.wellsync.dto.CsvExportRowDto;
import ro.uvt.wellsync.dto.ImportReportDto;
import ro.uvt.wellsync.dto.ImportRowErrorDto;
import ro.uvt.wellsync.model.Category;
import ro.uvt.wellsync.model.Habit;
import ro.uvt.wellsync.model.HabitLog;
import ro.uvt.wellsync.repository.CategoryRepository;
import ro.uvt.wellsync.repository.HabitLogRepository;
import ro.uvt.wellsync.repository.HabitRepository;
import ro.uvt.wellsync.repository.UserRepository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DataTransferService {

    private static final Logger log = LoggerFactory.getLogger(DataTransferService.class);

    private static final String CSV_HEADER = "habit_name,category_name,daily_target,completed_date,completed_amount";
    private static final List<String> CSV_HEADER_FIELDS = List.of(
            "habit_name", "category_name", "daily_target", "completed_date", "completed_amount"
    );
    private static final String LINE_BREAK = "\r\n";

    private static final int HABIT_NAME_MAX_LENGTH = 60;
    private static final int CATEGORY_NAME_MAX_LENGTH = 50;
    private static final int DAILY_TARGET_MAX = 1000;

    private static final String EXPORT_SQL = """
            SELECT h.name AS habit_name,
                   c.name AS category_name,
                   h.daily_target AS daily_target,
                   hl.completed_date AS completed_date,
                   hl.completed_amount AS completed_amount
            FROM habit_log hl
            JOIN habit h ON hl.habit_id = h.id
            LEFT JOIN category c ON h.category_id = c.id
            WHERE h.user_id = :userId
            ORDER BY hl.completed_date ASC, h.name ASC
            """;

    private final JdbcClient jdbcClient;
    private final UserRepository userRepository;
    private final HabitRepository habitRepository;
    private final HabitLogRepository habitLogRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionTemplate transactionTemplate;

    public DataTransferService(JdbcClient jdbcClient,
                               UserRepository userRepository,
                               HabitRepository habitRepository,
                               HabitLogRepository habitLogRepository,
                               CategoryRepository categoryRepository,
                               PlatformTransactionManager transactionManager) {
        this.jdbcClient = jdbcClient;
        this.userRepository = userRepository;
        this.habitRepository = habitRepository;
        this.habitLogRepository = habitLogRepository;
        this.categoryRepository = categoryRepository;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    // Operation: Export all activity history of a user as RFC-4180 CSV
    public byte[] exportCsv(UUID userId) {
        requireUser(userId);

        List<CsvExportRowDto> rows = jdbcClient.sql(EXPORT_SQL)
                .param("userId", userId)
                .query((rs, rowNum) -> new CsvExportRowDto(
                        rs.getString("habit_name"),
                        rs.getString("category_name"),
                        rs.getInt("daily_target"),
                        rs.getObject("completed_date", LocalDate.class),
                        rs.getInt("completed_amount")))
                .list();

        StringBuilder csv = new StringBuilder();
        csv.append(CSV_HEADER).append(LINE_BREAK);

        for (CsvExportRowDto row : rows) {
            csv.append(escapeCsv(row.getHabitName())).append(',')
                    .append(escapeCsv(row.getCategoryName())).append(',')
                    .append(row.getDailyTarget()).append(',')
                    .append(row.getCompletedDate()).append(',')
                    .append(row.getCompletedAmount()).append(LINE_BREAK);
        }

        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    // Operation: Import activity history from CSV with per-row validation and partial success
    public ImportReportDto importCsv(UUID userId, MultipartFile file) {
        requireUser(userId);
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A non-empty CSV file is required.");
        }

        String content;
        try {
            content = new String(file.getBytes(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unable to read the uploaded file.");
        }
        if (!content.isEmpty() && content.charAt(0) == '\uFEFF') {
            content = content.substring(1);
        }

        List<CsvRecord> records = parseCsv(content);

        int headerIndex = -1;
        for (int i = 0; i < records.size(); i++) {
            if (!records.get(i).isBlank()) {
                headerIndex = i;
                break;
            }
        }
        if (headerIndex < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CSV header is missing.");
        }
        if (!isValidHeader(records.get(headerIndex).fields)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Invalid CSV header. Expected: " + CSV_HEADER);
        }

        Map<String, Category> categoriesByName = categoryRepository.findByUserIdOrderByNameAsc(userId).stream()
                .collect(Collectors.toMap(category -> normalizeKey(category.getName()), Function.identity(), (a, b) -> a));
        Map<String, Habit> habitsByName = habitRepository.findByUserIdOrderByNameAsc(userId).stream()
                .collect(Collectors.toMap(habit -> normalizeKey(habit.getName()), Function.identity(), (a, b) -> a));

        int totalRows = 0;
        int importedCount = 0;
        List<ImportRowErrorDto> errors = new ArrayList<>();

        for (CsvRecord record : records.subList(headerIndex + 1, records.size())) {
            if (record.isBlank()) {
                continue;
            }
            totalRows++;
            try {
                ParsedRow row = validateRow(record.fields);
                ImportedRow result = transactionTemplate.execute(status ->
                        persistRow(userId, row, categoriesByName, habitsByName));
                if (result != null) {
                    if (result.categoryKey != null) {
                        categoriesByName.putIfAbsent(result.categoryKey, result.category);
                    }
                    habitsByName.putIfAbsent(result.habitKey, result.habit);
                }
                importedCount++;
            } catch (RowValidationException ex) {
                errors.add(new ImportRowErrorDto(record.lineNumber, ex.getMessage()));
            } catch (RuntimeException ex) {
                log.warn("Failed to import CSV row at line {}", record.lineNumber, ex);
                errors.add(new ImportRowErrorDto(record.lineNumber, "Could not import this row."));
            }
        }

        return new ImportReportDto(totalRows, importedCount, errors.size(), errors);
    }

    private ImportedRow persistRow(UUID userId, ParsedRow row,
                                   Map<String, Category> categoriesByName,
                                   Map<String, Habit> habitsByName) {
        String categoryKey = row.categoryName.isEmpty() ? null : normalizeKey(row.categoryName);
        Category category = categoryKey != null ? categoriesByName.get(categoryKey) : null;
        if (categoryKey != null && category == null) {
            Category created = new Category();
            created.setUserId(userId);
            created.setName(row.categoryName);
            category = categoryRepository.save(created);
        }

        String habitKey = normalizeKey(row.habitName);
        Habit habit = habitsByName.get(habitKey);
        if (habit == null) {
            Habit created = new Habit();
            created.setUserId(userId);
            created.setName(row.habitName);
            created.setDailyTarget(row.dailyTarget);
            created.setCategoryId(category != null ? category.getId() : null);
            habit = habitRepository.save(created);
        }

        Habit resolvedHabit = habit;
        HabitLog habitLog = habitLogRepository
                .findByHabitIdAndCompletedDate(resolvedHabit.getId(), row.completedDate)
                .orElseGet(() -> {
                    HabitLog created = new HabitLog();
                    created.setHabitId(resolvedHabit.getId());
                    created.setCompletedDate(row.completedDate);
                    return created;
                });
        habitLog.setCompletedAmount(row.completedAmount);
        habitLogRepository.save(habitLog);

        return new ImportedRow(categoryKey, category, habitKey, habit);
    }

    private ParsedRow validateRow(List<String> fields) {
        if (fields.size() != CSV_HEADER_FIELDS.size()) {
            throw new RowValidationException("Expected " + CSV_HEADER_FIELDS.size()
                    + " columns but found " + fields.size() + ".");
        }

        String habitName = fields.get(0).trim();
        if (habitName.isEmpty()) {
            throw new RowValidationException("habit_name is required.");
        }
        if (habitName.length() > HABIT_NAME_MAX_LENGTH) {
            throw new RowValidationException("habit_name must have at most " + HABIT_NAME_MAX_LENGTH + " characters.");
        }

        String categoryName = fields.get(1).trim();
        if (categoryName.length() > CATEGORY_NAME_MAX_LENGTH) {
            throw new RowValidationException("category_name must have at most " + CATEGORY_NAME_MAX_LENGTH + " characters.");
        }

        int dailyTarget = parseInt(fields.get(2).trim(), "daily_target");
        if (dailyTarget < 1 || dailyTarget > DAILY_TARGET_MAX) {
            throw new RowValidationException("daily_target must be between 1 and " + DAILY_TARGET_MAX + ".");
        }

        LocalDate completedDate;
        try {
            completedDate = LocalDate.parse(fields.get(3).trim());
        } catch (DateTimeParseException ex) {
            throw new RowValidationException("completed_date must be a valid ISO date (yyyy-MM-dd).");
        }
        if (completedDate.isAfter(LocalDate.now())) {
            throw new RowValidationException("completed_date cannot be in the future.");
        }

        int completedAmount = parseInt(fields.get(4).trim(), "completed_amount");
        if (completedAmount < 0 || completedAmount > dailyTarget) {
            throw new RowValidationException("completed_amount must be between 0 and daily_target.");
        }

        return new ParsedRow(habitName, categoryName, dailyTarget, completedDate, completedAmount);
    }

    private int parseInt(String raw, String column) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            throw new RowValidationException(column + " must be a valid integer.");
        }
    }

    private boolean isValidHeader(List<String> fields) {
        if (fields.size() != CSV_HEADER_FIELDS.size()) {
            return false;
        }
        for (int i = 0; i < CSV_HEADER_FIELDS.size(); i++) {
            if (!CSV_HEADER_FIELDS.get(i).equalsIgnoreCase(fields.get(i).trim())) {
                return false;
            }
        }
        return true;
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        boolean needsQuoting = value.indexOf(',') >= 0
                || value.indexOf('"') >= 0
                || value.indexOf('\n') >= 0
                || value.indexOf('\r') >= 0;
        if (!needsQuoting) {
            return value;
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private String normalizeKey(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    // userId is required until we have sessions
    private void requireUser(UUID userId) {
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Parameter 'userId' is required.");
        }
        if (!userRepository.existsById(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + userId);
        }
    }

    // Parses RFC-4180 style CSV, supporting quoted fields (commas, quotes and newlines inside quotes)
    private List<CsvRecord> parseCsv(String content) {
        List<CsvRecord> records = new ArrayList<>();
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        int line = 1;
        int recordStartLine = 1;
        int i = 0;

        while (i < content.length()) {
            char c = content.charAt(i);

            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < content.length() && content.charAt(i + 1) == '"') {
                        field.append('"');
                        i += 2;
                        continue;
                    }
                    inQuotes = false;
                    i++;
                    continue;
                }
                if (c == '\n') {
                    line++;
                }
                field.append(c);
                i++;
                continue;
            }

            if (c == '"' && field.length() == 0) {
                inQuotes = true;
                i++;
                continue;
            }
            if (c == ',') {
                fields.add(field.toString());
                field.setLength(0);
                i++;
                continue;
            }
            if (c == '\r' || c == '\n') {
                if (c == '\r' && i + 1 < content.length() && content.charAt(i + 1) == '\n') {
                    i++;
                }
                i++;
                fields.add(field.toString());
                field.setLength(0);
                records.add(new CsvRecord(recordStartLine, fields));
                fields = new ArrayList<>();
                line++;
                recordStartLine = line;
                continue;
            }
            field.append(c);
            i++;
        }

        if (field.length() > 0 || !fields.isEmpty()) {
            fields.add(field.toString());
            records.add(new CsvRecord(recordStartLine, fields));
        }

        return records;
    }

    private static final class CsvRecord {
        private final int lineNumber;
        private final List<String> fields;

        private CsvRecord(int lineNumber, List<String> fields) {
            this.lineNumber = lineNumber;
            this.fields = fields;
        }

        private boolean isBlank() {
            return fields.size() == 1 && fields.get(0).trim().isEmpty();
        }
    }

    private static final class ParsedRow {
        private final String habitName;
        private final String categoryName;
        private final int dailyTarget;
        private final LocalDate completedDate;
        private final int completedAmount;

        private ParsedRow(String habitName, String categoryName, int dailyTarget,
                          LocalDate completedDate, int completedAmount) {
            this.habitName = habitName;
            this.categoryName = categoryName;
            this.dailyTarget = dailyTarget;
            this.completedDate = completedDate;
            this.completedAmount = completedAmount;
        }
    }

    private static final class ImportedRow {
        private final String categoryKey;
        private final Category category;
        private final String habitKey;
        private final Habit habit;

        private ImportedRow(String categoryKey, Category category, String habitKey, Habit habit) {
            this.categoryKey = categoryKey;
            this.category = category;
            this.habitKey = habitKey;
            this.habit = habit;
        }
    }

    private static final class RowValidationException extends RuntimeException {
        private RowValidationException(String message) {
            super(message);
        }
    }
}
