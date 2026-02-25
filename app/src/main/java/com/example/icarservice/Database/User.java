package com.example.icarservice.Database;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.Ignore;

@Entity(tableName = "users")
public class User {
    @PrimaryKey(autoGenerate = true)
    public int uid;

    @ColumnInfo(name = "name")
    public String name;

    @ColumnInfo(name = "email")
    public String email;

    @ColumnInfo(name = "password")
    public String password;

    @ColumnInfo(name = "phoneNumber")
    public String phoneNumber;

    @ColumnInfo(name = "role")
    public String role;

    @ColumnInfo(name = "isActive")
    public boolean isActive;

    @ColumnInfo(name = "isEmailVerified")
    public boolean isEmailVerified;

    @ColumnInfo(name = "createdAt")
    public long createdAt;

    @ColumnInfo(name = "lastLoginAt")  // ДОБАВЛЕНО
    public long lastLoginAt;

    // Пустой конструктор (обязателен для Room)
    public User() {
        this.createdAt = System.currentTimeMillis();
        this.lastLoginAt = 0;  // ДОБАВЛЕНО
        this.isActive = false;
        this.isEmailVerified = false;
        this.role = "CLIENT";
    }

    // Конструктор без email
    @Ignore
    public User(String name, String password, String phoneNumber) {
        this.name = name;
        this.password = password;
        this.phoneNumber = phoneNumber;
        this.email = "";
        this.role = "CLIENT";
        this.isActive = false;
        this.isEmailVerified = false;
        this.createdAt = System.currentTimeMillis();
        this.lastLoginAt = 0;  // ДОБАВЛЕНО
    }

    // Основной конструктор с email
    @Ignore
    public User(String name, String email, String password, String phoneNumber) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.phoneNumber = phoneNumber;
        this.role = "CLIENT";
        this.isActive = false;
        this.isEmailVerified = false;
        this.createdAt = System.currentTimeMillis();
        this.lastLoginAt = 0;  // ДОБАВЛЕНО
    }

    // Геттеры и сеттеры
    public int getUid() { return uid; }
    public void setUid(int uid) { this.uid = uid; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public boolean isEmailVerified() { return isEmailVerified; }
    public void setEmailVerified(boolean emailVerified) { isEmailVerified = emailVerified; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getLastLoginAt() { return lastLoginAt; }  // ДОБАВЛЕНО
    public void setLastLoginAt(long lastLoginAt) { this.lastLoginAt = lastLoginAt; }  // ДОБАВЛЕНО
}