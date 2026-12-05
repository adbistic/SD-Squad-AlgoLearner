package com.algolearn.ui;

import com.algolearn.model.Lesson;
import com.algolearn.model.Level;
import com.algolearn.model.Question;
import com.algolearn.quiz.Quiz;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;

import java.util.stream.Collectors;

/**
 * Shown after a quiz: the score, whether the level was passed, what unlocked,
 * and every answer with the correct one for the mistakes.
 */
public final class ResultView extends BorderPane {

    /** What the results screen can ask the app to do. */
    public interface Actions {
        void retake();

        void backToLessons();

        void continueToNextLevel();

        void home();
    }

    /**
     * @param nextLevel the level that unlocks after this one, or null for the last level
     */
    public ResultView(Level level, Level nextLevel, Quiz quiz, Actions actions) {
        boolean passed = quiz.passed();

        setTop(Components.topBar(
                Components.backButton("‹ Home", actions::home),
                level.id().displayName() + " · Quiz results",
                level.title(),
                Components.avatar()));

        VBox summary = summaryCard(level, nextLevel, quiz, passed, actions);
        HBox.setHgrow(summary, Priority.ALWAYS);
        VBox answers = answersCard(quiz);

        HBox columns = new HBox(24, summary, answers);
        columns.setAlignment(Pos.TOP_LEFT);
        columns.setFillHeight(false);
        setCenter(Components.page(columns));
    }

    private VBox summaryCard(Level level, Level nextLevel, Quiz quiz, boolean passed, Actions actions) {
        Node score = scoreRing(quiz, passed);

        String levelName = level.id().displayName();
        Label status = passed ? Components.badge("✓ Passed", "success") : Components.badge("✕ Not passed", "wrong");
        String heading = !passed ? "Not quite there yet" : quiz.score() == quiz.size() ? "Perfect score!" : "Great job!";
        String detail = passed
                ? "You passed the " + levelName + " milestone quiz. You needed " + Quiz.PASS_PERCENT + "% to pass."
                : "You need " + Quiz.PASS_PERCENT + "% to pass the " + levelName + " milestone quiz. "
                        + "Review the lessons and try again.";
        VBox verdict = new VBox(8, new HBox(status), Components.label(heading, "h1"),
                Components.label(detail, "muted"));
        HBox.setHgrow(verdict, Priority.ALWAYS);

        HBox top = new HBox(24, score, verdict);
        top.setAlignment(Pos.CENTER_LEFT);

        HBox buttons = new HBox(12);
        buttons.setAlignment(Pos.CENTER_LEFT);
        if (passed) {
            buttons.getChildren().addAll(
                    Components.button("Retake quiz", "btn-secondary", Icons.restart(), actions::retake),
                    Components.button("Back to lessons", "btn-secondary", actions::backToLessons),
                    Components.hSpacer());
            Button next = nextLevel != null
                    ? Components.button("Continue to " + nextLevel.id().displayName() + " ›", "btn-primary",
                            actions::continueToNextLevel)
                    : Components.button("Back to Home ›", "btn-primary", actions::home);
            buttons.getChildren().add(next);
        } else {
            buttons.getChildren().addAll(
                    Components.button("Retake quiz", "btn-primary", Icons.restart(), actions::retake),
                    Components.button("Back to lessons", "btn-secondary", actions::backToLessons));
        }

        return Components.card(22, top, unlockBox(nextLevel, passed), buttons);
    }

    /** The score in the middle of a ring that fills up to the percentage. */
    private static Node scoreRing(Quiz quiz, boolean passed) {
        double radius = 66;
        Arc track = new Arc(0, 0, radius, radius, 90, -360);
        track.setType(ArcType.OPEN);
        track.getStyleClass().add("ring-track");
        Arc fill = new Arc(0, 0, radius, radius, 90, -360 * quiz.percent() / 100.0);
        fill.setType(ArcType.OPEN);
        fill.getStyleClass().addAll("ring-fill", passed ? "correct" : "wrong");

        Label percent = Components.label(quiz.percent() + "%", "ring-score", passed ? "text-correct" : "text-wrong");
        Label correct = Components.label(quiz.score() + " of " + quiz.size() + " correct", "muted", "small");
        VBox text = new VBox(0, percent, correct);
        text.setAlignment(Pos.CENTER);

        // The track sits under the fill; both are centred, and the label stays in the middle.
        StackPane ring = new StackPane(new Group(track, fill), text);
        ring.setMinSize(160, 160);
        ring.setMaxSize(160, 160);
        StackPane.setAlignment(text, Pos.CENTER);
        return ring;
    }

    private static Node unlockBox(Level nextLevel, boolean passed) {
        HBox box = new HBox(14);
        box.setAlignment(Pos.CENTER_LEFT);
        box.getStyleClass().add("unlock-box");
        if (passed && nextLevel != null) {
            String lessons = nextLevel.lessons().stream().map(Lesson::title).collect(Collectors.joining(" · "));
            box.getStyleClass().add(nextLevel.styleClass());
            box.getChildren().addAll(Components.numberTile(nextLevel.id(), 38),
                    new VBox(2, Components.label(nextLevel.id().displayName() + " level unlocked", "strong"),
                            Components.label(lessons, "muted", "small")));
        } else if (passed) {
            box.getStyleClass().add("level-easy");
            Label trophy = Components.label("★", "num-tile", "tone-level-easy");
            trophy.setMinSize(38, 38);
            box.getChildren().addAll(trophy,
                    new VBox(2, Components.label("All levels completed", "strong"),
                            Components.label("You finished every lesson and milestone quiz in AlgoLearn.",
                                    "muted", "small")));
        } else {
            box.getStyleClass().add("retry");
            box.getChildren().add(new VBox(2, Components.label("Your best score is saved", "strong"),
                    Components.label("Read the lessons for the questions you missed, then retake the quiz.",
                            "muted", "small")));
        }
        return box;
    }

    private static VBox answersCard(Quiz quiz) {
        VBox list = new VBox();
        for (int i = 0; i < quiz.size(); i++) {
            list.getChildren().add(answerRow(quiz, i));
        }
        VBox card = Components.card(6, Components.label("Your answers", "h3"), list);
        card.setPrefWidth(430);
        card.setMinWidth(380);
        return card;
    }

    private static HBox answerRow(Quiz quiz, int index) {
        Question question = quiz.questions().get(index);
        boolean correct = quiz.isCorrectAt(index);

        Label icon = new Label();
        icon.getStyleClass().addAll("answer-icon", correct ? "correct" : "wrong");
        icon.setGraphic(correct ? Icons.check() : Icons.cross());
        icon.getGraphic().setScaleX(0.7);
        icon.getGraphic().setScaleY(0.7);

        VBox text = new VBox(4, Components.label("Q" + (index + 1) + " · " + question.topic()));
        if (!correct) {
            int chosen = quiz.answerAt(index);
            String yours = chosen >= 0 ? question.options().get(chosen) : "(no answer)";
            text.getChildren().addAll(
                    Components.label("Your answer: " + yours, "small", "text-wrong"),
                    Components.label("Correct: " + question.correctAnswer(), "small", "text-correct"));
        }
        HBox.setHgrow(text, Priority.ALWAYS);

        HBox row = new HBox(14, icon, text);
        row.setAlignment(correct ? Pos.CENTER_LEFT : Pos.TOP_LEFT);
        row.getStyleClass().add("answer-row");
        return row;
    }
}
