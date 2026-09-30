package com.example.glitchtodo.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import com.example.glitchtodo.data.database.AppDatabase;
import com.example.glitchtodo.model.Routine;
import com.example.glitchtodo.notifications.RoutineReminderScheduler;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RoutineRepository {
    private final Context context; private final AppDatabase db; private final ExecutorService io = Executors.newSingleThreadExecutor();
    public RoutineRepository(Context context) { this.context = context.getApplicationContext(); db = AppDatabase.getInstance(context); }
    public LiveData<List<Routine>> getAll() { return db.routineDao().getAll(); }
    public LiveData<List<Routine>> getActive() { return db.routineDao().getActive(); }
    public void getById(int id, TaskRepository.ResultCallback<Routine> callback) { io.execute(() -> callback.onResult(db.routineDao().getById(id))); }
    public void save(Routine routine, TaskRepository.ResultCallback<Long> callback) { io.execute(() -> { long id; if (routine.id == 0) { id = db.routineDao().insert(routine); routine.id = (int) id; } else { db.routineDao().update(routine); id = routine.id; } RoutineReminderScheduler.schedule(context, routine); if(callback != null) callback.onResult(id); }); }
    public void delete(Routine routine, Runnable done) { io.execute(() -> { db.routineDao().delete(routine); RoutineReminderScheduler.cancel(context, routine.id); if(done != null) done.run(); }); }
    public void rescheduleAll() { io.execute(() -> { for (Routine routine : db.routineDao().getActiveBlocking()) RoutineReminderScheduler.schedule(context, routine); }); }
}
