package ro.uvt.wellsync.dto;

public class CategoryDto {

    private String name;

    public CategoryDto() {}

    public CategoryDto(String name) {
        this.name = name;
    }

    // Getters
    public String getName() { return name; }

    // Setters
    public void setName(String name) { this.name = name; }
}
