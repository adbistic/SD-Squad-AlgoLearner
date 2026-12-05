package com.algolearn.ui;

import com.algolearn.model.Level;
import com.algolearn.model.Question;
import com.algolearn.quiz.Quiz;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * The milestone quiz: one question at a time, with instant feedback after
 * "Check answer". Keys A–D (or 1–4) pick an option and Enter continues.
 */
public final class QuizView extends BorderPane {

    private final Quiz quiz;
    private final Consumer<Quiz> onFinished;

    private final Label scoreBadge = Components.badge("", "primary");
    private final Label counter = Components.label("", "small", "strong");
    private final Label percentLabel = Components.label("", "small", "muted");
    private final HBox segments = new HBox(6);
    private final Label prompt = Components.label("", "h2");
    private final VBox optionsBox = new VBox(12);
    private final VBox feedbackHolder = new VBox();
    private final Button actionButton = Components.button("Check answer", "btn-primary", this::onAction);

    private final List<HBox> options = new ArrayList<>();
    private int selected = -1;

    public QuizView(Level level, Consumer<Quiz> onFinished, Runnable onQuit) {
        this.quiz = new Quiz(level.quiz());
        this.onFinished = onFinished;

        Button quit = Components.button("Quit quiz", "btn-secondary", Icons.cross(), () -> {
            if (quiz.answeredCount() == 0 || Components.confirm(this, "Quit the quiz?",
                    "Your answers so far will not be saved.", "Quit")) {
                onQuit.run();
            }
        });
        quit.getStyleClass().add("btn-small");
        setTop(Components.topBar(quit,
                level.id().displayName() + " · Milestone quiz",
                "Pass with " + Quiz.PASS_PERCENT + "% or more",
                scoreBadge));

        HBox counterRow = new HBox(counter, Components.hSpacer(), percentLabel);
        HBox actions = new HBox(Components.label("Tip: press A–D to choose and Enter to continue", "hint"),
                Components.hSpacer(), actionButton);
        actions.setAlignment(Pos.CENTER_LEFT);

        VBox card = Components.card(18, prompt, optionsBox, feedbackHolder, actions);
        card.setStyle("-fx-padding: 28;");

        VBox column = new VBox(18, counterRow, segments, card);
        column.setMaxWidth(760);
        setCenter(Components.page(column));

        // Listen to the whole window while this screen is showing, so the keys work wherever the focus is.
        javafx.event.EventHandler<KeyEvent> keys = this::onKey;
        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (oldScene != null) {
                oldScene.removeEventFilter(KeyEvent.KEY_PRESSED, keys);
            }
            if (newScene != null) {
                newScene.addEventFilter(KeyEvent.KEY_PRESSED, keys);
            }
        });
        showCurrentQuestion();
    }

    private void showCurrentQuestion() {
        Question question = quiz.currentQuestion();
        int number = quiz.currentIndex() + 1;
        counter.setText("Question " + number + " of " + quiz.size());
        updateSegments();
        scoreBadge.setText("Score so far: " + quiz.score() + " / " + quiz.answeredCount());
        prompt.setText(question.prompt());

        selected = -1;
        options.clear();
        optionsBox.getChildren().clear();
        for (int i = 0; i < question.options().size(); i++) {
            HBox option = option(i, question.options().get(i));
            options.add(option);
            optionsBox.getChildren().add(option);
        }
        feedbackHolder.getChildren().clear();
        actionButton.setText("Check answer");
        actionButton.setDisable(true);
    }

    /**
     * One segment per question: green or red once answered, bordeaux for the
     * current question and grey for the ones still to come.
     */
    private void updateSegments() {
        int left = quiz.size() - quiz.answeredCount();
        percentLabel.setText(left == 0 ? "All answered" : left + (left == 1 ? " question left" : " questions left"));
        segments.getChildren().clear();
        for (int i = 0; i < quiz.size(); i++) {
            Region segment = new Region();
            segment.getStyleClass().add("quiz-seg");
            if (i < quiz.answeredCount()) {
                segment.getStyleClass().add(quiz.isCorrectAt(i) ? "right" : "wrong");
            } else if (i == quiz.currentIndex()) {
                segment.getStyleClass().add("current");
            }
            HBox.setHgrow(segment, Priority.ALWAYS);
            segment.setMaxWidth(Double.MAX_VALUE);
            segments.getChildren().add(segment);
        }
    }

    private HBox option(int index, String text) {
        Label letter = Components.label(Question.letter(index), "option-letter");
        Label label = Components.label(text, "option-text");
        HBox.setHgrow(label, Priority.ALWAYS);
        label.setMaxWidth(Double.MAX_VALUE);
        HBox option = new HBox(16, letter, label);
        option.setAlignment(Pos.CENTER_LEFT);
        option.getStyleClass().add("option");
        option.setOnMouseClicked(e -> select(index));
        return option;
    }

    private void select(int index) {
        if (quiz.isCurrentAnswered() || index < 0 || index >= options.size()) {
            return;
        }
        selected = index;
        for (int i = 0; i < options.size(); i++) {
            options.get(i).getStyleClass().remove("selected");
        }
        options.get(index).getStyleClass().add("selected");
        actionButton.setDisable(false);
    }

    private void onAction() {
        if (!quiz.isCurrentAnswered()) {
            if (selected >= 0) {
                checkAnswer();
            }
        } else if (quiz.next()) {
            showCurrentQuestion();
        } else {
            onFinished.accept(quiz);
        }
    }

    private void checkAnswer() {
        Question question = quiz.currentQuestion();
        boolean correct = quiz.answer(selected);

        options.forEach(option -> option.getStyleClass().addAll("locked"));
        options.get(selected).getStyleClass().remove("selected");
        markOption(question.correctIndex(), "correct", "✓ Correct answer", "text-correct");
        if (!correct) {
            markOption(selected, "wrong", "Your answer", "text-wrong");
        }

        Label icon = Components.label(correct ? "✓" : "!", "feedback-icon");
        Label verdict = Components.label(correct ? "Correct! " : "Not quite. ", "strong",
                correct ? "text-correct" : "text-wrong");
        verdict.setWrapText(false);
        Label explanation = Components.label(question.explanation(), "small");
        VBox text = new VBox(2, verdict, explanation);
        HBox.setHgrow(text, Priority.ALWAYS);
        HBox feedback = new HBox(14, icon, text);
        feedback.getStyleClass().addAll("feedback", correct ? "correct" : "wrong");
        feedbackHolder.getChildren().setAll(feedback);

        scoreBadge.setText("Score so far: " + quiz.score() + " / " + quiz.answeredCount());
        updateSegments();
        actionButton.setText(quiz.isLastQuestion() ? "See results ›" : "Next question ›");
        actionButton.setDisable(false);
    }

    private void markOption(int index, String style, String tag, String tagStyle) {
        HBox option = options.get(index);
        option.getStyleClass().add(style);
        option.getChildren().add(Components.label(tag, "option-tag", tagStyle));
    }

    private void onKey(KeyEvent event) {
        KeyCode code = event.getCode();
        int index = switch (code) {
            case A, DIGIT1, NUMPAD1 -> 0;
            case B, DIGIT2, NUMPAD2 -> 1;
            case C, DIGIT3, NUMPAD3 -> 2;
            case D, DIGIT4, NUMPAD4 -> 3;
            default -> -1;
        };
        if (index >= 0) {
            select(index);
            event.consume();
        } else if ((code == KeyCode.ENTER || code == KeyCode.SPACE) && !actionButton.isDisabled()) {
            onAction();
            event.consume();
        }
    }
}
