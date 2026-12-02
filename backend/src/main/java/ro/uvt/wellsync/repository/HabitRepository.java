package ro.uvt.wellsync.repository;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;
import ro.uvt.wellsync.dto.CategoryResponseDto;
import ro.uvt.wellsync.model.Habit;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HabitRepository extends ListCrudRepository<Habit, Integer> {

    List<Habit> findByUserIdOrderByNameAsc(UUID userId);

    Optional<Habit> findByIdAndUserId(Integer id, UUID userId);

    @Query("SELECT * FROM habit WHERE id = :id AND user_id = :userId FOR NO KEY UPDATE")
    Optional<Habit> lockByIdAndUserId(@Param("id") Integer id, @Param("userId") UUID userId);

    boolean existsByUserIdAndNameIgnoreCase(UUID userId, String name);

    @Query("SELECT id, name FROM category WHERE user_id = :userId ORDER BY name, id")
    List<CategoryResponseDto> findCategoriesByUserId(@Param("userId") UUID userId);

    // Checks if the category belongs to the user
    @Query("SELECT COUNT(*) > 0 FROM category WHERE id = :categoryId AND user_id = :userId")
    boolean categoryBelongsToUser(@Param("categoryId") Integer categoryId, @Param("userId") UUID userId);
}
