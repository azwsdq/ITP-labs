package edu.course.lab07;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WordPreparationTest {
    @Test
    void filtersConvertsAndSortsWordsWithoutChangingInput() {
        List<String> words = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        List<String> original = new ArrayList<>(words);

        List<String> result = new WordPreparation().normalizeWords(words);

        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), result);
        assertEquals(original, words);
    }

    @Test
    void returnsEmptyListWhenAllWordsAreEmpty() {
        List<String> words = new ArrayList<>(List.of("", ""));
        List<String> original = new ArrayList<>(words);

        assertEquals(List.of(), new WordPreparation().normalizeWords(words));
        assertEquals(original, words);
    }
}
