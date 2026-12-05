package com.algolearn.ui;

import com.algolearn.model.Lesson;
import com.algolearn.model.Level;
import com.algolearn.model.LevelId;
import com.algolearn.progress.ProgressManager;
import com.algolearn.quiz.Quiz;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.function.IntConsumer;

/**
 * Overview of one level: its three lessons with their status, and the milestone quiz card.
 */
public final class LevelView extends BorderPane {

    public LevelView(Level level, ProgressManager progress,
                     Runnable onHome, IntConsumer onOpenLesson, Runnable onStartQuiz) {
        LevelId id = level.id();

        setTop(Components.topBar(
                Components.backButton("‹ Home", onHome),
                level.fullName(),
                "Level " + id.number() + " of " + LevelId.values().length,
                Components.avatar()));

        VBox heading = new VBox(10,
                new HBox(Components.levelBadge(id)),
                Components.label(level.title(), "h1"),
                Components.label(level.description(), "muted"));

        int firstUnfinished = -1;
        for (int i = 0; i < level.lessons().size(); i++) {
            if (!progress.isLessonCompleted(id, i)) {
                firstUnfinished = i;
                break;
            }
        }
        boolean anyFinished = progress.completedLessons(id, level.lessons().size()) > 0;

        VBox lessons = new VBox(14);
        for (int i = 0; i < level.lessons().size(); i++) {
            boolean done = progress.isLessonCompleted(id, i);
            lessons.getChildren().add(lessonRow(i, level.lessons().get(i), done,
                    i == firstUnfinished, anyFinished, onOpenLesson));
        }
        HBox.setHgrow(lessons, Priority.ALWAYS);

        VBox quizCard = quizCard(level, progress, onStartQuiz);
        HBox columns = new HBox(24, lessons, quizCard);
        columns.setAlignment(Pos.TOP_LEFT);

        setCenter(Components.page(new VBox(28, heading, columns)));
    }

    private HBox lessonRow(int index, Lesson lesson, boolean done, boolean current,
                           boolean anyFinished, IntConsumer onOpenLesson) {
        Label number = Components.label(done ? "" : Integer.toString(index + 1), "lesson-num");
        if (done) {
            number.getStyleClass().add("done");
            number.setGraphic(Icons.check());
        } else if (current && anyFinished) {
            number.getStyleClass().add("current");
        }

        HBox chips = new HBox(8, Components.chip("Time " + lesson.timeComplexity(), "neutral"));
        if (done) {
            chips.getChildren().add(Components.chip("Completed", "success"));
        } else if (lesson.hasVisualization()) {
            chips.getChildren().add(Components.chip("▶ Animated demo", "primary"));
        }
        VBox text = new VBox(5,
                Components.label(lesson.title(), "h3"),
                Components.label(lesson.summary(), "muted", "small"),
                chips);
        HBox.setHgrow(text, Priority.ALWAYS);

        Button open;
        if (done) {
            open = Components.button("Review", "btn-secondary", () -> onOpenLesson.accept(index));
        } else if (current) {
            open = Components.button(anyFinished ? "Continue" : "Start", "btn-primary",
                    () -> onOpenLesson.accept(index));
        } else {
            open = Components.button("Open", "btn-secondary", () -> onOpenLesson.accept(index));
        }

        HBox row = new HBox(18, number, text, open);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().addAll("card", "lesson-row");
        return row;
    }

    private VBox quizCard(Level level, ProgressManager progress, Runnable onStartQuiz) {
        LevelId id = level.id();
        int best = progress.bestScore(id);
        boolean passed = progress.isPassed(id);

        String goal = id.next() != null
                ? "to unlock the " + id.next().displayName() + " level."
                : "to finish the course.";
        Label bestLabel = Components.label(best < 0 ? "—" : best + "%", "strong");
        if (passed) {
            bestLabel.getStyleClass().add("text-correct");
        }

        VBox card = Components.card(14,
                new HBox(Components.badge("Milestone quiz", "primary")),
                Components.label("Test what you learned", "h2"),
                Components.label("Answer " + level.quiz().size() + " questions about this level. Score at least "
                        + Quiz.PASS_PERCENT + "% " + goal, "muted", "small"),
                new VBox(statRow("Questions", Components.label(Integer.toString(level.quiz().size()), "strong")),
                        statRow("Pass mark", Components.label(Quiz.PASS_PERCENT + "%", "strong")),
                        statRow("Best score", bestLabel)),
                fullWidth(Components.button(best < 0 ? "Start quiz" : "Retake quiz", "btn-primary", onStartQuiz)));
        card.getStyleClass().add("card-highlight");
        card.setPrefWidth(380);
        card.setMinWidth(340);
        return card;
    }

    private static HBox statRow(String name, Node value) {
        HBox row = new HBox(Components.label(name, "muted"), Components.hSpacer(), value);
        row.getStyleClass().add("stat-row");
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private static Button fullWidth(Button button) {
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }
}
