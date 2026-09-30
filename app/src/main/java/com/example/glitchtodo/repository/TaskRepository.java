package com.example.glitchtodo.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import com.example.glitchtodo.data.database.AppDatabase;
import com.example.glitchtodo.data.dao.TaskDao;
import com.example.glitchtodo.model.Task;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TaskRepository {
    private final TaskDao dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    public TaskRepository(Context context) { dao = AppDatabase.getInstance(context).taskDao(); }
    public LiveData<List<Task>> getAll() { return dao.getAll(); }
    public LiveData<List<Task>> filter(String status) { return status == null ? dao.getAll() : dao.byStatus(status); }
    public LiveData<List<Task>> search(String query) { return dao.search(query == null ? "" : query); }
    public void getById(int id, ResultCallback<Task> callback) { executor.execute(() -> callback.onResult(dao.getById(id))); }
    public void insert(Task task, ResultCallback<Long> callback) { executor.execute(() -> callback.onResult(dao.insert(task))); }
    public void update(Task task, Runnable done) { executor.execute(() -> { dao.update(task); done.run(); }); }
    public void delete(Task task, Runnable done) { executor.execute(() -> { dao.delete(task); done.run(); }); }
    public interface ResultCallback<T> { void onResult(T result); }
}
