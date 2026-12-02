package ro.uvt.wellsync.dto;

public class HabitDto {

    private String name;
    private Integer categoryId;
    private boolean clearCategory;
    private Integer dailyTarget;

    public HabitDto() {}

    public HabitDto(String name, Integer categoryId, Integer dailyTarget) {
        this.name = name;
        this.categoryId = categoryId;
        this.dailyTarget = dailyTarget;
    }

    // Getters
    public String getName() { return name; }
    public Integer getCategoryId() { return categoryId; }
    public boolean isClearCategory() { return clearCategory; }
    public Integer getDailyTarget() { return dailyTarget; }

    // Setters
    public void setName(String name) { this.name = name; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }
    public void setClearCategory(boolean clearCategory) { this.clearCategory = clearCategory; }
    public void setDailyTarget(Integer dailyTarget) { this.dailyTarget = dailyTarget; }
}
