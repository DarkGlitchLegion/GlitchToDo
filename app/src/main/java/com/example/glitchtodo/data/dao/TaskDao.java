package com.example.glitchtodo.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.glitchtodo.model.Task;
import java.util.List;

@Dao
public interface TaskDao {
    @Insert long insert(Task task);
    @Update void update(Task task);
    @Delete void delete(Task task);
    @Query("SELECT * FROM tasks ORDER BY createdAt DESC") LiveData<List<Task>> getAll();
    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1") Task getById(int id);
    @Query("SELECT * FROM tasks WHERE status = :status ORDER BY createdAt DESC") LiveData<List<Task>> byStatus(String status);
    @Query("SELECT * FROM tasks WHERE title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' ORDER BY createdAt DESC") LiveData<List<Task>> search(String query);
    @Query("SELECT * FROM tasks ORDER BY createdAt DESC") LiveData<List<Task>> byCreatedDate();
    @Query("SELECT * FROM tasks") List<Task> getAllBlocking();
    @Query("SELECT * FROM tasks ORDER BY CASE WHEN dueDate IS NULL THEN 1 ELSE 0 END, dueDate ASC") LiveData<List<Task>> byDueDate();
}
