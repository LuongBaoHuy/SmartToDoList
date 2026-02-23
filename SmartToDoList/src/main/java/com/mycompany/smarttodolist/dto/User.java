package com.mycompany.smarttodolist.dto;

import java.time.LocalDateTime;

/**
 * User DTO - Data Transfer Object cho bảng Users
 *
 * @author SmartToDoList Team
 */
public class User {

    private int userId;
    private String username;
    private String passwordHash; // Không expose raw password
    private String fullName;
    private LocalDateTime createdAt;

    public User() {}

    public User(String username, String fullName) {
        this.username = username;
        this.fullName = fullName;
    }

    // Getters & Setters
    public int getUserId()                    { return userId; }
    public void setUserId(int userId)         { this.userId = userId; }

    public String getUsername()               { return username; }
    public void setUsername(String username)  { this.username = username; }

    public String getPasswordHash()                   { return passwordHash; }
    public void setPasswordHash(String passwordHash)  { this.passwordHash = passwordHash; }

    public String getFullName()               { return fullName; }
    public void setFullName(String fullName)  { this.fullName = fullName; }

    public LocalDateTime getCreatedAt()               { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    /** Tên hiển thị: ưu tiên FullName, fallback sang Username */
    public String getDisplayName() {
        return (fullName != null && !fullName.isBlank()) ? fullName : username;
    }

    @Override
    public String toString() {
        return "User{id=" + userId + ", username='" + username + "', fullName='" + fullName + "'}";
    }
}
