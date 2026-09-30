package com.example.glitchtodo.data.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;
import com.example.glitchtodo.data.dao.TaskDao;
import com.example.glitchtodo.model.Task;
import com.example.glitchtodo.model.Routine;
import com.example.glitchtodo.model.RoutineCompletion;
import com.example.glitchtodo.data.dao.RoutineDao;
import com.example.glitchtodo.data.dao.RoutineCompletionDao;

@Database(entities = {Task.class, Routine.class, RoutineCompletion.class}, version = 3, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    private static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE tasks ADD COLUMN dueDateTime INTEGER");
        }
    };
    private static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override public void migrate(SupportSQLiteDatabase db) {
            db.execSQL("CREATE TABLE IF NOT EXISTS routines (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT, description TEXT, time TEXT, isActive INTEGER NOT NULL, createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL)");
            db.execSQL("CREATE TABLE IF NOT EXISTS routine_completions (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, routineId INTEGER NOT NULL, completionDate TEXT, completedAt INTEGER, status TEXT, FOREIGN KEY(routineId) REFERENCES routines(id) ON DELETE CASCADE)");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_routine_completions_routineId_completionDate ON routine_completions(routineId, completionDate)");
        }
    };
    private static volatile AppDatabase instance;
    public abstract TaskDao taskDao();
    public abstract RoutineDao routineDao();
    public abstract RoutineCompletionDao routineCompletionDao();
    public static AppDatabase getInstance(Context context) {
        if (instance == null) synchronized (AppDatabase.class) {
            if (instance == null) instance = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "glitchtodo.db").addMigrations(MIGRATION_1_2, MIGRATION_2_3).build();
        }
        return instance;
    }
}
