package edu.course.lab06;

import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StackTest {
    @Test
    void newStackIsEmpty() {
        Stack<String> stack = new Stack<>();
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void stringsAreRemovedInReverseOrder() {
        Stack<String> stack = new Stack<>();
        stack.push("first");
        stack.push("second");
        assertFalse(stack.isEmpty());
        assertEquals(2, stack.size());
        assertEquals("second", stack.peek());
        assertEquals(2, stack.size());
        assertEquals("second", stack.pop());
        assertEquals("first", stack.pop());
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void worksWithIntegers() {
        Stack<Integer> stack = new Stack<>();
        stack.push(1);
        stack.push(2);
        assertEquals(2, stack.peek());
        assertEquals(2, stack.pop());
        assertEquals(1, stack.pop());
    }

    @Test
    void emptyStackRejectsPopAndPeek() {
        Stack<String> stack = new Stack<>();
        assertThrows(NoSuchElementException.class, () -> stack.pop());
        assertThrows(NoSuchElementException.class, () -> stack.peek());
        stack.push("value");
        stack.pop();
        assertThrows(NoSuchElementException.class, () -> stack.pop());
        assertThrows(NoSuchElementException.class, () -> stack.peek());
    }

    @Test
    void rejectsNullWithoutChangingStack() {
        Stack<String> stack = new Stack<>();
        stack.push("value");
        assertThrows(IllegalArgumentException.class, () -> stack.push(null));
        assertEquals(1, stack.size());
        assertEquals("value", stack.peek());
    }
}
