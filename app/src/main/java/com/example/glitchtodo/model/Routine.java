package com.example.glitchtodo.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "routines")
public class Routine {
    @PrimaryKey(autoGenerate = true) public int id;
    public String title;
    public String description;
    /** Local time in HH:mm format. */ public String time;
    public boolean isActive;
    public long createdAt;
    public long updatedAt;
    public Routine(String title, String description, String time, boolean isActive, long createdAt, long updatedAt) {
        this.title = title; this.description = description; this.time = time; this.isActive = isActive; this.createdAt = createdAt; this.updatedAt = updatedAt;
    }
}
