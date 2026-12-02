package ro.uvt.wellsync.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ro.uvt.wellsync.dto.CategoryDto;
import ro.uvt.wellsync.dto.CategoryResponseDto;
import ro.uvt.wellsync.model.Category;
import ro.uvt.wellsync.repository.CategoryRepository;
import ro.uvt.wellsync.repository.UserRepository;

import java.util.List;
import java.util.UUID;

@Service
public class CategoryService {

    private static final int NAME_MAX_LENGTH = 50;

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public CategoryService(CategoryRepository categoryRepository, UserRepository userRepository) {
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    // Operation: Get all categories of a user
    public List<CategoryResponseDto> getCategories(UUID userId) {
        requireUser(userId);
        return categoryRepository.findByUserIdOrderByNameAsc(userId).stream()
                .map(CategoryResponseDto::fromCategory)
                .toList();
    }

    // Operation: Create a new category
    @Transactional
    public CategoryResponseDto createCategory(UUID userId, CategoryDto dto) {
        requireUser(userId);
        if (dto == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required.");
        }

        String name = validateName(dto.getName());
        if (categoryRepository.existsByUserIdAndNameIgnoreCase(userId, name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A category with this name already exists.");
        }

        Category category = new Category();
        category.setUserId(userId);
        category.setName(name);

        Category saved = saveCategory(category);
        return CategoryResponseDto.fromCategory(saved);
    }

    // Operation: Rename a specific category
    @Transactional
    public CategoryResponseDto updateCategory(UUID userId, Integer categoryId, CategoryDto dto) {
        requireUser(userId);
        if (dto == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required.");
        }

        Category category = findOwnedCategory(categoryId, userId);
        String name = validateName(dto.getName());

        if (!name.equalsIgnoreCase(category.getName())
                && categoryRepository.existsByUserIdAndNameIgnoreCase(userId, name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A category with this name already exists.");
        }

        category.setName(name);
        Category updated = saveCategory(category);
        return CategoryResponseDto.fromCategory(updated);
    }

    // Operation: Delete a specific category
    @Transactional
    public void deleteCategory(UUID userId, Integer categoryId) {
        requireUser(userId);
        findOwnedCategory(categoryId, userId);

        if (categoryRepository.hasAssignedHabits(categoryId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot delete category while habits are still assigned to it");
        }

        try {
            categoryRepository.deleteById(categoryId);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot delete category while habits are still assigned to it");
        }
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

    // Category must exist and belong to the user
    private Category findOwnedCategory(Integer categoryId, UUID userId) {
        return categoryRepository.findByIdAndUserId(categoryId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found: " + categoryId));
    }

    private String validateName(String rawName) {
        String name = rawName != null ? rawName.trim() : "";
        if (name.isEmpty() || name.length() > NAME_MAX_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Category name is required and must have at most " + NAME_MAX_LENGTH + " characters.");
        }
        return name;
    }

    private Category saveCategory(Category category) {
        try {
            return categoryRepository.save(category);
        } catch (RuntimeException ex) {
            if (isDuplicateKey(ex)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "A category with this name already exists.");
            }
            throw ex;
        }
    }

    // Checks if the error comes from a unique constraint
    private static boolean isDuplicateKey(Throwable ex) {
        for (Throwable t = ex; t != null; t = t.getCause()) {
            if (t instanceof DuplicateKeyException) {
                return true;
            }
        }
        return false;
    }
}
