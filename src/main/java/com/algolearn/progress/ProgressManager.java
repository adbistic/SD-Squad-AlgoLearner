package com.algolearn.progress;

import com.algolearn.api.ProgressSnapshot;
import com.algolearn.model.LevelId;

import java.net.URI;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Remembers the student's progress: finished lessons, passed levels and best
 * quiz scores. The screens only ask this class; where the data is kept is the
 * job of a {@link ProgressStore}: the progress server (normally) or a local
 * file (when the server isn't running).
 * <p>
 * Everything is loaded once at start and kept in memory, so the screens get
 * answers instantly. Every change is sent to the store straight away.
 * <p>
 * Unlock rule: the first level is always open; every other level opens once
 * the level before it has been passed.
 */
public class ProgressManager {

    /** Where the progress server runs, unless -Dalgolearn.server=... says otherwise. */
    public static final String DEFAULT_SERVER = "http://localhost:8080";

    private final ProgressStore store;
    private final Set<String> completedLessons = new HashSet<>();
    private final Map<LevelId, Integer> bestScores = new EnumMap<>(LevelId.class);
    private final Set<LevelId> passed = EnumSet.noneOf(LevelId.class);

    public ProgressManager(ProgressStore store) {
        this(store, store.load());
    }

    /** Progress kept in the given file (used by the tests and as the offline fallback). */
    public ProgressManager(Path file) {
        this(new FileProgressStore(file));
    }

    private ProgressManager(ProgressStore store, ProgressSnapshot snapshot) {
        this.store = store;
        for (ProgressSnapshot.LessonDone lesson : snapshot.completedLessons()) {
            completedLessons.add(lessonKey(LevelId.valueOf(lesson.level()), lesson.index()));
        }
        for (ProgressSnapshot.LevelResult result : snapshot.levels()) {
            LevelId level = LevelId.valueOf(result.level());
            bestScores.put(level, result.bestScore());
            if (result.passed()) {
                passed.add(level);
            }
        }
    }

    /**
     * Connects to the progress server. If it isn't running, the app still works:
     * progress is saved in ~/.algolearn/progress.properties instead.
     */
    public static ProgressManager createDefault() {
        String server = System.getProperty("algolearn.server", DEFAULT_SERVER);
        ApiProgressStore api = new ApiProgressStore(URI.create(server));
        try {
            ProgressManager manager = new ProgressManager(api, api.load());
            System.out.println("Progress: connected to the progress server at " + server);
            return manager;
        } catch (RuntimeException e) {
            Path file = Path.of(System.getProperty("user.home"), ".algolearn", "progress.properties");
            System.out.println("Progress: the progress server at " + server + " is not running, "
                    + "so progress is saved in " + file);
            return new ProgressManager(file);
        }
    }

    /** True when progress is saved on the progress server, false when it's saved in a local file. */
    public boolean isConnectedToServer() {
        return store instanceof ApiProgressStore;
    }

    // ---------- Levels and quiz scores ----------

    public boolean isUnlocked(LevelId level) {
        LevelId previous = level.previous();
        return previous == null || isPassed(previous);
    }

    public boolean isPassed(LevelId level) {
        return passed.contains(level);
    }

    /** Best quiz percentage for the level, or -1 if the quiz was never taken. */
    public int bestScore(LevelId level) {
        return bestScores.getOrDefault(level, -1);
    }

    public int passedCount() {
        return passed.size();
    }

    /** Saves a quiz attempt. A pass is never taken away by a later, worse attempt. */
    public void recordQuizResult(LevelId level, int percent, boolean passedNow) {
        if (percent > bestScore(level)) {
            bestScores.put(level, percent);
        }
        if (passedNow) {
            passed.add(level);
        }
        safely(() -> store.saveQuizAttempt(level, percent, passedNow));
    }

    // ---------- Lessons ----------

    /** Marks lesson {@code index} of the level as finished. */
    public void completeLesson(LevelId level, int index) {
        if (completedLessons.add(lessonKey(level, index))) {
            safely(() -> store.saveLesson(level, index));
        }
    }

    public boolean isLessonCompleted(LevelId level, int index) {
        return completedLessons.contains(lessonKey(level, index));
    }

    /** How many of the first {@code lessonCount} lessons of the level are finished. */
    public int completedLessons(LevelId level, int lessonCount) {
        int count = 0;
        for (int i = 0; i < lessonCount; i++) {
            if (isLessonCompleted(level, i)) {
                count++;
            }
        }
        return count;
    }

    /** True once the student has finished a lesson or taken the quiz of this level. */
    public boolean isStarted(LevelId level, int lessonCount) {
        return completedLessons(level, lessonCount) > 0 || bestScore(level) >= 0;
    }

    // ---------- Saving ----------

    public void reset() {
        completedLessons.clear();
        bestScores.clear();
        passed.clear();
        safely(store::reset);
    }

    private static String lessonKey(LevelId level, int index) {
        return level.name() + ":" + index;
    }

    /** Losing one save is annoying but must never crash the app, so errors are reported, not thrown. */
    private static void safely(Runnable save) {
        try {
            save.run();
        } catch (RuntimeException e) {
            System.err.println("Could not save progress: " + e.getMessage());
        }
    }
}
