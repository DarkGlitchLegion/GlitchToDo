package com.example.glitchtodo.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import android.graphics.Paint;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.glitchtodo.R;
import com.example.glitchtodo.model.Task;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Calendar;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.Holder> {
    public interface Listener { void onClick(Task task); void onCompleted(Task task, boolean completed); }
    private final Listener listener;
    private List<Task> tasks = new ArrayList<>();
    public TaskAdapter(Listener listener) { this.listener = listener; }
    public void submit(List<Task> items) { tasks = items == null ? new ArrayList<>() : new ArrayList<>(items); notifyDataSetChanged(); }
    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) { return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false)); }
    @Override public void onBindViewHolder(@NonNull Holder h, int position) {
        Task task = tasks.get(position);
        h.title.setText(task.title);
        boolean completed = Task.COMPLETED.equals(task.status);
        h.title.setPaintFlags(completed ? h.title.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG : h.title.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
        h.title.setTextColor(h.itemView.getContext().getColor(completed ? R.color.text_secondary : R.color.text_primary));
        h.description.setText(task.description == null || task.description.trim().isEmpty() ? h.itemView.getContext().getString(R.string.no_description) : task.description);
        h.priority.setText(task.priority);
        int priorityColor = Task.HIGH.equals(task.priority) ? R.color.priority_high : Task.LOW.equals(task.priority) ? R.color.priority_low : R.color.priority_medium;
        h.priority.setTextColor(h.itemView.getContext().getColor(priorityColor));
        h.status.setText(task.status.replace('_', ' '));
        h.status.setTextColor(h.itemView.getContext().getColor(completed ? R.color.success : R.color.text_secondary));
        Long due = task.getReminderTime();
        if (due == null) {
            h.due.setText(R.string.no_due_date); h.due.setTextColor(h.itemView.getContext().getColor(R.color.text_secondary));
        } else {
            Calendar deadline = Calendar.getInstance(); deadline.setTimeInMillis(due);
            Calendar today = Calendar.getInstance();
            Calendar tomorrow = (Calendar) today.clone(); tomorrow.add(Calendar.DAY_OF_YEAR, 1);
            String dateLabel;
            if (!completed && deadline.before(today) && !sameDay(deadline, today)) dateLabel = h.itemView.getContext().getString(R.string.overdue_due);
            else if (sameDay(deadline, today)) dateLabel = h.itemView.getContext().getString(R.string.due_today);
            else if (sameDay(deadline, tomorrow)) dateLabel = h.itemView.getContext().getString(R.string.due_tomorrow);
            else dateLabel = h.itemView.getContext().getString(R.string.due_on_date, DateFormat.getDateInstance(DateFormat.MEDIUM).format(new Date(due)));
            if (task.dueDateTime != null) dateLabel += " · " + DateFormat.getTimeInstance(DateFormat.SHORT).format(new Date(due));
            h.due.setText(dateLabel);
            boolean overdue = !completed && (sameDay(deadline, today) ? task.dueDateTime != null && due < System.currentTimeMillis() : deadline.before(today));
            h.due.setTextColor(h.itemView.getContext().getColor(overdue ? R.color.overdue : R.color.text_secondary));
        }
        h.done.setOnCheckedChangeListener(null); h.done.setChecked(Task.COMPLETED.equals(task.status));
        h.done.setOnCheckedChangeListener((button, checked) -> listener.onCompleted(task, checked));
        h.itemView.setOnClickListener(v -> listener.onClick(task));
    }
    private boolean sameDay(Calendar first, Calendar second) { return first.get(Calendar.YEAR) == second.get(Calendar.YEAR) && first.get(Calendar.DAY_OF_YEAR) == second.get(Calendar.DAY_OF_YEAR); }
    @Override public int getItemCount() { return tasks.size(); }
    static class Holder extends RecyclerView.ViewHolder {
        TextView title, description, priority, status, due; CheckBox done;
        Holder(View v) { super(v); title=v.findViewById(R.id.taskTitle); description=v.findViewById(R.id.taskDescription); priority=v.findViewById(R.id.taskPriority); status=v.findViewById(R.id.taskStatus); due=v.findViewById(R.id.taskDue); done=v.findViewById(R.id.taskDone); }
    }
}
