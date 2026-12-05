package com.algolearn.api;

import java.util.List;

/**
 * Everything the server knows about the student's progress, sent as JSON by
 * {@code GET /api/progress}. The app and the server both use these records, so
 * they always agree on the format.
 *
 * @param completedLessons every finished lesson
 * @param levels           best score and pass for each level that has a quiz attempt
 */
public record ProgressSnapshot(List<LessonDone> completedLessons, List<LevelResult> levels) {

    /** One finished lesson, e.g. level "EASY", index 0. */
    public record LessonDone(String level, int index) {
    }

    /** The best quiz score of a level and whether it was ever passed. */
    public record LevelResult(String level, int bestScore, boolean passed) {
    }

    public static ProgressSnapshot empty() {
        return new ProgressSnapshot(List.of(), List.of());
    }
}
