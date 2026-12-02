package com.example.firebase2.model;

import com.google.firebase.firestore.DocumentId;

import java.io.Serializable;
import java.util.Date;

public class TaskItem implements Serializable {
    @DocumentId
    private String id;

    private String title;
    private String description;
    private String category;
    private Date dueDate;
    private boolean done;
    private Date createdAt;      // when the task was created - lets us sort by time

    // Empty constructor - Firestore needs it to rebuild the object
    public TaskItem() {
    }

    public TaskItem(String title, String description, String category, Date dueDate) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.dueDate = dueDate;
        this.done = false;
        this.createdAt = new Date();   // now
    }

    public String getId() {
        return id;
    }
    public void setId(String id) { this.id = id; }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Date getDueDate() {
        return dueDate;
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
    }

    public boolean isDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}
