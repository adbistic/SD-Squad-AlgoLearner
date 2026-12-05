package com.algolearn.visualizer;

import com.algolearn.model.Visualization;
import com.algolearn.ui.Components;
import com.algolearn.ui.Icons;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.text.TextFlow;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Animates a sorting algorithm as a bar chart: each bar is one number,
 * taller bars are bigger numbers. Yellow bars are being compared, bordeaux
 * bars are moving and green bars are already in their final place.
 */
public final class SortVisualizerView extends BorderPane {

    private static final int BAR_COUNT = 14;

    private static final Color COMPARING = VisualizerColors.COMPARING;
    private static final Color MOVING = VisualizerColors.MOVING;
    private static final Color SORTED = VisualizerColors.SORTED;
    private static final Color PIVOT = VisualizerColors.PIVOT;

    private final Canvas canvas = new Canvas();
    private final Text verb = new Text();
    private final Text caption = new Text();
    private final Label stepBadge = Components.badge("", "neutral");
    private final Playback playback = new Playback(this::showStep);
    private final ComboBox<Visualization> picker = new ComboBox<>();
    private final Random random = new Random();

    private final Runnable onBack;
    private final HBox captionRow = new HBox(16);
    private Visualization type;
    private int[] values;
    private List<SortTracer.Step> steps;

    public SortVisualizerView(Visualization type, Runnable onBack) {
        this.type = type;
        this.onBack = onBack;

        // The canvas fills the card and redraws when the window is resized.
        Pane canvasHolder = new Pane(canvas);
        canvas.widthProperty().bind(canvasHolder.widthProperty());
        canvas.heightProperty().bind(canvasHolder.heightProperty());
        canvas.widthProperty().addListener(o -> draw());
        canvas.heightProperty().addListener(o -> draw());
        VBox.setVgrow(canvasHolder, Priority.ALWAYS);
        canvasHolder.setMinHeight(260);

        verb.getStyleClass().add("caption-verb");
        caption.getStyleClass().add("caption-text");
        TextFlow captionFlow = new TextFlow(verb, caption);
        HBox.setHgrow(captionFlow, Priority.ALWAYS);
        captionRow.getChildren().add(captionFlow);
        captionRow.setAlignment(Pos.CENTER_LEFT);

        VBox chartCard = Components.card(18, canvasHolder, Components.divider(), captionRow);
        VBox.setVgrow(chartCard, Priority.ALWAYS);

        picker.getItems().setAll(Arrays.stream(Visualization.values()).filter(Visualization::isSort).toList());
        picker.setValue(type);
        picker.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(Visualization v) {
                return v == null ? "" : v.displayName();
            }

            @Override
            public Visualization fromString(String s) {
                return null;
            }
        });
        picker.valueProperty().addListener((obs, oldType, newType) -> {
            this.type = newType;
            showAlgorithmName();
            steps = SortTracer.trace(newType, values);
            playback.load(steps.size());
        });

        VBox controlsCard = Components.card(0, playback.controls(
                Components.button("New random array", "btn-secondary", Icons.restart(), this::newArray),
                picker));
        controlsCard.setStyle("-fx-padding: 16 24 16 24;");

        VBox content = new VBox(18, chartCard, controlsCard);
        content.setPadding(new javafx.geometry.Insets(24, 40, 28, 40));
        setCenter(content);

        // Stop the animation when the student leaves this screen.
        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null) {
                playback.stop();
            }
        });
        showAlgorithmName();
        newArray();
    }

    /** Puts the current algorithm's name in the top bar and its colours in the legend. */
    private void showAlgorithmName() {
        setTop(Components.topBar(Components.backButton("‹ Back to lesson", onBack),
                type.displayName() + " · Visualizer", "Watch the algorithm step by step", stepBadge));
        if (captionRow.getChildren().size() > 1) {
            captionRow.getChildren().remove(1);
        }
        captionRow.getChildren().add(legend());
    }

    private HBox legend() {
        HBox legend = new HBox(16, legendItem("Comparing", COMPARING), legendItem("Moving", MOVING),
                legendItem("Sorted", SORTED));
        if (type == Visualization.QUICK_SORT) {
            legend.getChildren().add(1, legendItem("Pivot", PIVOT));
        }
        legend.setAlignment(Pos.CENTER_RIGHT);
        return legend;
    }

    private static HBox legendItem(String name, Color color) {
        Region swatch = new Region();
        swatch.getStyleClass().add("legend-swatch");
        swatch.setStyle("-fx-background-color: " + toWeb(color) + ";");
        HBox item = new HBox(6, swatch, Components.label(name, "muted", "small"));
        item.setAlignment(Pos.CENTER_LEFT);
        return item;
    }

    private void newArray() {
        values = new int[BAR_COUNT];
        for (int i = 0; i < values.length; i++) {
            values[i] = 10 + random.nextInt(90);
        }
        steps = SortTracer.trace(type, values);
        playback.load(steps.size());
    }

    private void showStep(int index) {
        SortTracer.Step step = steps.get(index);
        verb.setText(step.action().verb() + " ");
        caption.setText(step.description());
        stepBadge.setText("Step " + (index + 1) + " / " + steps.size());
        draw();
    }

    private void draw() {
        if (steps == null) {
            return;
        }
        SortTracer.Step step = steps.get(playback.current());
        VisualizerColors colours = VisualizerColors.matching(canvas);
        int[] bars = step.values();
        double width = canvas.getWidth();
        double height = canvas.getHeight();
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, width, height);
        if (width <= 0 || height <= 0) {
            return;
        }

        double gap = 14;
        double barWidth = (width - gap * (bars.length - 1)) / bars.length;
        double top = 26;
        double maxValue = Arrays.stream(bars).max().orElse(1);
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.BOTTOM);
        g.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        for (int i = 0; i < bars.length; i++) {
            double barHeight = Math.max(8, (height - top) * bars[i] / maxValue);
            double x = i * (barWidth + gap);
            double y = height - barHeight;
            g.setFill(colourOf(step, i, colours));
            g.fillRoundRect(x, y, barWidth, barHeight + 6, 8, 8); // +6 hides the bottom corners
            g.setFill(colours.valueText());
            g.fillText(Integer.toString(bars[i]), x + barWidth / 2, y - 6);
        }
    }

    private Color colourOf(SortTracer.Step step, int i, VisualizerColors colours) {
        boolean highlighted = i == step.first() || i == step.second();
        if (highlighted) {
            return switch (step.action()) {
                case COMPARE -> type == Visualization.QUICK_SORT && i == step.second() ? PIVOT : COMPARING;
                case PIVOT -> PIVOT;
                case SWAP, MOVE -> MOVING;
                default -> colours.bar();
            };
        }
        return step.sorted()[i] ? SORTED : colours.bar();
    }

    private static String toWeb(Color c) {
        return String.format("#%02X%02X%02X",
                Math.round(c.getRed() * 255), Math.round(c.getGreen() * 255), Math.round(c.getBlue() * 255));
    }
}
