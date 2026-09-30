package com.example.glitchtodo.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.example.glitchtodo.model.RoutineCompletion;
import java.util.List;

@Dao public interface RoutineCompletionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) long upsert(RoutineCompletion completion);
    @Query("SELECT * FROM routine_completions WHERE routineId = :routineId AND completionDate = :date LIMIT 1") RoutineCompletion getForDate(int routineId, String date);
    @Query("SELECT * FROM routine_completions WHERE routineId = :routineId ORDER BY completionDate DESC") LiveData<List<RoutineCompletion>> history(int routineId);
    @Query("SELECT * FROM routine_completions WHERE routineId = :routineId ORDER BY completionDate DESC") List<RoutineCompletion> historyBlocking(int routineId);
    @Query("SELECT * FROM routine_completions WHERE completionDate = :date AND status = 'COMPLETED'") List<RoutineCompletion> completedOn(String date);
    @Query("SELECT * FROM routine_completions WHERE completionDate = :date AND status = 'MISSED'") List<RoutineCompletion> missedOn(String date);
    @Query("SELECT COUNT(*) FROM routine_completions WHERE routineId = :routineId AND status = 'COMPLETED'") int completionCount(int routineId);
    @Query("SELECT * FROM routine_completions WHERE completionDate = :date") List<RoutineCompletion> allForDate(String date);
}
