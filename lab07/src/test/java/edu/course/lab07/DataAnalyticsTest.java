package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DataAnalyticsTest {
    private final DataAnalytics analytics = new DataAnalytics();

    @Test
    void returnsEmptyResultsForEmptyInput() {
        List<ProjectTask> tasks = List.of();

        assertEquals(List.of(), analytics.filterByStatus(tasks, TaskStatus.TODO));
        assertEquals(List.of(), analytics.sortedCategories(tasks));
        assertEquals(Map.of(), analytics.countByCategory(tasks));
        assertEquals(Optional.empty(), analytics.maxEffort(tasks));
        assertEquals(List.of(), analytics.sortByEffortAndTitle(tasks));
    }

    @Test
    void processesOneTask() {
        ProjectTask task = new ProjectTask(TaskStatus.TODO, " docs ", "Readme", 2);
        List<ProjectTask> tasks = List.of(task);

        assertEquals(List.of(task), analytics.filterByStatus(tasks, TaskStatus.TODO));
        assertEquals(List.of(), analytics.filterByStatus(tasks, TaskStatus.COMPLETED));
        assertEquals(List.of("DOCS"), analytics.sortedCategories(tasks));
        assertEquals(Map.of("DOCS", 1L), analytics.countByCategory(tasks));
        assertEquals(Optional.of(task), analytics.maxEffort(tasks));
        assertEquals(List.of(task), analytics.sortByEffortAndTitle(tasks));
    }

    @Test
    void filtersAndGroupsTasksOfDifferentStatuses() {
        ProjectTask first = new ProjectTask(TaskStatus.TODO, "backend", "Cache", 3);
        ProjectTask second = new ProjectTask(TaskStatus.COMPLETED, "docs", "Readme", 2);
        ProjectTask third = new ProjectTask(TaskStatus.TODO, " BACKEND ", "Queue", 5);
        ProjectTask fourth = new ProjectTask(TaskStatus.IN_PROGRESS, "db", "Schema", 8);
        List<ProjectTask> tasks = List.of(first, second, third, fourth);

        assertEquals(List.of(first, third), analytics.filterByStatus(tasks, TaskStatus.TODO));
        assertEquals(List.of(second), analytics.filterByStatus(tasks, TaskStatus.COMPLETED));
        assertEquals(List.of(fourth), analytics.filterByStatus(tasks, TaskStatus.IN_PROGRESS));
        assertEquals(List.of("BACKEND", "BACKEND", "DB", "DOCS"), analytics.sortedCategories(tasks));
        assertEquals(Map.of("BACKEND", 2L, "DB", 1L, "DOCS", 1L), analytics.countByCategory(tasks));
        assertEquals(Optional.of(fourth), analytics.maxEffort(tasks));
    }

    @Test
    void sortsByEffortThenByTitleAndKeepsInputUnchanged() {
        ProjectTask first = new ProjectTask(TaskStatus.TODO, "db", "Schema", 4);
        ProjectTask second = new ProjectTask(TaskStatus.TODO, "backend", "Cache", 4);
        ProjectTask third = new ProjectTask(TaskStatus.COMPLETED, "docs", "Tutorial", 1);
        List<ProjectTask> tasks = new ArrayList<>(List.of(first, second, third));
        List<ProjectTask> before = new ArrayList<>(tasks);

        analytics.filterByStatus(tasks, TaskStatus.TODO);
        analytics.sortedCategories(tasks);
        analytics.countByCategory(tasks);
        analytics.maxEffort(tasks);
        assertEquals(List.of(third, second, first), analytics.sortByEffortAndTitle(tasks));
        assertEquals(before, tasks);
    }
}
