package com.algolearn.content;

import com.algolearn.model.Level;
import com.algolearn.model.LevelId;
import com.algolearn.model.Question;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class LevelRepositoryTest {

    @Test
    void hasThreeLevelsInUnlockOrder() {
        List<Level> levels = LevelRepository.all();
        assertEquals(3, levels.size());
        assertEquals(LevelId.EASY, levels.get(0).id());
        assertEquals(LevelId.INTERMEDIATE, levels.get(1).id());
        assertEquals(LevelId.HARD, levels.get(2).id());
    }

    @Test
    void everyLevelHasThreeCompleteLessonsAndAFiveQuestionQuiz() {
        for (Level level : LevelRepository.all()) {
            assertEquals(3, level.lessons().size(), level.title() + " should have 3 lessons");
            assertEquals(5, level.quiz().size(), level.title() + " quiz should have 5 questions");
            level.lessons().forEach(lesson -> {
                assertFalse(lesson.summary().isBlank(), lesson.title() + " has no summary");
                assertFalse(lesson.explanation().isBlank(), lesson.title() + " has no explanation");
                assertFalse(lesson.steps().isEmpty(), lesson.title() + " has no steps");
                assertFalse(lesson.realLife().isBlank(), lesson.title() + " has no real-life example");
                assertFalse(lesson.javaCode().isBlank(), lesson.title() + " has no code");
            });
            level.quiz().forEach(q -> assertEquals(4, q.options().size(), q.prompt() + " needs 4 options"));
        }
    }

    /** Must match the answer key at the end of docs/quiz-questions.md. */
    @Test
    void answersMatchTheAnswerKey() {
        assertEquals("BCBBA", answerKey(LevelRepository.byId(LevelId.EASY)));
        assertEquals("BABCC", answerKey(LevelRepository.byId(LevelId.INTERMEDIATE)));
        assertEquals("CBDAC", answerKey(LevelRepository.byId(LevelId.HARD)));
    }

    private static String answerKey(Level level) {
        StringBuilder key = new StringBuilder();
        for (Question question : level.quiz()) {
            key.append(Question.letter(question.correctIndex()));
        }
        return key.toString();
    }

    @Test
    void byIdReturnsMatchingLevel() {
        assertEquals(LevelId.HARD, LevelRepository.byId(LevelId.HARD).id());
    }
}
