package ru.edu.orm;
import org.junit.jupiter.api.Test;
import ru.edu.orm.entity.QuestionType;
import ru.edu.orm.service.ApiException;
import ru.edu.orm.service.QuizScorer;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
class QuizScorerTest {
    private final Map<Long,QuizScorer.Key> keys = Map.of(
        1L,new QuizScorer.Key(QuestionType.SINGLE_CHOICE,Set.of(11L,12L),Set.of(11L)),
        2L,new QuizScorer.Key(QuestionType.MULTIPLE_CHOICE,Set.of(21L,22L,23L),Set.of(21L,22L)));
    @Test void fullScore() { assertThat(QuizScorer.score(keys,Map.of(1L,Set.of(11L),2L,Set.of(21L,22L)),60)).isEqualTo(new QuizScorer.Result(2,2,100,true)); }
    @Test void partialMultipleChoiceDoesNotCount() { assertThat(QuizScorer.score(keys,Map.of(1L,Set.of(11L),2L,Set.of(21L)),60)).isEqualTo(new QuizScorer.Result(1,2,50,false)); }
    @Test void missingAnswersAreWrong() { assertThat(QuizScorer.score(keys,Map.of(),60).score()).isZero(); }
    @Test void exactPassingBoundary() { assertThat(QuizScorer.score(keys,Map.of(1L,Set.of(11L)),50).passed()).isTrue(); }
    @Test void unknownQuestionRejected() { assertThatThrownBy(() -> QuizScorer.score(keys,Map.of(3L,Set.of(11L)),60)).isInstanceOf(ApiException.class); }
    @Test void foreignOptionRejected() { assertThatThrownBy(() -> QuizScorer.score(keys,Map.of(1L,Set.of(21L)),60)).isInstanceOf(ApiException.class); }
    @Test void multipleOptionsForSingleChoiceRejected() { assertThatThrownBy(() -> QuizScorer.score(keys,Map.of(1L,Set.of(11L,12L)),60)).isInstanceOf(ApiException.class); }
    @Test void invalidConfigurationRejected() { assertThatThrownBy(() -> QuizScorer.score(Map.of(1L,new QuizScorer.Key(QuestionType.SINGLE_CHOICE,Set.of(11L,12L),Set.of(11L,12L))),Map.of(),60)).isInstanceOf(ApiException.class); }
    @Test void emptyQuizRejected() { assertThatThrownBy(() -> QuizScorer.score(Map.of(),Map.of(),60)).isInstanceOf(ApiException.class); }
}
