package com.example.glitchtodo.notifications;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.example.glitchtodo.data.database.AppDatabase;
import com.example.glitchtodo.model.Task;
import java.util.concurrent.Executors;

public class ReminderBootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        if (intent == null || (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction()) && !"android.intent.action.MY_PACKAGE_REPLACED".equals(intent.getAction()))) return;
        PendingResult result = goAsync();
        Context app = context.getApplicationContext();
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                for (Task task : AppDatabase.getInstance(app).taskDao().getAllBlocking()) TaskReminderScheduler.schedule(app, task);
                for (com.example.glitchtodo.model.Routine routine : AppDatabase.getInstance(app).routineDao().getActiveBlocking()) RoutineReminderScheduler.schedule(app, routine);
            }
            finally { result.finish(); }
        });
    }
}
