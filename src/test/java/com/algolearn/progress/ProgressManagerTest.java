package com.algolearn.progress;

import com.algolearn.model.LevelId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProgressManagerTest {

    @TempDir
    Path tempDir;

    private ProgressManager newManager() {
        return new ProgressManager(tempDir.resolve("progress.properties"));
    }

    @Test
    void onlyEasyIsUnlockedAtStart() {
        ProgressManager progress = newManager();
        assertTrue(progress.isUnlocked(LevelId.EASY));
        assertFalse(progress.isUnlocked(LevelId.INTERMEDIATE));
        assertFalse(progress.isUnlocked(LevelId.HARD));
        assertEquals(-1, progress.bestScore(LevelId.EASY));
    }

    @Test
    void passingALevelUnlocksTheNextOne() {
        ProgressManager progress = newManager();
        progress.recordQuizResult(LevelId.EASY, 80, true);
        assertTrue(progress.isUnlocked(LevelId.INTERMEDIATE));
        assertFalse(progress.isUnlocked(LevelId.HARD));
        assertEquals(1, progress.passedCount());
    }

    @Test
    void failingDoesNotUnlockButKeepsBestScore() {
        ProgressManager progress = newManager();
        progress.recordQuizResult(LevelId.EASY, 40, false);
        assertFalse(progress.isUnlocked(LevelId.INTERMEDIATE));
        assertEquals(40, progress.bestScore(LevelId.EASY));
    }

    @Test
    void worseAttemptDoesNotLowerBestScoreOrRemovePass() {
        ProgressManager progress = newManager();
        progress.recordQuizResult(LevelId.EASY, 100, true);
        progress.recordQuizResult(LevelId.EASY, 20, false);
        assertEquals(100, progress.bestScore(LevelId.EASY));
        assertTrue(progress.isPassed(LevelId.EASY));
    }

    @Test
    void finishedLessonsAreRemembered() {
        ProgressManager progress = newManager();
        assertFalse(progress.isStarted(LevelId.EASY, 3));
        progress.completeLesson(LevelId.EASY, 0);
        progress.completeLesson(LevelId.EASY, 2);
        assertTrue(progress.isLessonCompleted(LevelId.EASY, 0));
        assertFalse(progress.isLessonCompleted(LevelId.EASY, 1));
        assertEquals(2, progress.completedLessons(LevelId.EASY, 3));
        assertTrue(progress.isStarted(LevelId.EASY, 3));
        assertEquals(0, progress.completedLessons(LevelId.INTERMEDIATE, 3));
    }

    @Test
    void progressIsSavedToDisk() {
        ProgressManager first = newManager();
        first.recordQuizResult(LevelId.EASY, 80, true);
        first.completeLesson(LevelId.EASY, 1);
        ProgressManager reloaded = newManager();
        assertTrue(reloaded.isPassed(LevelId.EASY));
        assertEquals(80, reloaded.bestScore(LevelId.EASY));
        assertTrue(reloaded.isLessonCompleted(LevelId.EASY, 1));
    }

    @Test
    void resetClearsEverything() {
        ProgressManager progress = newManager();
        progress.recordQuizResult(LevelId.EASY, 80, true);
        progress.completeLesson(LevelId.EASY, 0);
        progress.reset();
        assertFalse(newManager().isPassed(LevelId.EASY));
        assertFalse(progress.isLessonCompleted(LevelId.EASY, 0));
        assertEquals(0, progress.passedCount());
    }
}
