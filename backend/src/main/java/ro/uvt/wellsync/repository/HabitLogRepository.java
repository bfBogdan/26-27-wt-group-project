package ro.uvt.wellsync.repository;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;
import ro.uvt.wellsync.model.HabitLog;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HabitLogRepository extends ListCrudRepository<HabitLog, Integer> {

    Optional<HabitLog> findByHabitIdAndCompletedDate(Integer habitId, LocalDate completedDate);

    boolean existsByHabitIdAndCompletedDate(Integer habitId, LocalDate completedDate);

    List<HabitLog> findByHabitIdInAndCompletedDate(Collection<Integer> habitIds, LocalDate completedDate);

    @Query("""
            INSERT INTO habit_log (habit_id, completed_date, completed_amount)
            VALUES (:habitId, :date, :step)
            ON CONFLICT (habit_id, completed_date) DO UPDATE SET completed_amount =
                CASE WHEN habit_log.completed_amount >= :target - :step THEN :target
                     ELSE habit_log.completed_amount + :step END
            RETURNING id, habit_id, completed_date, completed_amount
            """)
    HabitLog advanceProgress(@Param("habitId") Integer habitId, @Param("date") LocalDate date,
                             @Param("step") int step, @Param("target") int target);

    @Query("""
            SELECT l.id, l.habit_id, l.completed_date, l.completed_amount
            FROM habit_log l JOIN habit h ON h.id = l.habit_id
            WHERE h.user_id = :userId
            ORDER BY l.completed_date, l.habit_id
            """)
    List<HabitLog> findHistory(@Param("userId") UUID userId);

    @Modifying
    @Query("""
            INSERT INTO habit_log (habit_id, completed_date, completed_amount)
            SELECT id, :date, LEAST(:amount, daily_target)
            FROM habit WHERE id = :habitId AND user_id = :userId
            FOR SHARE
            ON CONFLICT (habit_id, completed_date) DO NOTHING
            """)
    int importLog(@Param("userId") UUID userId, @Param("habitId") int habitId,
                  @Param("date") LocalDate date, @Param("amount") int amount);
}
