package oday.alqarra.room_db.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import oday.alqarra.room_db.data.local.converters.Converters;
import oday.alqarra.room_db.data.local.dao.TaskDao;
import oday.alqarra.room_db.data.local.entity.TaskEntity;

@Database(entities = {TaskEntity.class}, version = 1, exportSchema = false)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase instance;

    public abstract TaskDao taskDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "task_dispatcher_room.db")
                            .build();
                }
            }
        }
        return instance;
    }
}
