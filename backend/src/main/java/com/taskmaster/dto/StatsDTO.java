package com.taskmaster.dto;

public class StatsDTO {

    private long totalTasks;
    private long todo;
    private long inProgress;
    private long done;
    private long lowPriority;
    private long mediumPriority;
    private long highPriority;
    private long overdue;
    private long totalSubtasks;
    private long totalTags;

    // --- Getters and Setters ---

    public long getTotalTasks() { return totalTasks; }
    public void setTotalTasks(long totalTasks) { this.totalTasks = totalTasks; }

    public long getTodo() { return todo; }
    public void setTodo(long todo) { this.todo = todo; }

    public long getInProgress() { return inProgress; }
    public void setInProgress(long inProgress) { this.inProgress = inProgress; }

    public long getDone() { return done; }
    public void setDone(long done) { this.done = done; }

    public long getLowPriority() { return lowPriority; }
    public void setLowPriority(long lowPriority) { this.lowPriority = lowPriority; }

    public long getMediumPriority() { return mediumPriority; }
    public void setMediumPriority(long mediumPriority) { this.mediumPriority = mediumPriority; }

    public long getHighPriority() { return highPriority; }
    public void setHighPriority(long highPriority) { this.highPriority = highPriority; }

    public long getOverdue() { return overdue; }
    public void setOverdue(long overdue) { this.overdue = overdue; }

    public long getTotalSubtasks() { return totalSubtasks; }
    public void setTotalSubtasks(long totalSubtasks) { this.totalSubtasks = totalSubtasks; }

    public long getTotalTags() { return totalTags; }
    public void setTotalTags(long totalTags) { this.totalTags = totalTags; }
}
