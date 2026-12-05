package com.algolearn.server;

import com.algolearn.api.ProgressSnapshot;
import com.algolearn.api.QuizAttempt;
import com.algolearn.model.LevelId;
import com.algolearn.progress.ApiProgressStore;
import com.algolearn.progress.ProgressManager;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Starts the real progress server (on a free port, with an in-memory database)
 * and talks to it over HTTP, exactly like the app does.
 */
class ProgressServerTest {

    private static ConfigurableApplicationContext server;
    private static URI serverUri;
    private static ApiProgressStore store;

    @BeforeAll
    static void startServer() {
        server = SpringApplication.run(ProgressServer.class,
                "--server.port=0",
                "--spring.datasource.url=jdbc:h2:mem:algolearn-test;DB_CLOSE_DELAY=-1",
                "--spring.h2.console.enabled=false",
                "--spring.main.banner-mode=off");
        serverUri = URI.create("http://localhost:" + server.getEnvironment().getProperty("local.server.port"));
        store = new ApiProgressStore(serverUri);
    }

    @AfterAll
    static void stopServer() {
        server.close();
    }

    @BeforeEach
    void emptyDatabase() {
        store.reset();
    }

    @Test
    void emptyDatabaseHasNoProgress() {
        ProgressSnapshot snapshot = store.load();
        assertTrue(snapshot.completedLessons().isEmpty());
        assertTrue(snapshot.levels().isEmpty());
    }

    @Test
    void finishingALessonTwiceSavesItOnce() {
        store.saveLesson(LevelId.EASY, 1);
        store.saveLesson(LevelId.EASY, 1);
        assertEquals(List.of(new ProgressSnapshot.LessonDone("EASY", 1)), store.load().completedLessons());
    }

    @Test
    void bestScoreAndPassAreWorkedOutFromAllAttempts() {
        store.saveQuizAttempt(LevelId.EASY, 40, false);
        store.saveQuizAttempt(LevelId.EASY, 80, true);
        store.saveQuizAttempt(LevelId.EASY, 20, false);
        assertEquals(List.of(new ProgressSnapshot.LevelResult("EASY", 80, true)), store.load().levels());
    }

    @Test
    void everyQuizAttemptIsKeptInTheHistory() {
        store.saveQuizAttempt(LevelId.EASY, 40, false);
        store.saveQuizAttempt(LevelId.EASY, 100, true);
        List<QuizAttempt> history = store.quizHistory();
        assertEquals(2, history.size());
        assertEquals(40, history.get(0).percent());
        assertEquals(100, history.get(1).percent());
    }

    @Test
    void progressSurvivesRestartingTheApp() {
        ProgressManager firstRun = new ProgressManager(store);
        firstRun.completeLesson(LevelId.EASY, 0);
        firstRun.recordQuizResult(LevelId.EASY, 80, true);

        ProgressManager secondRun = new ProgressManager(store);
        assertTrue(secondRun.isLessonCompleted(LevelId.EASY, 0));
        assertTrue(secondRun.isUnlocked(LevelId.INTERMEDIATE));
        assertFalse(secondRun.isUnlocked(LevelId.HARD));
        assertTrue(secondRun.isConnectedToServer());
    }

    @Test
    void resetDeletesEverything() {
        store.saveLesson(LevelId.HARD, 2);
        store.saveQuizAttempt(LevelId.HARD, 60, true);
        store.reset();
        assertTrue(store.load().completedLessons().isEmpty());
        assertTrue(store.load().levels().isEmpty());
    }

    @Test
    void badInputIsRefused() throws Exception {
        HttpClient http = HttpClient.newHttpClient();
        HttpResponse<String> unknownLevel = http.send(post("/lessons", "{\"level\":\"EXPERT\",\"index\":0}"),
                HttpResponse.BodyHandlers.ofString());
        HttpResponse<String> scoreTooHigh = http.send(post("/quiz-attempts",
                "{\"level\":\"EASY\",\"percent\":150,\"passed\":true}"), HttpResponse.BodyHandlers.ofString());
        assertEquals(400, unknownLevel.statusCode());
        assertEquals(400, scoreTooHigh.statusCode());
        assertTrue(store.load().levels().isEmpty());
    }

    private static HttpRequest post(String path, String json) {
        return HttpRequest.newBuilder(serverUri.resolve("/api/progress" + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
    }
}
