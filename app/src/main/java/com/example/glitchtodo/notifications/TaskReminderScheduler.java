package com.example.glitchtodo.notifications;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import com.example.glitchtodo.model.Task;

public final class TaskReminderScheduler {
    static final String ACTION_REMIND = "com.example.glitchtodo.ACTION_TASK_REMINDER";
    static final String EXTRA_ID = "reminder_task_id";
    static final String EXTRA_TITLE = "reminder_title";
    static final String EXTRA_DESCRIPTION = "reminder_description";
    static final String EXTRA_TIME = "reminder_time";
    private TaskReminderScheduler() { }

    public static void schedule(Context context, Task task) {
        cancel(context, task.id);
        Long time = task.getReminderTime();
        if (time == null || time <= System.currentTimeMillis() || Task.COMPLETED.equals(task.status)) return;
        AlarmManager manager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (manager == null) return;
        Intent intent = new Intent(context, TaskReminderReceiver.class).setAction(ACTION_REMIND)
                .putExtra(EXTRA_ID, task.id).putExtra(EXTRA_TITLE, task.title)
                .putExtra(EXTRA_DESCRIPTION, task.description).putExtra(EXTRA_TIME, time);
        PendingIntent pending = PendingIntent.getBroadcast(context, task.id, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));
        manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pending);
    }

    public static void cancel(Context context, int taskId) {
        AlarmManager manager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, TaskReminderReceiver.class).setAction(ACTION_REMIND);
        PendingIntent pending = PendingIntent.getBroadcast(context, taskId, intent,
                PendingIntent.FLAG_NO_CREATE | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));
        if (pending != null) { if (manager != null) manager.cancel(pending); pending.cancel(); }
    }
}
