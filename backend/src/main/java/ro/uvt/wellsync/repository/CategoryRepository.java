package ro.uvt.wellsync.repository;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;
import ro.uvt.wellsync.model.Category;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository extends ListCrudRepository<Category, Integer> {

    List<Category> findByUserIdOrderByNameAsc(UUID userId);

    Optional<Category> findByIdAndUserId(Integer id, UUID userId);

    // Case-insensitive duplicate name check per user (explicit query so PostgreSQL enforces it)
    @Query("SELECT COUNT(*) > 0 FROM category WHERE user_id = :userId AND LOWER(name) = LOWER(:name)")
    boolean existsByUserIdAndNameIgnoreCase(@Param("userId") UUID userId, @Param("name") String name);

    // Checks if any habit still references this category
    @Query("SELECT COUNT(*) > 0 FROM habit WHERE category_id = :categoryId")
    boolean hasAssignedHabits(@Param("categoryId") Integer categoryId);
}
