package edu.course.lab06;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TaskAnalyticsTest {
    private final TaskAnalytics analytics = new TaskAnalytics();

    @Test
    void countsTasksByStatus() {
        List<ProjectTask> tasks = List.of(
                new ProjectTask("1", TaskStatus.TODO, "backend", 4),
                new ProjectTask("2", TaskStatus.COMPLETED, "frontend", 2),
                new ProjectTask("3", TaskStatus.TODO, "backend", 1),
                new ProjectTask("4", TaskStatus.IN_PROGRESS, "tests", 3));
        assertEquals(Map.of(TaskStatus.TODO, 2, TaskStatus.COMPLETED, 1,
                TaskStatus.IN_PROGRESS, 1), analytics.countByStatus(tasks));
    }

    @Test
    void returnsUniqueCategories() {
        List<ProjectTask> tasks = List.of(
                new ProjectTask("1", TaskStatus.TODO, "backend", 4),
                new ProjectTask("2", TaskStatus.TODO, "frontend", 2),
                new ProjectTask("3", TaskStatus.TODO, "backend", 1));
        assertEquals(Set.of("backend", "frontend"), analytics.uniqueCategories(tasks));
    }

    @Test
    void sortsCopyByHoursThenIdWithoutChangingOriginal() {
        ProjectTask last = new ProjectTask("c", TaskStatus.TODO, "backend", Integer.MAX_VALUE);
        ProjectTask second = new ProjectTask("b", TaskStatus.TODO, "backend", 2);
        ProjectTask first = new ProjectTask("a", TaskStatus.TODO, "frontend", 2);
        List<ProjectTask> tasks = new ArrayList<>(List.of(last, second, first));
        List<ProjectTask> sorted = analytics.sortByEstimatedHoursAndId(tasks);
        assertEquals(List.of(first, second, last), sorted);
        assertEquals(List.of(last, second, first), tasks);
        assertNotSame(tasks, sorted);
        sorted.clear();
        assertEquals(3, tasks.size());
    }

    @Test
    void handlesEmptyList() {
        List<ProjectTask> tasks = new ArrayList<>();
        assertTrue(analytics.countByStatus(tasks).isEmpty());
        assertTrue(analytics.uniqueCategories(tasks).isEmpty());
        List<ProjectTask> sorted = analytics.sortByEstimatedHoursAndId(tasks);
        assertTrue(sorted.isEmpty());
        assertNotSame(tasks, sorted);
    }
}
