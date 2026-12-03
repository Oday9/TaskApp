package oday.alqarra.room_db.ui;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import oday.alqarra.room_db.R;
import oday.alqarra.room_db.data.local.entity.TaskEntity;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {
    private final List<TaskEntity> tasks = new ArrayList<>();

    public TaskAdapter(List<TaskEntity> initialTasks) {
        setTaskList(initialTasks);
    }

    public void setTaskList(List<TaskEntity> newTasks) {
        tasks.clear();
        if (newTasks != null) tasks.addAll(newTasks);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        holder.bind(tasks.get(position));
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        private final ImageView photo;
        private final TextView title;
        private final TextView location;
        private final TextView status;
        private final TextView priority;
        private final TextView createdAt;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            photo = itemView.findViewById(R.id.taskPhoto);
            title = itemView.findViewById(R.id.taskTitle);
            location = itemView.findViewById(R.id.taskLocation);
            status = itemView.findViewById(R.id.taskStatus);
            priority = itemView.findViewById(R.id.taskPriority);
            createdAt = itemView.findViewById(R.id.taskCreatedAt);
        }

        void bind(TaskEntity task) {
            title.setText(task.getTitle());
            location.setText(task.getLocation());
            status.setText(task.getStatus());
            String priorityName = task.getPriority() == null ? "Medium" : task.getPriority().name();
            if (task.getPriority() != null) {
                priorityName = priorityName.substring(0, 1)
                        + priorityName.substring(1).toLowerCase(Locale.getDefault());
            }
            priority.setText(itemView.getContext().getString(R.string.priority_format, priorityName));
            Date date = task.getCreatedAt();
            createdAt.setText(date == null ? "" : DateFormat.getDateInstance(DateFormat.MEDIUM).format(date));

            photo.setImageResource(android.R.drawable.ic_menu_gallery);
            photo.setImageTintList(itemView.getContext().getColorStateList(R.color.purple_500));
            photo.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            photo.setContentDescription(itemView.getContext().getString(R.string.task_photo));
            if (task.getImageUri() != null && !task.getImageUri().isEmpty()) {
                try {
                    photo.setImageURI(Uri.parse(task.getImageUri()));
                    photo.setImageTintList(null);
                    photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
                } catch (RuntimeException ignored) {
                    photo.setImageResource(android.R.drawable.ic_menu_gallery);
                    photo.setImageTintList(itemView.getContext().getColorStateList(R.color.purple_500));
                }
            }
        }
    }
}
