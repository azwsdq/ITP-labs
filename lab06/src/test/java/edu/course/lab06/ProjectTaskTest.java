package edu.course.lab06;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ProjectTaskTest {
    @Test
    void storesFields() {
        ProjectTask task = new ProjectTask("1", TaskStatus.TODO, "backend", 4);
        assertEquals("1", task.getId());
        assertEquals(TaskStatus.TODO, task.getStatus());
        assertEquals("backend", task.getCategory());
        assertEquals(4, task.getEstimatedHours());
    }

    @Test
    void rejectsInvalidFields() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProjectTask(null, TaskStatus.TODO, "backend", 4));
        assertThrows(IllegalArgumentException.class,
                () -> new ProjectTask(" ", TaskStatus.TODO, "backend", 4));
        assertThrows(IllegalArgumentException.class,
                () -> new ProjectTask("1", null, "backend", 4));
        assertThrows(IllegalArgumentException.class,
                () -> new ProjectTask("1", TaskStatus.TODO, null, 4));
        assertThrows(IllegalArgumentException.class,
                () -> new ProjectTask("1", TaskStatus.TODO, " ", 4));
        assertThrows(IllegalArgumentException.class,
                () -> new ProjectTask("1", TaskStatus.TODO, "backend", 0));
        assertThrows(IllegalArgumentException.class,
                () -> new ProjectTask("1", TaskStatus.TODO, "backend", -1));
    }
}
