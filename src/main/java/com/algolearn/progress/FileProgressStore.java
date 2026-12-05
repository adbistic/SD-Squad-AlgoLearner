package com.algolearn.progress;

import com.algolearn.api.ProgressSnapshot;
import com.algolearn.api.ProgressSnapshot.LessonDone;
import com.algolearn.api.ProgressSnapshot.LevelResult;
import com.algolearn.model.LevelId;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Saves progress in a small properties file on this computer. Used when the
 * progress server isn't running, so the app always works.
 */
public class FileProgressStore implements ProgressStore {

    private static final String PASSED_SUFFIX = ".passed";
    private static final String BEST_SUFFIX = ".bestScore";
    private static final String LESSON_INFIX = ".lesson.";
    private static final int MAX_LESSONS_PER_LEVEL = 10;

    private final Path file;
    private final Properties properties = new Properties();

    public FileProgressStore(Path file) {
        this.file = file;
        readFile();
    }

    @Override
    public ProgressSnapshot load() {
        List<LessonDone> lessons = new ArrayList<>();
        List<LevelResult> levels = new ArrayList<>();
        for (LevelId level : LevelId.values()) {
            for (int i = 0; i < MAX_LESSONS_PER_LEVEL; i++) {
                if (Boolean.parseBoolean(properties.getProperty(level.name() + LESSON_INFIX + i))) {
                    lessons.add(new LessonDone(level.name(), i));
                }
            }
            String best = properties.getProperty(level.name() + BEST_SUFFIX);
            if (best != null) {
                try {
                    levels.add(new LevelResult(level.name(), Integer.parseInt(best),
                            Boolean.parseBoolean(properties.getProperty(level.name() + PASSED_SUFFIX))));
                } catch (NumberFormatException e) {
                    System.err.println("Ignoring a broken best score in " + file);
                }
            }
        }
        return new ProgressSnapshot(lessons, levels);
    }

    @Override
    public void saveLesson(LevelId level, int index) {
        properties.setProperty(level.name() + LESSON_INFIX + index, "true");
        writeFile();
    }

    @Override
    public void saveQuizAttempt(LevelId level, int percent, boolean passed) {
        String key = level.name() + BEST_SUFFIX;
        int best = -1;
        try {
            best = Integer.parseInt(properties.getProperty(key, "-1"));
        } catch (NumberFormatException e) {
            // a broken value counts as "no score yet"
        }
        if (percent > best) {
            properties.setProperty(key, Integer.toString(percent));
        }
        if (passed) {
            properties.setProperty(level.name() + PASSED_SUFFIX, "true");
        }
        writeFile();
    }

    @Override
    public void reset() {
        properties.clear();
        writeFile();
    }

    private void readFile() {
        if (!Files.exists(file)) {
            return;
        }
        try (InputStream in = Files.newInputStream(file)) {
            properties.load(in);
        } catch (IOException e) {
            System.err.println("Could not read progress file " + file + ": " + e.getMessage());
        }
    }

    private void writeFile() {
        try {
            Path parent = file.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (OutputStream out = Files.newOutputStream(file)) {
                properties.store(out, "AlgoLearn progress");
            }
        } catch (IOException e) {
            // Losing progress is annoying but should never crash the app.
            System.err.println("Could not save progress file " + file + ": " + e.getMessage());
        }
    }
}
