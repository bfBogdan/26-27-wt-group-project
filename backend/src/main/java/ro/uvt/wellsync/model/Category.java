package ro.uvt.wellsync.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table("category")
public class Category {

    // Primary key, auto-generated
    @Id
    private Integer id;

    private UUID userId;

    private String name;

    public Category() {}

    // Getters
    public Integer getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getName() { return name; }

    // Setters
    public void setId(Integer id) { this.id = id; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public void setName(String name) { this.name = name; }
}
