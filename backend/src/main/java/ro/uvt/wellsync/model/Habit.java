package ro.uvt.wellsync.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Table("habit")
public class Habit {

    // Primary key, auto-generated
    @Id
    private Integer id;

    private UUID userId;

    // Can be null (no category)
    private Integer categoryId;

    private String name;

    private Integer dailyTarget;

    // Automatically set to current UTC+0 time when a new habit is created
    private LocalDateTime createdAt = LocalDateTime.now(ZoneOffset.UTC);

    public Habit() {}

    // Getters
    public Integer getId() { return id; }
    public UUID getUserId() { return userId; }
    public Integer getCategoryId() { return categoryId; }
    public String getName() { return name; }
    public Integer getDailyTarget() { return dailyTarget; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // Setters
    public void setId(Integer id) { this.id = id; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }
    public void setName(String name) { this.name = name; }
    public void setDailyTarget(Integer dailyTarget) { this.dailyTarget = dailyTarget; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
