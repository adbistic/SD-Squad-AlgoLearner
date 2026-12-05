package com.algolearn.server;

import com.algolearn.api.ProgressSnapshot;
import com.algolearn.api.ProgressSnapshot.LessonDone;
import com.algolearn.api.ProgressSnapshot.LevelResult;
import com.algolearn.api.QuizAttempt;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * All SQL for the progress database lives here. The tables are created by
 * schema.sql when the server starts.
 * <p>
 * The database only stores facts: which lessons were finished and every quiz
 * attempt. The best score and "passed" are worked out with SQL, so a later,
 * worse attempt can never lower the best score or take a pass away.
 */
@Repository
public class ProgressRepository {

    private final JdbcTemplate jdbc;

    public ProgressRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public ProgressSnapshot load() {
        List<LessonDone> lessons = jdbc.query(
                "SELECT level, lesson_index FROM lesson_progress ORDER BY level, lesson_index",
                (row, i) -> new LessonDone(row.getString("level"), row.getInt("lesson_index")));
        List<LevelResult> levels = jdbc.query(
                "SELECT level, MAX(percent) AS best_score, "
                        + "MAX(CASE WHEN passed THEN 1 ELSE 0 END) AS ever_passed "
                        + "FROM quiz_attempt GROUP BY level ORDER BY level",
                (row, i) -> new LevelResult(row.getString("level"), row.getInt("best_score"),
                        row.getInt("ever_passed") == 1));
        return new ProgressSnapshot(lessons, levels);
    }

    /** Marks a lesson as finished. Finishing it again changes nothing. */
    public void saveLesson(String level, int index) {
        jdbc.update("MERGE INTO lesson_progress (level, lesson_index) KEY (level, lesson_index) VALUES (?, ?)",
                level, index);
    }

    public void saveQuizAttempt(String level, int percent, boolean passed) {
        jdbc.update("INSERT INTO quiz_attempt (level, percent, passed) VALUES (?, ?, ?)", level, percent, passed);
    }

    /** Every quiz attempt, oldest first. */
    public List<QuizAttempt> quizAttempts() {
        return jdbc.query("SELECT level, percent, passed, taken_at FROM quiz_attempt ORDER BY id",
                (row, i) -> new QuizAttempt(row.getString("level"), row.getInt("percent"),
                        row.getBoolean("passed"), row.getTimestamp("taken_at").toLocalDateTime().toString()));
    }

    public void deleteAll() {
        jdbc.update("DELETE FROM lesson_progress");
        jdbc.update("DELETE FROM quiz_attempt");
    }
}
