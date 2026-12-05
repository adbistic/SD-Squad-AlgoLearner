package com.algolearn.api;

/**
 * One quiz attempt, sent to {@code POST /api/progress/quiz-attempts} and listed
 * by {@code GET /api/progress/quiz-attempts}.
 *
 * @param level   "EASY", "INTERMEDIATE" or "HARD"
 * @param percent the score, 0 to 100
 * @param passed  true if the score reached the pass mark
 * @param takenAt when the server saved it (empty when the app sends it)
 */
public record QuizAttempt(String level, int percent, boolean passed, String takenAt) {

    public QuizAttempt(String level, int percent, boolean passed) {
        this(level, percent, passed, null);
    }
}
