package ro.uvt.wellsync.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDate;

@Table("habit_log")
public class HabitLog {

    // Primary key, auto-generated
    @Id
    private Integer id;

    private Integer habitId;

    // Only one log per day for each habit
    private LocalDate completedDate;

    private Integer completedAmount;

    public HabitLog() {}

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
