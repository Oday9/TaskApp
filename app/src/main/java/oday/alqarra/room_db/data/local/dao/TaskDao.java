package oday.alqarra.room_db.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import oday.alqarra.room_db.data.local.entity.TaskEntity;

@Dao
public interface TaskDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(TaskEntity task);

    @Update
    int update(TaskEntity task);

    @Delete
    void delete(TaskEntity task);

    @Query("SELECT * FROM tasks ORDER BY created_at DESC")
    LiveData<List<TaskEntity>> getAllTasksLive();

    @Query("SELECT * FROM tasks WHERE status = :status ORDER BY created_at DESC")
    LiveData<List<TaskEntity>> getTasksByStatusLive(String status);

    @Query("UPDATE tasks SET status = :newStatus WHERE id = :taskId")
    int updateStatus(int taskId, String newStatus);
}
