package ro.uvt.wellsync.dto;

import ro.uvt.wellsync.model.User;

import java.time.LocalDateTime;
import java.util.UUID;

public class UserResponseDto {

    private UUID id;
    private String email;
    private LocalDateTime createdAt;

    public UserResponseDto() {}

    public UserResponseDto(UUID id, String email, LocalDateTime createdAt) {
        this.id = id;
        this.email = email;
        this.createdAt = createdAt;
    }

    public static UserResponseDto fromUser(User user) {
        return new UserResponseDto(user.getId(), user.getEmail(), user.getCreatedAt());
    }

    // Getters
    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // Setters
    public void setId(UUID id) { this.id = id; }
    public void setEmail(String email) { this.email = email; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}