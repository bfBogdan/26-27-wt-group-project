package ro.uvt.wellsync.text;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ro.uvt.wellsync.repository.HabitRepository;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class TextProgressService {
    private final HabitRepository habits;
    private final JdbcClient jdbc;

    public TextProgressService(HabitRepository habits, JdbcClient jdbc) {
        this.habits = habits;
        this.jdbc = jdbc;
    }

    @Transactional
    public void decreaseToday(UUID userId, int habitId, LocalDate date) {
        if (!LocalDate.now().equals(date)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The day has changed. Reload Today.");
        }

        int target = habits.lockByIdAndUserId(habitId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Habit not found: " + habitId))
                .getDailyTarget();

        int removed = jdbc.sql("""
                DELETE FROM habit_log WHERE habit_id = :habitId AND completed_date = :date
                AND LEAST(completed_amount, :target) <= 1
                """).param("habitId", habitId).param("date", date).param("target", target).update();
        if (removed == 0) {
            jdbc.sql("""
                    UPDATE habit_log SET completed_amount = LEAST(completed_amount, :target) - 1
                    WHERE habit_id = :habitId AND completed_date = :date
                    AND LEAST(completed_amount, :target) > 1
                    """).param("habitId", habitId).param("date", date).param("target", target).update();
        }
    }
}
