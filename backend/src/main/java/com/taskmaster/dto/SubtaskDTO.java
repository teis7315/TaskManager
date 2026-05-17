package com.taskmaster.dto;

import com.taskmaster.model.Priority;
import com.taskmaster.model.Status;

import java.time.LocalDate;

public class SubtaskDTO {

    private Long id;
    private String title;
    private Status status;
    private Priority priority;
    private LocalDate dueDate;

    // --- Getters and Setters ---

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
}
