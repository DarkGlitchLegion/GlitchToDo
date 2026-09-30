package com.example.glitchtodo.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.example.glitchtodo.model.Routine;
import java.util.List;

@Dao public interface RoutineDao {
    @Insert long insert(Routine routine);
    @Update void update(Routine routine);
    @Delete void delete(Routine routine);
    @Query("SELECT * FROM routines ORDER BY time, title") LiveData<List<Routine>> getAll();
    @Query("SELECT * FROM routines WHERE isActive = 1 ORDER BY time, title") LiveData<List<Routine>> getActive();
    @Query("SELECT * FROM routines WHERE id = :id LIMIT 1") Routine getById(int id);
    @Query("SELECT * FROM routines WHERE title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' ORDER BY time") LiveData<List<Routine>> search(String query);
    @Query("SELECT * FROM routines WHERE isActive = 1") List<Routine> getActiveBlocking();
}
