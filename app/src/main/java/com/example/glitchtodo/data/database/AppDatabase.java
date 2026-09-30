package com.example.glitchtodo.data.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;
import com.example.glitchtodo.data.dao.TaskDao;
import com.example.glitchtodo.model.Task;

@Database(entities = {Task.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    private static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE tasks ADD COLUMN dueDateTime INTEGER");
        }
    };
    private static volatile AppDatabase instance;
    public abstract TaskDao taskDao();
    public static AppDatabase getInstance(Context context) {
        if (instance == null) synchronized (AppDatabase.class) {
            if (instance == null) instance = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "glitchtodo.db").addMigrations(MIGRATION_1_2).build();
        }
        return instance;
    }
}
