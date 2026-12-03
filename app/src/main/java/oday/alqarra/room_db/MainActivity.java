package oday.alqarra.room_db;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import oday.alqarra.room_db.data.local.entity.TaskEntity;
import oday.alqarra.room_db.data.repository.TaskRepository;
import oday.alqarra.room_db.ui.AddTaskActivity;
import oday.alqarra.room_db.ui.TaskAdapter;
import oday.alqarra.room_db.ui.WindowInsetsHelper;

public class MainActivity extends AppCompatActivity {
    private TaskAdapter adapter;
    private TextView taskCount;
    private View emptyState;
    private RecyclerView recyclerView;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        WindowInsetsHelper.apply(getWindow(), findViewById(R.id.root));

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(R.string.app_name);
        taskCount = findViewById(R.id.taskCount);
        emptyState = findViewById(R.id.emptyState);
        recyclerView = findViewById(R.id.recyclerViewTasks);
        ExtendedFloatingActionButton addButton = findViewById(R.id.addTaskButton);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaskAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);
        addButton.setOnClickListener(view ->
                startActivity(new Intent(this, AddTaskActivity.class)));

        TaskRepository.getInstance(getApplication()).getAllTasks().observe(this, tasks -> {
            List<TaskEntity> safeTasks = tasks == null ? new ArrayList<>() : tasks;
            adapter.setTaskList(safeTasks);
            boolean isEmpty = safeTasks.isEmpty();
            emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            recyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
            taskCount.setText(getResources().getQuantityString(
                    R.plurals.task_count, safeTasks.size(), safeTasks.size()));
        });
    }
}
