package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public final class DataAnalytics {
    public List<ProjectTask> filterByStatus(List<ProjectTask> tasks, TaskStatus status) {
        return tasks.stream()
                .filter(task -> task.getStatus() == status)
                .toList();
    }

    public List<String> sortedCategories(List<ProjectTask> tasks) {
        return tasks.stream()
                .map(this::normalizedCategory)
                .sorted()
                .toList();
    }

    public Map<String, Long> countByCategory(List<ProjectTask> tasks) {
        return tasks.stream()
                .collect(Collectors.groupingBy(this::normalizedCategory, Collectors.counting()));
    }

    public Optional<ProjectTask> maxEffort(List<ProjectTask> tasks) {
        return tasks.stream()
                .max(Comparator.comparingInt(ProjectTask::getEffort));
    }

    public List<ProjectTask> sortByEffortAndTitle(List<ProjectTask> tasks) {
        return tasks.stream()
                .sorted(Comparator.comparingInt(ProjectTask::getEffort)
                        .thenComparing(ProjectTask::getTitle))
                .toList();
    }

    private String normalizedCategory(ProjectTask task) {
        return task.getCategory().trim().toUpperCase();
    }
}
