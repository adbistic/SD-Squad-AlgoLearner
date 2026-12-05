package com.algolearn.ui;

import com.algolearn.model.Lesson;
import com.algolearn.model.Level;
import com.algolearn.model.LevelId;
import com.algolearn.progress.ProgressManager;
import com.algolearn.quiz.Quiz;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Start screen: a welcome, the overall progress, an "Up next" shortcut to the
 * next lesson and one card per level. The sun/moon button switches between
 * dark and light mode.
 */
public final class HomeView extends BorderPane {

    private static final String SUN = "M12 7a5 5 0 1 0 0 10a5 5 0 1 0 0-10z M11 1h2v3h-2z M11 20h2v3h-2z "
            + "M1 11h3v2H1z M20 11h3v2h-3z M4.2 2.8l2.1 2.1-1.4 1.4-2.1-2.1z M17.7 16.3l2.1 2.1-1.4 1.4-2.1-2.1z "
            + "M2.8 19.8l2.1-2.1 1.4 1.4-2.1 2.1z M16.3 6.3l2.1-2.1 1.4 1.4-2.1 2.1z";
    private static final String MOON = "M21 12.8A9 9 0 1 1 11.2 3a7 7 0 0 0 9.8 9.8z";

    private final ProgressManager progress;

    public HomeView(List<Level> levels, ProgressManager progress, Consumer<Level> onOpenLevel,
                    BiConsumer<Level, Integer> onOpenLesson, Runnable onResetProgress,
                    boolean lightMode, Runnable onToggleTheme) {
        this.progress = progress;

        Button avatar = Components.avatar();
        MenuItem reset = new MenuItem("Reset progress");
        reset.setOnAction(e -> {
            if (Components.confirm(this, "Reset all progress?",
                    "This deletes your finished lessons and quiz scores, and locks the "
                            + "Intermediate and Hard levels again.", "Reset")) {
                onResetProgress.run();
            }
        });
        ContextMenu menu = new ContextMenu(reset);
        avatar.setOnAction(e -> menu.show(avatar, javafx.geometry.Side.BOTTOM, -120, 8));

        // In dark mode the button offers light mode (sun), and the other way round (moon).
        SVGPath themeIcon = new SVGPath();
        themeIcon.setContent(lightMode ? MOON : SUN);
        themeIcon.getStyleClass().add("icon");
        themeIcon.setScaleX(0.7);
        themeIcon.setScaleY(0.7);
        Button theme = Components.button(lightMode ? "Dark mode" : "Light mode", "btn-secondary",
                new Group(themeIcon), onToggleTheme);
        theme.getStyleClass().add("btn-small");
        theme.setFocusTraversable(false);

        setTop(Components.topBar(Components.logo(), null, null, theme,
                Components.label("Welcome back, Student", "muted", "small"), avatar));

        VBox hero = new VBox(8,
                Components.label("Learn algorithms, step by step", "title"),
                Components.label("Read the lessons, pass the milestone quiz and unlock the next level.", "muted"));
        HBox.setHgrow(hero, Priority.ALWAYS);

        HBox top = new HBox(24, hero, progressCard(levels.size()));
        top.setAlignment(Pos.CENTER_LEFT);

        GridPane cards = new GridPane();
        cards.setHgap(24);
        for (int i = 0; i < levels.size(); i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(100.0 / levels.size());
            cards.getColumnConstraints().add(column);
            cards.add(levelCard(levels.get(i), onOpenLevel), i, 0);
        }

        VBox content = new VBox(20, top, upNext(levels, onOpenLevel, onOpenLesson), cards);
        setCenter(Components.page(content));
    }

    /**
     * A strip that points to what the student should do next: the first
     * unfinished lesson, the milestone quiz, or nothing once every level is passed.
     */
    private HBox upNext(List<Level> levels, Consumer<Level> onOpenLevel, BiConsumer<Level, Integer> onOpenLesson) {
        Level current = levels.stream()
                .filter(level -> progress.isUnlocked(level.id()) && !progress.isPassed(level.id()))
                .findFirst()
                .orElse(null);

        HBox strip = new HBox(18);
        strip.setAlignment(Pos.CENTER_LEFT);
        strip.getStyleClass().add("up-next");

        if (current == null) {
            strip.getStyleClass().add("level-easy");
            Label star = Components.label("★", "num-tile", "tone-level-easy");
            star.setMinSize(44, 44);
            strip.getChildren().addAll(star, new VBox(2,
                    Components.label("ALL DONE", "up-next-kicker"),
                    Components.label("You passed every level", "h3"),
                    Components.label("Open any level below to review a lesson.", "muted", "small")));
            return strip;
        }

        int lessonCount = current.lessons().size();
        int nextLesson = -1;
        for (int i = 0; i < lessonCount; i++) {
            if (!progress.isLessonCompleted(current.id(), i)) {
                nextLesson = i;
                break;
            }
        }

        String title;
        String detail;
        Button go;
        if (nextLesson >= 0) {
            int index = nextLesson;
            title = current.lessons().get(index).title();
            detail = current.id().displayName() + " · Lesson " + (index + 1) + " of " + lessonCount;
            go = Components.button(progress.isStarted(current.id(), lessonCount) ? "Continue ›" : "Start lesson ›",
                    "btn-primary", () -> onOpenLesson.accept(current, index));
        } else {
            title = current.id().displayName() + " milestone quiz";
            detail = "All lessons done · pass with " + Quiz.PASS_PERCENT + "% to unlock the next level";
            go = Components.button("Open level ›", "btn-primary", () -> onOpenLevel.accept(current));
        }

        strip.getStyleClass().add(current.styleClass());
        VBox text = new VBox(2,
                Components.label("UP NEXT", "up-next-kicker"),
                Components.label(title, "h3"),
                Components.label(detail, "muted", "small"));
        HBox.setHgrow(text, Priority.ALWAYS);
        strip.getChildren().addAll(Components.numberTile(current.id(), 44), text, go);
        return strip;
    }

    private VBox progressCard(int levelCount) {
        int passed = progress.passedCount();
        HBox heading = new HBox(Components.label("Your progress", "h3"), Components.hSpacer(),
                Components.label(passed + " of " + levelCount + " levels", "muted", "small"));
        heading.setAlignment(Pos.CENTER_LEFT);
        VBox card = Components.card(12, heading, Components.progressBar((double) passed / levelCount));
        card.setStyle("-fx-padding: 18 22 18 22;");
        card.setPrefWidth(340);
        card.setMinWidth(300);
        return card;
    }

    private VBox levelCard(Level level, Consumer<Level> onOpenLevel) {
        LevelId id = level.id();
        boolean unlocked = progress.isUnlocked(id);
        boolean passed = progress.isPassed(id);
        boolean started = progress.isStarted(id, level.lessons().size());

        Label status;
        if (passed) {
            status = Components.badge("✓ Passed · " + progress.bestScore(id) + "%", "success");
        } else if (!unlocked) {
            status = Components.badge("Locked", "neutral");
            status.setGraphic(Icons.lock());
            status.getGraphic().setStyle("-fx-fill: -muted; -fx-scale-x: 0.75; -fx-scale-y: 0.75;");
        } else if (started) {
            status = Components.badge("In progress", "primary");
        } else {
            status = Components.badge("Not started", "neutral");
        }
        HBox header = new HBox(Components.numberTile(id, 52), Components.hSpacer(), status);
        header.setAlignment(Pos.TOP_LEFT);

        VBox lessons = new VBox(10);
        for (int i = 0; i < level.lessons().size(); i++) {
            Lesson lesson = level.lessons().get(i);
            Node marker;
            if (progress.isLessonCompleted(id, i)) {
                // A finished lesson gets a small tick instead of a dot.
                SVGPath tick = Icons.check();
                tick.getStyleClass().addAll("lesson-tick", level.styleClass());
                tick.setScaleX(0.8);
                tick.setScaleY(0.8);
                marker = new Group(tick);
            } else {
                Region bullet = new Region();
                bullet.getStyleClass().addAll("bullet", level.styleClass());
                marker = bullet;
            }
            StackPane markerBox = new StackPane(marker);
            markerBox.setMinWidth(14);
            markerBox.setMaxWidth(14);
            HBox row = new HBox(10, markerBox, Components.label(lesson.title(), "lesson-bullet-text"));
            row.setAlignment(Pos.CENTER_LEFT);
            lessons.getChildren().add(row);
        }

        int done = progress.completedLessons(id, level.lessons().size());
        String lessonText = done == 0
                ? level.lessons().size() + " lessons"
                : done + " of " + level.lessons().size() + " lessons done";
        HBox footer = new HBox(
                Components.label(lessonText, "muted", "small"),
                Components.hSpacer(),
                Components.label(level.quiz().size() + "-question quiz", "muted", "small"));

        Button open;
        if (!unlocked) {
            open = Components.button("Pass " + id.previous().displayName() + " to unlock", "btn-primary", () -> { });
            open.setDisable(true);
        } else if (passed) {
            open = Components.button("Review level", "btn-secondary", () -> onOpenLevel.accept(level));
        } else {
            open = Components.button(started ? "Continue level" : "Start level", "btn-primary",
                    () -> onOpenLevel.accept(level));
        }
        open.setMaxWidth(Double.MAX_VALUE);

        HBox badgeRow = new HBox(Components.levelBadge(id));
        VBox card = Components.card(14,
                header,
                badgeRow,
                Components.label(level.title(), "h2"),
                Components.label(level.description(), "muted", "small"),
                lessons,
                Components.vSpacer(),
                Components.divider(),
                footer,
                open);
        card.getStyleClass().addAll("level-card", level.styleClass());
        if (!unlocked) {
            card.getStyleClass().add("locked");
        }
        card.setMinHeight(400);
        return card;
    }
}
