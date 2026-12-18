package edu.course.lab07;

import java.util.Comparator;
import java.util.List;

public final class WordPreparation {
    public List<String> normalizeWords(List<String> words) {
        return words.stream()
                .filter(word -> !word.isEmpty())
                .map(String::toUpperCase)
                .sorted(Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder()))
                .toList();
    }
}
