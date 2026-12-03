package oday.alqarra.room_db.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;
import java.util.Date;

import oday.alqarra.room_db.data.local.model.Priority;

@Entity(tableName = "tasks")
public class TaskEntity implements Serializable {
    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "title")
    private String title;

    @ColumnInfo(name = "location")
    private String location;

    @ColumnInfo(name = "status")
    private String status;

    @ColumnInfo(name = "priority")
    private Priority priority;

    @ColumnInfo(name = "created_at")
    private Date createdAt;

    @ColumnInfo(name = "image_uri")
    private String imageUri;

    public TaskEntity(String title, String location, String status, Priority priority,
                      Date createdAt, String imageUri) {
        this.title = title;
        this.location = location;
        this.status = status;
        this.priority = priority;
        this.createdAt = createdAt;
        this.imageUri = imageUri;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public String getImageUri() { return imageUri; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }
}
