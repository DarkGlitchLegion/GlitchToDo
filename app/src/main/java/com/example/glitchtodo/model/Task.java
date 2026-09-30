package com.example.glitchtodo.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks")
public class Task {
    public static final String PENDING = "PENDING";
    public static final String IN_PROGRESS = "IN_PROGRESS";
    public static final String COMPLETED = "COMPLETED";
    public static final String LOW = "LOW";
    public static final String MEDIUM = "MEDIUM";
    public static final String HIGH = "HIGH";

    @PrimaryKey(autoGenerate = true) public int id;
    public String title;
    public String description;
    public String status;
    public String priority;
    public Long dueDate;
    public Long dueDateTime;
    public long createdAt;
    public long updatedAt;

    public Task(String title, String description, String status, String priority, Long dueDate, long createdAt, long updatedAt) {
        this.title = title; this.description = description; this.status = status; this.priority = priority;
        this.dueDate = dueDate; this.createdAt = createdAt; this.updatedAt = updatedAt;
        this.dueDateTime = null;
    }

    public Long getReminderTime() { return dueDateTime != null ? dueDateTime : dueDate; }
}
