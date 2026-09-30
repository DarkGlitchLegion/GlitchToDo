package com.example.glitchtodo.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "routine_completions", foreignKeys = @ForeignKey(entity = Routine.class, parentColumns = "id", childColumns = "routineId", onDelete = ForeignKey.CASCADE), indices = {@Index(value = {"routineId", "completionDate"}, unique = true)})
public class RoutineCompletion {
    public static final String COMPLETED = "COMPLETED";
    public static final String MISSED = "MISSED";
    @PrimaryKey(autoGenerate = true) public int id;
    public int routineId;
    public String completionDate;
    public Long completedAt;
    public String status;
    public RoutineCompletion(int routineId, String completionDate, Long completedAt, String status) { this.routineId = routineId; this.completionDate = completionDate; this.completedAt = completedAt; this.status = status; }
}
