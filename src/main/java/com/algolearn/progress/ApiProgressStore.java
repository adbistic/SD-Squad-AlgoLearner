package com.algolearn.progress;

import com.algolearn.api.ProgressSnapshot;
import com.algolearn.api.ProgressSnapshot.LessonDone;
import com.algolearn.api.QuizAttempt;
import com.algolearn.model.LevelId;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

/**
 * Saves progress on the AlgoLearn progress server, through its REST API.
 * Each method sends one HTTP request with JSON and checks the answer.
 */
public class ApiProgressStore implements ProgressStore {

    private static final Duration TIMEOUT = Duration.ofSeconds(3);

    private final URI baseUri;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
    private final ObjectMapper json = new ObjectMapper();

    /** @param serverUri for example http://localhost:8080 */
    public ApiProgressStore(URI serverUri) {
        this.baseUri = serverUri.resolve("/api/progress");
    }

    @Override
    public ProgressSnapshot load() {
        return read(send(request("").GET()), ProgressSnapshot.class);
    }

    @Override
    public void saveLesson(LevelId level, int index) {
        send(request("/lessons").POST(body(new LessonDone(level.name(), index))));
    }

    @Override
    public void saveQuizAttempt(LevelId level, int percent, boolean passed) {
        send(request("/quiz-attempts").POST(body(new QuizAttempt(level.name(), percent, passed))));
    }

    @Override
    public void reset() {
        send(request("").DELETE());
    }

    /** Every quiz attempt saved on the server, oldest first. */
    public List<QuizAttempt> quizHistory() {
        try {
            return json.readValue(send(request("/quiz-attempts").GET()), new TypeReference<>() {
            });
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create(baseUri + path))
                .timeout(TIMEOUT)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json");
    }

    private HttpRequest.BodyPublisher body(Object value) {
        try {
            return HttpRequest.BodyPublishers.ofString(json.writeValueAsString(value));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Sends the request and returns the answer's body; any error status becomes an exception. */
    private String send(HttpRequest.Builder request) {
        try {
            HttpResponse<String> response = http.send(request.build(), HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw new IllegalStateException("Progress server answered " + response.statusCode()
                        + " for " + response.request().uri());
            }
            return response.body();
        } catch (IOException e) {
            throw new UncheckedIOException("Progress server not reachable at " + baseUri, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while talking to the progress server", e);
        }
    }

    private <T> T read(String body, Class<T> type) {
        try {
            return json.readValue(body, type);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
