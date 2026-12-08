package edu.course.lab06;

public class ProjectTask {
    private final String id;
    private final TaskStatus status;
    private final String category;
    private final int estimatedHours;

    public ProjectTask(String id, TaskStatus status, String category, int estimatedHours) {
        if (id == null || id.isBlank() || status == null
                || category == null || category.isBlank() || estimatedHours <= 0) {
            throw new IllegalArgumentException("Ввели некорректные данные");
        }
        this.id = id;
        this.status = status;
        this.category = category;
        this.estimatedHours = estimatedHours;
    }

    public String getId() {
        return id;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public String getCategory() {
        return category;
    }

    public int getEstimatedHours() {
        return estimatedHours;
    }
}
