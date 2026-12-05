package com.algolearn.server;

import com.algolearn.api.ProgressSnapshot;
import com.algolearn.api.ProgressSnapshot.LessonDone;
import com.algolearn.api.QuizAttempt;
import com.algolearn.model.LevelId;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * The REST API the desktop app talks to. Every request and answer is JSON.
 *
 * <pre>
 * GET    /api/progress                 everything: finished lessons, best scores, passes
 * POST   /api/progress/lessons         {"level":"EASY","index":0}
 * POST   /api/progress/quiz-attempts   {"level":"EASY","percent":80,"passed":true}
 * GET    /api/progress/quiz-attempts   the history of every quiz attempt
 * DELETE /api/progress                 reset everything
 * </pre>
 * Bad input (an unknown level, a score above 100, ...) is refused with
 * "400 Bad Request", so nothing wrong is ever saved.
 */
@RestController
@RequestMapping("/api/progress")
public class ProgressController {

    private static final int MAX_LESSONS_PER_LEVEL = 10;

    private final ProgressRepository repository;

    public ProgressController(ProgressRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public ProgressSnapshot progress() {
        return repository.load();
    }

    @PostMapping("/lessons")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void completeLesson(@RequestBody LessonDone lesson) {
        String level = checkLevel(lesson.level());
        if (lesson.index() < 0 || lesson.index() >= MAX_LESSONS_PER_LEVEL) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No lesson " + lesson.index());
        }
        repository.saveLesson(level, lesson.index());
    }

    @PostMapping("/quiz-attempts")
    @ResponseStatus(HttpStatus.CREATED)
    public void recordQuizAttempt(@RequestBody QuizAttempt attempt) {
        String level = checkLevel(attempt.level());
        if (attempt.percent() < 0 || attempt.percent() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Score must be 0 to 100");
        }
        repository.saveQuizAttempt(level, attempt.percent(), attempt.passed());
    }

    @GetMapping("/quiz-attempts")
    public List<QuizAttempt> quizAttempts() {
        return repository.quizAttempts();
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reset() {
        repository.deleteAll();
    }

    private static String checkLevel(String level) {
        try {
            return LevelId.valueOf(level).name();
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown level: " + level);
        }
    }
}
