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

    List<HabitLog> findByHabitIdIn(Collection<Integer> habitIds);

    // Deletes only the check-in logs of habits owned by the given user
    @Modifying
    @Query("DELETE FROM habit_log WHERE habit_id IN (SELECT id FROM habit WHERE user_id = :userId)")
    void deleteAllByUserId(@Param("userId") UUID userId);
}
