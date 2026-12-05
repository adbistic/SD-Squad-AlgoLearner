package com.algolearn;

import com.algolearn.model.Level;
import com.algolearn.model.LevelId;
import com.algolearn.model.Visualization;
import com.algolearn.progress.ProgressManager;
import com.algolearn.quiz.Quiz;
import com.algolearn.ui.HomeView;
import com.algolearn.ui.LessonView;
import com.algolearn.ui.LevelView;
import com.algolearn.ui.QuizView;
import com.algolearn.ui.ResultView;
import com.algolearn.visualizer.GraphVisualizerView;
import com.algolearn.visualizer.SortVisualizerView;
import javafx.animation.FadeTransition;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.util.List;
import java.util.prefs.Preferences;

/**
 * Switches between screens. Every screen gets callbacks (back, next, ...) from
 * here, so the screens never need to know about each other. It also switches
 * between dark and light mode and remembers the student's choice.
 */
public class Navigator {

    private static final String THEME_KEY = "theme";
    private static final String LIGHT_CSS = App.class.getResource("light.css").toExternalForm();

    private final Scene scene;
    private final ProgressManager progress;
    private final List<Level> levels;
    private final Preferences preferences = Preferences.userNodeForPackage(Navigator.class);
    private boolean lightMode;

    public Navigator(Scene scene, ProgressManager progress, List<Level> levels) {
        this.scene = scene;
        this.progress = progress;
        this.levels = levels;
        this.lightMode = "light".equals(preferences.get(THEME_KEY, "dark"));
        applyTheme();
    }

    public void showHome() {
        show(new HomeView(levels, progress, this::showLevel, this::showLesson, this::resetProgress,
                lightMode, this::toggleTheme));
    }

    /** Switches between dark and light mode and remembers the choice for next time. */
    public void toggleTheme() {
        lightMode = !lightMode;
        preferences.put(THEME_KEY, lightMode ? "light" : "dark");
        applyTheme();
        showHome();
    }

    public boolean isLightMode() {
        return lightMode;
    }

    /** Light mode is styles.css plus light.css on top, which swaps the colours. */
    private void applyTheme() {
        scene.getStylesheets().remove(LIGHT_CSS);
        if (lightMode) {
            scene.getStylesheets().add(LIGHT_CSS);
        }
        scene.setFill(Color.web(lightMode ? "#F6F2F3" : "#120E10"));
    }

    public void showLevel(Level level) {
        show(new LevelView(level, progress,
                this::showHome,
                index -> showLesson(level, index),
                () -> showQuiz(level)));
    }

    public void showLesson(Level level, int index) {
        LevelId id = level.id();
        show(new LessonView(level, index, new LessonView.Actions() {
            @Override
            public void backToLevel() {
                showLevel(level);
            }

            @Override
            public void previousLesson() {
                showLesson(level, index - 1);
            }

            @Override
            public void nextLesson() {
                progress.completeLesson(id, index);
                showLesson(level, index + 1);
            }

            @Override
            public void startQuiz() {
                progress.completeLesson(id, index);
                showQuiz(level);
            }

            @Override
            public void watchItRun() {
                showVisualizer(level, index);
            }
        }));
    }

    public void showVisualizer(Level level, int lessonIndex) {
        Visualization type = level.lessons().get(lessonIndex).visualization();
        Runnable back = () -> showLesson(level, lessonIndex);
        show(type.isGraph() ? new GraphVisualizerView(type, back) : new SortVisualizerView(type, back));
    }

    public void showQuiz(Level level) {
        show(new QuizView(level, quiz -> showResult(level, quiz), () -> showLevel(level)));
    }

    public void showResult(Level level, Quiz quiz) {
        progress.recordQuizResult(level.id(), quiz.percent(), quiz.passed());
        Level next = level.id().next() == null ? null : levelById(level.id().next());
        show(new ResultView(level, next, quiz, new ResultView.Actions() {
            @Override
            public void retake() {
                showQuiz(level);
            }

            @Override
            public void backToLessons() {
                showLevel(level);
            }

            @Override
            public void continueToNextLevel() {
                showLevel(next);
            }

            @Override
            public void home() {
                showHome();
            }
        }));
    }

    private Level levelById(LevelId id) {
        return levels.stream().filter(level -> level.id() == id).findFirst().orElseThrow();
    }

    private void resetProgress() {
        progress.reset();
        showHome();
    }

    /** Puts a screen in the window with a short fade-in. */
    private void show(Parent screen) {
        scene.setRoot(screen);
        FadeTransition fade = new FadeTransition(Duration.millis(180), screen);
        fade.setFromValue(0.4);
        fade.setToValue(1);
        fade.play();
    }
}
