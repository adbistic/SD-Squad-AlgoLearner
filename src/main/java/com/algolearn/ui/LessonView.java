package com.algolearn.ui;

import com.algolearn.model.Lesson;
import com.algolearn.model.Level;
import javafx.animation.PauseTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * One lesson: the explanation and steps on the left, the Java code and the
 * complexity on the right, and lesson navigation at the bottom.
 */
public final class LessonView extends BorderPane {

    /** What the lesson screen can ask the app to do. */
    public interface Actions {
        void backToLevel();

        void previousLesson();

        void nextLesson();

        void startQuiz();

        void watchItRun();
    }

    public LessonView(Level level, int index, Actions actions) {
        Lesson lesson = level.lessons().get(index);
        int total = level.lessons().size();

        setTop(Components.topBar(
                Components.backButton("‹ Lessons", actions::backToLevel),
                level.fullName(),
                "Lesson " + (index + 1) + " of " + total,
                Components.avatar()));

        HBox titleRow = new HBox(14, Components.label(lesson.title(), "h1"), Components.levelBadge(level.id()));
        titleRow.setAlignment(Pos.CENTER_LEFT);

        VBox left = new VBox(16, titleRow, Components.label(lesson.summary(), "muted"), explanationCard(lesson));
        if (lesson.hasVisualization()) {
            left.getChildren().add(banner(lesson, actions));
        }
        left.getChildren().add(notesCard(lesson));
        HBox.setHgrow(left, Priority.ALWAYS);

        VBox right = new VBox(16, codeCard(lesson), complexityCard(lesson));
        right.setPrefWidth(500);
        right.setMinWidth(440);
        right.setPadding(new javafx.geometry.Insets(4, 0, 0, 0));

        HBox columns = new HBox(24, left, right);
        setCenter(Components.page(columns));
        setBottom(footer(index, total, actions));
    }

    private VBox explanationCard(Lesson lesson) {
        VBox card = Components.card(14);
        for (String paragraph : lesson.explanation().split("\n\n")) {
            card.getChildren().add(Components.label(paragraph.strip(), "body"));
        }

        card.getChildren().add(Components.label("How it works", "h3"));
        VBox steps = new VBox(10);
        for (int i = 0; i < lesson.steps().size(); i++) {
            Label number = Components.label(Integer.toString(i + 1), "step-num");
            Label text = Components.label(lesson.steps().get(i), "body");
            HBox.setHgrow(text, Priority.ALWAYS);
            HBox step = new HBox(12, number, text);
            step.setAlignment(Pos.TOP_LEFT);
            steps.getChildren().add(step);
        }
        card.getChildren().add(steps);
        return card;
    }

    /** Examples, "good to know" notes and the real-life example. */
    private VBox notesCard(Lesson lesson) {
        VBox card = Components.card(12, Components.label("Good to know", "h3"));
        for (Lesson.Note note : lesson.notes()) {
            card.getChildren().add(note(note.label(), note.text(), false));
        }
        if (!lesson.realLife().isBlank()) {
            card.getChildren().add(note("Real-life example", lesson.realLife(), true));
        }
        return card;
    }

    private static VBox note(String label, String text, boolean realLife) {
        VBox box = new VBox(4, Components.label(label, "note-label"), Components.label(text, "body"));
        box.getStyleClass().add("note");
        if (realLife) {
            box.getStyleClass().add("note-real-life");
        }
        return box;
    }

    /** The Java code, with a button that copies it so students can try it in their own editor. */
    private static VBox codeCard(Lesson lesson) {
        Button copy = Components.button("Copy", "btn-secondary", () -> { });
        copy.getStyleClass().add("btn-small");
        copy.setOnAction(e -> {
            ClipboardContent content = new ClipboardContent();
            content.putString(lesson.javaCode());
            Clipboard.getSystemClipboard().setContent(content);
            copy.setText("Copied ✓");
            PauseTransition reset = new PauseTransition(Duration.seconds(1.5));
            reset.setOnFinished(done -> copy.setText("Copy"));
            reset.play();
        });
        HBox header = new HBox(Components.label("In Java", "h3"), Components.hSpacer(), copy);
        header.setAlignment(Pos.CENTER_LEFT);
        return Components.card(12, header, Components.codeBlock(lesson.javaCode()));
    }

    private static HBox banner(Lesson lesson, Actions actions) {
        String what = lesson.visualization().isGraph()
                ? "Watch the algorithm explore a network, step by step."
                : "Watch " + lesson.title().toLowerCase() + " sort random bars, step by step.";
        VBox text = new VBox(2, Components.label("See it in action", "h3"), Components.label(what, "banner-text"));
        HBox.setHgrow(text, Priority.ALWAYS);
        Button watch = Components.button("Watch it run", "btn-primary", Icons.play(), actions::watchItRun);
        HBox banner = new HBox(18, text, watch);
        banner.setAlignment(Pos.CENTER_LEFT);
        banner.getStyleClass().add("banner");
        return banner;
    }

    private static VBox complexityCard(Lesson lesson) {
        HBox tiles = new HBox(12,
                tile("Time", lesson.timeComplexity()),
                tile("Space", lesson.spaceComplexity()));
        return Components.card(12, Components.label("Complexity", "h3"), tiles);
    }

    private static VBox tile(String name, String value) {
        Label valueLabel = Components.label(value, "cx-value");
        if (value.length() > 12) {
            valueLabel.getStyleClass().add("long");
        }
        VBox tile = new VBox(2, Components.label(name, "muted", "small"), valueLabel);
        tile.getStyleClass().add("cx-tile");
        HBox.setHgrow(tile, Priority.ALWAYS);
        tile.setMaxWidth(Double.MAX_VALUE);
        return tile;
    }

    private static HBox footer(int index, int total, Actions actions) {
        Button previous = index == 0
                ? Components.button("‹ All lessons", "btn-secondary", actions::backToLevel)
                : Components.button("‹ Previous lesson", "btn-secondary", actions::previousLesson);
        Button next = index == total - 1
                ? Components.button("Start quiz ›", "btn-primary", actions::startQuiz)
                : Components.button("Next lesson ›", "btn-primary", actions::nextLesson);

        HBox dots = new HBox(8);
        dots.setAlignment(Pos.CENTER);
        for (int i = 0; i < total; i++) {
            Region dot = new Region();
            dot.getStyleClass().add("dot");
            if (i == index) {
                dot.getStyleClass().add("on");
            }
            dots.getChildren().add(dot);
        }

        HBox left = new HBox(previous);
        HBox right = new HBox(next);
        right.setAlignment(Pos.CENTER_RIGHT);
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox.setHgrow(right, Priority.ALWAYS);
        left.setPrefWidth(0);
        right.setPrefWidth(0);

        HBox footer = new HBox(left, dots, right);
        footer.setAlignment(Pos.CENTER);
        footer.getStyleClass().add("footer-bar");
        return footer;
    }
}
