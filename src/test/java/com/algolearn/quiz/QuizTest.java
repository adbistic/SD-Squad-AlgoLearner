package com.algolearn.quiz;

import com.algolearn.model.Question;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuizTest {

    private static Question question(int correctIndex) {
        return new Question("Topic", "Q?", List.of("a", "b", "c"), correctIndex, "because");
    }

    private final List<Question> fiveQuestions = List.of(
            question(0), question(1), question(2), question(0), question(1));

    @Test
    void perfectScorePasses() {
        Quiz quiz = new Quiz(fiveQuestions);
        int[] correct = {0, 1, 2, 0, 1};
        for (int answer : correct) {
            assertTrue(quiz.answer(answer));
            quiz.next();
        }
        assertTrue(quiz.isFinished());
        assertEquals(5, quiz.score());
        assertEquals(100, quiz.percent());
        assertTrue(quiz.passed());
        assertTrue(quiz.wrongAnswerIndexes().isEmpty());
    }

    @Test
    void threeOutOfFiveIsExactlyThePassMark() {
        Quiz quiz = new Quiz(fiveQuestions);
        int[] answers = {0, 1, 2, 2, 2}; // last two wrong
        for (int answer : answers) {
            quiz.answer(answer);
            quiz.next();
        }
        assertEquals(60, quiz.percent());
        assertTrue(quiz.passed());
        assertEquals(List.of(3, 4), quiz.wrongAnswerIndexes());
    }

    @Test
    void twoOutOfFiveFails() {
        Quiz quiz = new Quiz(fiveQuestions);
        int[] answers = {0, 1, 0, 2, 2};
        for (int answer : answers) {
            quiz.answer(answer);
            quiz.next();
        }
        assertEquals(40, quiz.percent());
        assertFalse(quiz.passed());
    }

    @Test
    void scoreSoFarCountsOnlyAnsweredQuestions() {
        Quiz quiz = new Quiz(fiveQuestions);
        assertEquals(0, quiz.answeredCount());
        quiz.answer(0);
        quiz.next();
        quiz.answer(2); // wrong
        assertEquals(2, quiz.answeredCount());
        assertEquals(1, quiz.score());
        assertTrue(quiz.isCorrectAt(0));
        assertFalse(quiz.isCorrectAt(1));
    }

    @Test
    void cannotAnswerTwiceOrSkip() {
        Quiz quiz = new Quiz(fiveQuestions);
        assertThrows(IllegalStateException.class, quiz::next);
        quiz.answer(0);
        assertThrows(IllegalStateException.class, () -> quiz.answer(1));
    }

    @Test
    void nextReturnsFalseOnLastQuestion() {
        Quiz quiz = new Quiz(List.of(question(0)));
        quiz.answer(0);
        assertTrue(quiz.isLastQuestion());
        assertFalse(quiz.next());
    }

    @Test
    void rejectsInvalidOptionAndEmptyQuiz() {
        Quiz quiz = new Quiz(fiveQuestions);
        assertThrows(IllegalArgumentException.class, () -> quiz.answer(9));
        assertThrows(IllegalArgumentException.class, () -> new Quiz(List.of()));
    }
}
