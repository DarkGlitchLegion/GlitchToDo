package com.example.glitchtodo.notifications;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import com.example.glitchtodo.MainActivity;
import com.example.glitchtodo.R;
import com.example.glitchtodo.TaskDetailActivity;

public class TaskReminderReceiver extends BroadcastReceiver {
    static final String CHANNEL_ID = "task_reminders";
    @Override public void onReceive(Context context, Intent intent) {
        if (intent == null || !TaskReminderScheduler.ACTION_REMIND.equals(intent.getAction())) return;
        createChannel(context);
        int id = intent.getIntExtra(TaskReminderScheduler.EXTRA_ID, -1);
        if (id < 0 || (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)) return;
        Intent open = new Intent(context, TaskDetailActivity.class).putExtra(TaskDetailActivity.EXTRA_TASK_ID, id).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent content = PendingIntent.getActivity(context, id, open, PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));
        String title = intent.getStringExtra(TaskReminderScheduler.EXTRA_TITLE);
        String description = intent.getStringExtra(TaskReminderScheduler.EXTRA_DESCRIPTION);
        String body = context.getString(R.string.reminder_body, title == null ? context.getString(R.string.task_default_title) : title);
        if (description != null && !description.trim().isEmpty()) body += "\n" + description;
        NotificationCompat.Builder notification = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification).setContentTitle(context.getString(R.string.task_due))
                .setContentText(body).setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setContentIntent(content).setAutoCancel(true).setPriority(NotificationCompat.PRIORITY_DEFAULT);
        NotificationManagerCompat.from(context).notify(id, notification.build());
    }

    public static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null && manager.getNotificationChannel(CHANNEL_ID) == null) {
                NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                        context.getString(R.string.reminder_channel_name), NotificationManager.IMPORTANCE_DEFAULT);
                channel.setDescription(context.getString(R.string.reminder_channel_description));
                manager.createNotificationChannel(channel);
            }
        }
    }
}
