package ro.uvt.wellsync.repository;

import org.springframework.data.repository.ListCrudRepository;
import ro.uvt.wellsync.model.HabitLog;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface HabitLogRepository extends ListCrudRepository<HabitLog, Integer> {

    Optional<HabitLog> findByHabitIdAndCompletedDate(Integer habitId, LocalDate completedDate);

    boolean existsByHabitIdAndCompletedDate(Integer habitId, LocalDate completedDate);

    List<HabitLog> findByHabitIdInAndCompletedDate(Collection<Integer> habitIds, LocalDate completedDate);
}
