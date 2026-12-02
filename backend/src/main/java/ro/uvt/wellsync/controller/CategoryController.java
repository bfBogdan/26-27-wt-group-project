package ro.uvt.wellsync.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.uvt.wellsync.dto.CategoryDto;
import ro.uvt.wellsync.dto.CategoryResponseDto;
import ro.uvt.wellsync.service.CategoryService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // GET /api/v1/categories
    @GetMapping
    public List<CategoryResponseDto> getCategories(@RequestParam(required = false) UUID userId) {
        return categoryService.getCategories(userId);
    }

    // POST /api/v1/categories
    @PostMapping
    public ResponseEntity<CategoryResponseDto> createCategory(
            @RequestParam(required = false) UUID userId,
            @RequestBody(required = false) CategoryDto dto) {
        return new ResponseEntity<>(categoryService.createCategory(userId, dto), HttpStatus.CREATED);
    }

    // PATCH /api/v1/categories/{id}
    @PatchMapping("/{id}")
    public CategoryResponseDto updateCategory(
            @PathVariable Integer id,
            @RequestParam(required = false) UUID userId,
            @RequestBody(required = false) CategoryDto dto) {
        return categoryService.updateCategory(userId, id, dto);
    }

    // DELETE /api/v1/categories/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(
            @PathVariable Integer id,
            @RequestParam(required = false) UUID userId) {
        categoryService.deleteCategory(userId, id);
        return ResponseEntity.noContent().build();
    }
}
