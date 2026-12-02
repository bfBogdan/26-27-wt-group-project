package ro.uvt.wellsync.dto;

import ro.uvt.wellsync.model.Category;

public class CategoryResponseDto {

    private Integer id;
    private String name;

    public CategoryResponseDto() {}

    public CategoryResponseDto(Integer id, String name) {
        this.id = id;
        this.name = name;
    }

    public static CategoryResponseDto fromCategory(Category category) {
        return new CategoryResponseDto(category.getId(), category.getName());
    }

    // Getters
    public Integer getId() { return id; }
    public String getName() { return name; }

    // Setters
    public void setId(Integer id) { this.id = id; }
    public void setName(String name) { this.name = name; }
}
