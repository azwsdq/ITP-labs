package edu.course.lab06;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class BoxTest {
    @Test
    void storesAndChangesString() {
        Box<String> box = new Box<>("Java");
        assertEquals("Java", box.get());
        box.set("Collections");
        assertEquals("Collections", box.get());
        // box.set(10); // Не компилируется: Box<String> принимает только String.
    }

    @Test
    void storesAndChangesInteger() {
        Box<Integer> box = new Box<>(10);
        assertEquals(10, box.get());
        box.set(20);
        assertEquals(20, box.get());
    }
}
