package com.example.glitchtodo;

import android.content.Intent;
import android.os.Bundle;
import android.os.Build;
import android.Manifest;
import android.content.pm.PackageManager;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.glitchtodo.adapter.TaskAdapter;
import com.example.glitchtodo.model.Task;
import com.example.glitchtodo.notifications.TaskReminderReceiver;
import com.example.glitchtodo.notifications.TaskReminderScheduler;
import com.example.glitchtodo.repository.TaskRepository;
import com.google.android.material.button.MaterialButtonToggleGroup;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private TaskRepository repository; private TaskAdapter adapter; private List<Task> allTasks = new ArrayList<>();
    private String statusFilter = null; private String searchText = "";
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state); setContentView(R.layout.activity_main);
        TaskReminderReceiver.createChannel(this);
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 41);
        }
        repository = new TaskRepository(getApplicationContext());
        findViewById(R.id.routinesNav).setOnClickListener(v -> startActivity(new Intent(this, RoutineActivity.class)));
        RecyclerView list = findViewById(R.id.taskList); list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaskAdapter(new TaskAdapter.Listener() {
            @Override public void onClick(Task task) { startActivity(new Intent(MainActivity.this, TaskDetailActivity.class).putExtra(TaskDetailActivity.EXTRA_TASK_ID, task.id)); }
            @Override public void onCompleted(Task task, boolean completed) { task.status = completed ? Task.COMPLETED : Task.PENDING; task.updatedAt = System.currentTimeMillis(); repository.update(task, () -> { if (completed) TaskReminderScheduler.cancel(getApplicationContext(), task.id); else TaskReminderScheduler.schedule(getApplicationContext(), task); }); }
        }); list.setAdapter(adapter);
        repository.getAll().observe(this, tasks -> { allTasks = tasks == null ? new ArrayList<>() : tasks; render(); });
        findViewById(R.id.addButton).setOnClickListener(v -> startActivity(new Intent(this, AddTaskActivity.class)));
        MaterialButtonToggleGroup filters = findViewById(R.id.filterGroup); filters.check(R.id.filterAll);
        filters.addOnButtonCheckedListener((group, checkedId, checked) -> { if (checked) { statusFilter = checkedId == R.id.filterPending ? Task.PENDING : checkedId == R.id.filterProgress ? Task.IN_PROGRESS : checkedId == R.id.filterCompleted ? Task.COMPLETED : null; render(); } });
        findViewById(R.id.searchField).setFocusableInTouchMode(true);
        android.widget.EditText search = findViewById(R.id.searchField);
        search.addTextChangedListener(new TextWatcher() { public void beforeTextChanged(CharSequence s,int start,int count,int after){} public void onTextChanged(CharSequence s,int start,int before,int count){ searchText=s.toString().trim().toLowerCase(); render(); } public void afterTextChanged(Editable e){} });
    }
    private void render() {
        List<Task> shown = new ArrayList<>();
        for (Task task : allTasks) {
            if (statusFilter != null && !statusFilter.equals(task.status)) continue;
            String content = (task.title + " " + (task.description == null ? "" : task.description)).toLowerCase();
            if (!content.contains(searchText)) continue;
            shown.add(task);
        }
        adapter.submit(shown);
        ((TextView)findViewById(R.id.count)).setText(getString(R.string.task_count, allTasks.size()));
        findViewById(R.id.emptyState).setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
        findViewById(R.id.taskList).setVisibility(shown.isEmpty() ? View.GONE : View.VISIBLE);
    }
}
