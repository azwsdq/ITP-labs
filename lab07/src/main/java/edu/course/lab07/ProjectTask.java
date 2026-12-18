package edu.course.lab07;

public final class ProjectTask {
    private final TaskStatus status;
    private final String category;
    private final String title;
    private final int effort;

    public ProjectTask(TaskStatus status, String category, String title, int effort) {
        this.status = status;
        this.category = category;
        this.title = title;
        this.effort = effort;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public String getCategory() {
        return category;
    }

    public String getTitle() {
        return title;
    }

    public int getEffort() {
        return effort;
    }
}
