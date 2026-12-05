package com.algolearn.visualizer;

import com.algolearn.ui.Components;
import com.algolearn.ui.Icons;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.util.Duration;

import java.util.function.IntConsumer;

/**
 * Play / Pause / Step controls and the speed buttons shared by both visualizers.
 * It only counts steps; the visualizer decides what each step looks like.
 */
final class Playback {

    private final Timeline timeline = new Timeline();
    private final Button playButton = Components.button("Play", "btn-primary", Icons.play(), this::togglePlay);
    private final HBox speed = new HBox(2);
    private final IntConsumer onShowStep;

    private int stepCount;
    private int current;

    /**
     * @param onShowStep called with the step index every time the visible step changes
     */
    Playback(IntConsumer onShowStep) {
        this.onShowStep = onShowStep;
        timeline.getKeyFrames().add(new KeyFrame(Duration.millis(600), e -> advance()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        playButton.setMinWidth(116);

        // Speed: 0.5x, 1x, 2x or 4x faster.
        ToggleGroup group = new ToggleGroup();
        for (double rate : new double[] {0.5, 1, 2, 4}) {
            ToggleButton option = new ToggleButton((rate == 0.5 ? "0.5" : Integer.toString((int) rate)) + "×");
            option.getStyleClass().setAll("speed-option");
            option.setToggleGroup(group);
            option.setOnAction(e -> {
                timeline.setRate(rate);
                group.selectToggle(option); // clicking the selected one keeps it selected
            });
            if (rate == 1) {
                option.setSelected(true);
            }
            speed.getChildren().add(option);
        }
        speed.getStyleClass().add("speed-group");
        speed.setAlignment(Pos.CENTER);
    }

    /** Starts over with a new animation of {@code count} steps. */
    void load(int count) {
        pause();
        stepCount = count;
        current = 0;
        onShowStep.accept(current);
    }

    int current() {
        return current;
    }

    void stop() {
        pause();
    }

    /** The row of buttons: Play/Pause, Step, the extra buttons, then the speed buttons. */
    HBox controls(Node... extra) {
        Button step = Components.button("Step ›", "btn-secondary", () -> {
            pause();
            advance();
        });
        HBox row = new HBox(12, playButton, step);
        row.getChildren().addAll(extra);
        row.getChildren().addAll(Components.hSpacer(), Components.label("Speed", "muted", "small"), speed);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private void togglePlay() {
        if (timeline.getStatus() == Timeline.Status.RUNNING) {
            pause();
        } else {
            if (current >= stepCount - 1) {
                current = 0; // replay from the start
                onShowStep.accept(current);
            }
            timeline.play();
            playButton.setText("Pause");
            playButton.setGraphic(Icons.pause());
        }
    }

    private void pause() {
        timeline.pause();
        playButton.setText("Play");
        playButton.setGraphic(Icons.play());
    }

    private void advance() {
        if (current < stepCount - 1) {
            current++;
            onShowStep.accept(current);
        }
        if (current >= stepCount - 1) {
            pause();
        }
    }
}
