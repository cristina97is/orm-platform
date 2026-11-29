package ru.edu.orm.service;
import java.util.*;
import ru.edu.orm.entity.QuestionType;
public final class QuizScorer {
    private QuizScorer() {}
    public record Key(QuestionType type, Set<Long> available, Set<Long> correct) {}
    public record Result(int score, int total, int percent, boolean passed) {}
    public static Result score(Map<Long, Key> keys, Map<Long, Set<Long>> answers, int passing) {
        if (keys.isEmpty()) throw ApiException.invalid("Quiz has no questions");
        if (!keys.keySet().containsAll(answers.keySet())) throw ApiException.invalid("Answer contains an unknown question");
        int correct = 0;
        for (var entry : keys.entrySet()) {
            Key key = entry.getValue();
            if (key.available().size() < 2 || key.correct().isEmpty() || !key.available().containsAll(key.correct()) ||
                (key.type() == QuestionType.SINGLE_CHOICE && key.correct().size() != 1)) throw ApiException.conflict("Quiz question is not configured correctly");
            Set<Long> selected = answers.getOrDefault(entry.getKey(), Set.of());
            if (selected == null || !key.available().containsAll(selected)) throw ApiException.invalid("Answer contains an option from another question");
            if (key.type() == QuestionType.SINGLE_CHOICE && selected.size() > 1) throw ApiException.invalid("Only one option may be selected");
            if (key.correct().equals(selected)) correct++;
        }
        int percent = (int) Math.round(100.0 * correct / keys.size());
        return new Result(correct, keys.size(), percent, 100L*correct >= (long)passing*keys.size());
    }
}
