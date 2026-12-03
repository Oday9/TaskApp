package oday.alqarra.room_db.data.repository;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import oday.alqarra.room_db.data.local.AppDatabase;
import oday.alqarra.room_db.data.local.dao.TaskDao;
import oday.alqarra.room_db.data.local.entity.TaskEntity;

public final class TaskRepository {
    public interface InsertCallback {
        void onComplete(long insertedId, Exception error);
    }

    private static volatile TaskRepository instance;
    private static final ExecutorService DATABASE_EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private final TaskDao taskDao;
    private final LiveData<List<TaskEntity>> allTasks;

    private TaskRepository(Application application) {
        taskDao = AppDatabase.getInstance(application).taskDao();
        allTasks = taskDao.getAllTasksLive();
    }

    public static TaskRepository getInstance(Application application) {
        if (instance == null) {
            synchronized (TaskRepository.class) {
                if (instance == null) instance = new TaskRepository(application);
            }
        }
        return instance;
    }

    public LiveData<List<TaskEntity>> getAllTasks() {
        return allTasks;
    }

    public void insert(TaskEntity task, InsertCallback callback) {
        DATABASE_EXECUTOR.execute(() -> {
            long insertedId = -1;
            Exception failure = null;
            try {
                insertedId = taskDao.insert(task);
            } catch (Exception exception) {
                failure = exception;
            }
            long result = insertedId;
            Exception error = failure;
            MAIN_HANDLER.post(() -> callback.onComplete(result, error));
        });
    }

    public void update(TaskEntity task) {
        DATABASE_EXECUTOR.execute(() -> taskDao.update(task));
    }

    public void delete(TaskEntity task) {
        DATABASE_EXECUTOR.execute(() -> taskDao.delete(task));
    }
}
