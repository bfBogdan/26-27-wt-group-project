package ro.uvt.wellsync.dto;

import ro.uvt.wellsync.model.Habit;
import ro.uvt.wellsync.model.HabitLog;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class HabitResponseDto {

    private Integer id;
    private Integer categoryId;
    private String name;
    private Integer dailyTarget;
    private LocalDateTime createdAt;
    private LocalDate date;
    private boolean completed;
    private Integer completedAmount;

    public HabitResponseDto() {}

    public HabitResponseDto(Integer id, Integer categoryId, String name, Integer dailyTarget, LocalDateTime createdAt,
                            LocalDate date, boolean completed, Integer completedAmount) {
        this.id = id;
        this.categoryId = categoryId;
        this.name = name;
        this.dailyTarget = dailyTarget;
        this.createdAt = createdAt;
        this.date = date;
        this.completed = completed;
        this.completedAmount = completedAmount;
    }

    public static HabitResponseDto fromHabit(Habit habit, LocalDate date, HabitLog log) {
        int amount = log != null ? Math.min(log.getCompletedAmount(), habit.getDailyTarget()) : 0;
        return new HabitResponseDto(habit.getId(), habit.getCategoryId(), habit.getName(), habit.getDailyTarget(),
                habit.getCreatedAt(), date, amount >= habit.getDailyTarget(), amount);
    }

    // Getters
    public Integer getId() { return id; }
    public Integer getCategoryId() { return categoryId; }
    public String getName() { return name; }
    public Integer getDailyTarget() { return dailyTarget; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDate getDate() { return date; }
    public boolean isCompleted() { return completed; }
    public Integer getCompletedAmount() { return completedAmount; }

    // Setters
    public void setId(Integer id) { this.id = id; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }
    public void setName(String name) { this.name = name; }
    public void setDailyTarget(Integer dailyTarget) { this.dailyTarget = dailyTarget; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setDate(LocalDate date) { this.date = date; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public void setCompletedAmount(Integer completedAmount) { this.completedAmount = completedAmount; }
}
