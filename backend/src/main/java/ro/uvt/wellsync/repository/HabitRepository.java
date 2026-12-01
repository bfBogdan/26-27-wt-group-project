package ro.uvt.wellsync.repository;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;
import ro.uvt.wellsync.model.Habit;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HabitRepository extends ListCrudRepository<Habit, Integer> {

    List<Habit> findByUserIdOrderByNameAsc(UUID userId);

    Optional<Habit> findByIdAndUserId(Integer id, UUID userId);

    boolean existsByUserIdAndNameIgnoreCase(UUID userId, String name);

    // Checks if the category belongs to the user
    @Query("SELECT COUNT(*) > 0 FROM category WHERE id = :categoryId AND user_id = :userId")
    boolean categoryBelongsToUser(@Param("categoryId") Integer categoryId, @Param("userId") UUID userId);
}
