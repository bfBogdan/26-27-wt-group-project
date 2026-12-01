package ro.uvt.wellsync.dto;

import ro.uvt.wellsync.model.HabitLog;

import java.time.LocalDate;

public class HabitLogResponseDto {

    private Integer id;
    private Integer habitId;
    private LocalDate completedDate;
    private Integer completedAmount;

    public HabitLogResponseDto() {}

    public HabitLogResponseDto(Integer id, Integer habitId, LocalDate completedDate, Integer completedAmount) {
        this.id = id;
        this.habitId = habitId;
        this.completedDate = completedDate;
        this.completedAmount = completedAmount;
    }

    public static HabitLogResponseDto fromHabitLog(HabitLog log) {
        return new HabitLogResponseDto(log.getId(), log.getHabitId(), log.getCompletedDate(), log.getCompletedAmount());
    }

    // Getters
    public Integer getId() { return id; }
    public Integer getHabitId() { return habitId; }
    public LocalDate getCompletedDate() { return completedDate; }
    public Integer getCompletedAmount() { return completedAmount; }

    // Setters
    public void setId(Integer id) { this.id = id; }
    public void setHabitId(Integer habitId) { this.habitId = habitId; }
    public void setCompletedDate(LocalDate completedDate) { this.completedDate = completedDate; }
    public void setCompletedAmount(Integer completedAmount) { this.completedAmount = completedAmount; }
}
