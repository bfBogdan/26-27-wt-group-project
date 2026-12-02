package ro.uvt.wellsync.dto;

import java.time.LocalDate;

public class CsvExportRowDto {

    private String habitName;
    private String categoryName;
    private Integer dailyTarget;
    private LocalDate completedDate;
    private Integer completedAmount;

    public CsvExportRowDto() {}

    public CsvExportRowDto(String habitName, String categoryName, Integer dailyTarget,
                           LocalDate completedDate, Integer completedAmount) {
        this.habitName = habitName;
        this.categoryName = categoryName;
        this.dailyTarget = dailyTarget;
        this.completedDate = completedDate;
        this.completedAmount = completedAmount;
    }

    // Getters
    public String getHabitName() { return habitName; }
    public String getCategoryName() { return categoryName; }
    public Integer getDailyTarget() { return dailyTarget; }
    public LocalDate getCompletedDate() { return completedDate; }
    public Integer getCompletedAmount() { return completedAmount; }

    // Setters
    public void setHabitName(String habitName) { this.habitName = habitName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public void setDailyTarget(Integer dailyTarget) { this.dailyTarget = dailyTarget; }
    public void setCompletedDate(LocalDate completedDate) { this.completedDate = completedDate; }
    public void setCompletedAmount(Integer completedAmount) { this.completedAmount = completedAmount; }
}
