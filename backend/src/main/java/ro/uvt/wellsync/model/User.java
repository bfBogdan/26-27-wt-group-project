package ro.uvt.wellsync.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Table("user")
public class User implements Persistable<UUID> {

    // Primary key, UUID
    @Id
    private UUID id;

    private String email;

    private String passwordHash;

    // Automatically set to current UTC+0 time when a new user is created
    private LocalDateTime createdAt = LocalDateTime.now(ZoneOffset.UTC);

    @Transient
    private boolean isNew = true;

    public User() {}

    @PersistenceCreator
    public User(UUID id, String email, String passwordHash, LocalDateTime createdAt) {
        this.id = id;
        this.email = email;
        this.passwordHash = passwordHash;
        this.createdAt = createdAt;
        this.isNew = false;
    }

    @Override
    public boolean isNew() {
        return isNew;
    }

    // Getters
    @Override
    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // Setters
    public void setId(UUID id) { this.id = id; }
    public void setEmail(String email) { this.email = email; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}