package com.example.glitchtodo.notifications;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import com.example.glitchtodo.*;
import com.example.glitchtodo.data.database.AppDatabase;
import com.example.glitchtodo.model.Routine;
import java.time.*;
import java.util.concurrent.Executors;

public class RoutineReminderReceiver extends BroadcastReceiver {
    private static final String CHANNEL = "routine_reminders";
    @Override public void onReceive(Context c, Intent i) {
        if(i == null || !RoutineReminderScheduler.ACTION.equals(i.getAction())) return;
        int id=i.getIntExtra("id",-1); String title=i.getStringExtra("title"); if(id<0)return;
        if(Build.VERSION.SDK_INT>=33 && ContextCompat.checkSelfPermission(c, Manifest.permission.POST_NOTIFICATIONS)!= PackageManager.PERMISSION_GRANTED)return;
        Intent open=new Intent(c,RoutineActivity.class).putExtra("routine_id",id).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent content=PendingIntent.getActivity(c,id,open,PendingIntent.FLAG_UPDATE_CURRENT|(Build.VERSION.SDK_INT>=23?PendingIntent.FLAG_IMMUTABLE:0));
        if(Build.VERSION.SDK_INT>=26){ NotificationManager nm=c.getSystemService(NotificationManager.class); if(nm.getNotificationChannel(CHANNEL)==null) nm.createNotificationChannel(new NotificationChannel(CHANNEL,"Daily routines",NotificationManager.IMPORTANCE_DEFAULT)); }
        Notification n=new NotificationCompat.Builder(c,CHANNEL).setSmallIcon(R.drawable.ic_notification).setContentTitle("Daily Routine").setContentText("“"+(title==null?"Routine":title)+"” is scheduled for now.").setContentIntent(content).setAutoCancel(true).addAction(0,"Complete",content).build();
        NotificationManagerCompat.from(c).notify(100000+id,n);
        Executors.newSingleThreadExecutor().execute(()->{ Routine r=AppDatabase.getInstance(c).routineDao().getById(id); if(r!=null) RoutineReminderScheduler.schedule(c,r); });
    }
}
