package com.example.glitchtodo.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import com.example.glitchtodo.data.database.AppDatabase;
import com.example.glitchtodo.model.RoutineCompletion;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RoutineCompletionRepository {
    private final AppDatabase db; private final ExecutorService io = Executors.newSingleThreadExecutor();
    public RoutineCompletionRepository(Context context) { db = AppDatabase.getInstance(context); }
    public static String today() { return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().getTime()); }
    public LiveData<List<RoutineCompletion>> history(int id) { return db.routineCompletionDao().history(id); }
    public void forToday(int id, TaskRepository.ResultCallback<RoutineCompletion> callback) { io.execute(() -> callback.onResult(db.routineCompletionDao().getForDate(id, today()))); }
    public void mark(int id, String status, Runnable done) { io.execute(() -> { db.routineCompletionDao().upsert(new RoutineCompletion(id, today(), RoutineCompletion.COMPLETED.equals(status) ? System.currentTimeMillis() : null, status)); if(done != null) done.run(); }); }
    public void getStreak(int id, TaskRepository.ResultCallback<Integer> callback) { io.execute(() -> { List<RoutineCompletion> entries = db.routineCompletionDao().historyBlocking(id); Calendar expected = Calendar.getInstance(); SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US); String today=fmt.format(expected.getTime()); int streak=0; boolean first=true; for (RoutineCompletion row : entries) { if(first && !row.completionDate.equals(today)){ expected.add(Calendar.DAY_OF_YEAR,-1); first=false; } else first=false; if (!row.completionDate.equals(fmt.format(expected.getTime()))) break; if (!RoutineCompletion.COMPLETED.equals(row.status)) break; streak++; expected.add(Calendar.DAY_OF_YEAR,-1); } callback.onResult(streak); }); }
    /** Records elapsed calendar days as missed while retaining every day's history. */
    public void reconcileMissed(Runnable done) { io.execute(() -> { Calendar day=Calendar.getInstance(); day.add(Calendar.DAY_OF_YEAR,-1); String yesterday=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(day.getTime()); for(com.example.glitchtodo.model.Routine routine:db.routineDao().getActiveBlocking()){ if(routine.createdAt > day.getTimeInMillis()) continue; if(db.routineCompletionDao().getForDate(routine.id,yesterday)==null) db.routineCompletionDao().upsert(new RoutineCompletion(routine.id,yesterday,null,RoutineCompletion.MISSED)); } if(done!=null)done.run(); }); }
    public void count(TaskRepository.ResultCallback<Integer> callback, int id) { io.execute(() -> callback.onResult(db.routineCompletionDao().completionCount(id))); }
}
