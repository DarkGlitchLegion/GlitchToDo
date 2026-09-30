package com.example.glitchtodo.notifications;

import android.app.*;
import android.content.*;
import android.os.Build;
import com.example.glitchtodo.model.Routine;
import java.util.Calendar;

public final class RoutineReminderScheduler {
    static final String ACTION = "com.example.glitchtodo.ACTION_ROUTINE_REMINDER";
    private RoutineReminderScheduler() {}
    public static void schedule(Context c, Routine r) {
        cancel(c, r.id); if (!r.isActive || r.time == null) return;
        try { String[] p = r.time.split(":"); Calendar next = Calendar.getInstance(); next.set(Calendar.HOUR_OF_DAY,Integer.parseInt(p[0])); next.set(Calendar.MINUTE,Integer.parseInt(p[1])); next.set(Calendar.SECOND,0); next.set(Calendar.MILLISECOND,0); if(next.getTimeInMillis()<=System.currentTimeMillis())next.add(Calendar.DAY_OF_YEAR,1);
            Intent i = new Intent(c, RoutineReminderReceiver.class).setAction(ACTION).putExtra("id", r.id).putExtra("title", r.title).putExtra("time", next.getTimeInMillis());
            PendingIntent pi = PendingIntent.getBroadcast(c, 100000 + r.id, i, PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));
            AlarmManager am = (AlarmManager)c.getSystemService(Context.ALARM_SERVICE); if(am != null) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.getTimeInMillis(), pi);
        } catch (Exception ignored) { }
    }
    public static void cancel(Context c, int id) { AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE); Intent i=new Intent(c,RoutineReminderReceiver.class).setAction(ACTION); PendingIntent pi=PendingIntent.getBroadcast(c,100000+id,i,PendingIntent.FLAG_NO_CREATE | (Build.VERSION.SDK_INT>=23?PendingIntent.FLAG_IMMUTABLE:0)); if(pi!=null){if(am!=null)am.cancel(pi);pi.cancel();} }
}
