package com.algolearn.visualizer;

import com.algolearn.algorithms.hard.Graph;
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
import javafx.scene.layout.FlowPane;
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

import java.util.List;

/**
 * Animates BFS, DFS or Dijkstra on a small map of 7 places. Bordeaux is the
 * vertex being processed, yellow vertices are waiting, green ones are done.
 */
public final class GraphVisualizerView extends BorderPane {

    private static final double RADIUS = 24;

    private static final Color EDGE_ACTIVE = VisualizerColors.MOVING;
    private static final Color CURRENT = VisualizerColors.MOVING;
    private static final Color WAITING = VisualizerColors.COMPARING;
    private static final Color DONE = VisualizerColors.SORTED;
    private static final Color ON_COLOUR_TEXT = VisualizerColors.ON_COLOUR_TEXT;

    private final Graph graph = SampleGraph.create();
    private final Canvas canvas = new Canvas();
    private final Text caption = new Text();
    private final Label stepBadge = Components.badge("", "neutral");
    private final Label waitingTitle = Components.label("", "side-title");
    private final FlowPane waitingChips = new FlowPane(6, 6);
    private final FlowPane orderChips = new FlowPane(6, 6);
    private final VBox distancesBox = new VBox(4);
    private final VBox distancesSection = new VBox(8);
    private final Playback playback = new Playback(this::showStep);
    private final ComboBox<GraphTracer.Mode> picker = new ComboBox<>();
    private final Runnable onBack;

    private GraphTracer.Mode mode;
    private List<GraphTracer.Step> steps;

    public GraphVisualizerView(Visualization type, Runnable onBack) {
        this.onBack = onBack;
        this.mode = type == Visualization.DIJKSTRA ? GraphTracer.Mode.DIJKSTRA : GraphTracer.Mode.BFS;

        Pane canvasHolder = new Pane(canvas);
        canvas.widthProperty().bind(canvasHolder.widthProperty());
        canvas.heightProperty().bind(canvasHolder.heightProperty());
        canvas.widthProperty().addListener(o -> draw());
        canvas.heightProperty().addListener(o -> draw());
        VBox.setVgrow(canvasHolder, Priority.ALWAYS);
        canvasHolder.setMinHeight(280);

        caption.getStyleClass().add("caption-text");
        HBox captionRow = new HBox(16, new TextFlow(caption), Components.hSpacer(), legend());
        captionRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(captionRow.getChildren().get(0), Priority.ALWAYS);

        VBox graphCard = Components.card(18, canvasHolder, Components.divider(), captionRow);
        HBox.setHgrow(graphCard, Priority.ALWAYS);

        distancesSection.getChildren().addAll(Components.label("DISTANCE FROM A", "side-title"), distancesBox);
        VBox side = Components.card(10,
                waitingTitle, waitingChips, Components.divider(),
                Components.label("VISIT ORDER", "side-title"), orderChips,
                distancesSection);
        side.setPrefWidth(260);
        side.setMinWidth(240);

        HBox top = new HBox(18, graphCard, side);
        VBox.setVgrow(top, Priority.ALWAYS);

        picker.getItems().setAll(GraphTracer.Mode.values());
        picker.setValue(mode);
        picker.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(GraphTracer.Mode m) {
                return m == null ? "" : m.displayName();
            }

            @Override
            public GraphTracer.Mode fromString(String s) {
                return null;
            }
        });
        picker.valueProperty().addListener((obs, oldMode, newMode) -> {
            mode = newMode;
            restart();
        });

        VBox controlsCard = Components.card(0, playback.controls(
                Components.button("Restart", "btn-secondary", Icons.restart(), this::restart),
                picker));
        controlsCard.setStyle("-fx-padding: 16 24 16 24;");

        VBox content = new VBox(18, top, controlsCard);
        content.setPadding(new javafx.geometry.Insets(24, 40, 28, 40));
        setCenter(content);

        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null) {
                playback.stop();
            }
        });
        restart();
    }

    private void restart() {
        setTop(Components.topBar(Components.backButton("‹ Back to lesson", onBack),
                (mode == GraphTracer.Mode.DIJKSTRA ? "Dijkstra" : "BFS & DFS") + " · Visualizer",
                mode.displayName() + ", starting from A", stepBadge));
        waitingTitle.setText(mode.containerName().toUpperCase());
        distancesSection.setVisible(mode == GraphTracer.Mode.DIJKSTRA);
        distancesSection.setManaged(mode == GraphTracer.Mode.DIJKSTRA);
        steps = GraphTracer.trace(mode, graph, 0);
        playback.load(steps.size());
    }

    private static HBox legend() {
        HBox legend = new HBox(16, legendItem("Current", CURRENT), legendItem("Waiting", WAITING),
                legendItem("Done", DONE));
        legend.setAlignment(Pos.CENTER_RIGHT);
        legend.setMinWidth(Region.USE_PREF_SIZE);
        return legend;
    }

    private static HBox legendItem(String name, Color color) {
        Region swatch = new Region();
        swatch.getStyleClass().add("legend-swatch");
        swatch.setStyle(String.format("-fx-background-color: #%02X%02X%02X; -fx-background-radius: 999;",
                Math.round(color.getRed() * 255), Math.round(color.getGreen() * 255), Math.round(color.getBlue() * 255)));
        HBox item = new HBox(6, swatch, Components.label(name, "muted", "small"));
        item.setAlignment(Pos.CENTER_LEFT);
        return item;
    }

    private void showStep(int index) {
        GraphTracer.Step step = steps.get(index);
        caption.setText(step.description());
        stepBadge.setText("Step " + (index + 1) + " / " + steps.size());

        waitingChips.getChildren().clear();
        for (int vertex : step.waiting()) {
            waitingChips.getChildren().add(chip(GraphTracer.name(vertex), "frontier"));
        }
        if (step.waiting().isEmpty()) {
            waitingChips.getChildren().add(Components.label("empty", "muted", "small"));
        }
        orderChips.getChildren().clear();
        for (int vertex : step.order()) {
            orderChips.getChildren().add(chip(GraphTracer.name(vertex), "visited"));
        }
        if (step.order().isEmpty()) {
            orderChips.getChildren().add(Components.label("nothing yet", "muted", "small"));
        }

        distancesBox.getChildren().clear();
        if (step.distances() != null) {
            for (int v = 0; v < graph.size(); v++) {
                int d = step.distances()[v];
                Label value = Components.label(d == Integer.MAX_VALUE ? "∞" : Integer.toString(d), "strong");
                if (step.done()[v]) {
                    value.getStyleClass().add("text-correct");
                }
                HBox row = new HBox(Components.label(GraphTracer.name(v), "muted"), Components.hSpacer(), value);
                distancesBox.getChildren().add(row);
            }
        }
        draw();
    }

    private static Label chip(String text, String style) {
        Label chip = Components.label(text, "vertex-chip", style);
        chip.setWrapText(false);
        return chip;
    }

    private void draw() {
        if (steps == null) {
            return;
        }
        GraphTracer.Step step = steps.get(playback.current());
        VisualizerColors colours = VisualizerColors.matching(canvas);
        double width = canvas.getWidth();
        double height = canvas.getHeight();
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, width, height);
        if (width <= 0 || height <= 0) {
            return;
        }
        boolean showWeights = mode == GraphTracer.Mode.DIJKSTRA;

        // Roads first, so the circles are drawn on top of them.
        for (int[] road : SampleGraph.ROADS) {
            boolean active = (road[0] == step.edgeFrom() && road[1] == step.edgeTo())
                    || (road[1] == step.edgeFrom() && road[0] == step.edgeTo());
            double x1 = x(road[0], width);
            double y1 = y(road[0], height);
            double x2 = x(road[1], width);
            double y2 = y(road[1], height);
            g.setStroke(active ? EDGE_ACTIVE : colours.edge());
            g.setLineWidth(active ? 5 : 3);
            g.strokeLine(x1, y1, x2, y2);
            if (showWeights) {
                double mx = (x1 + x2) / 2;
                double my = (y1 + y2) / 2;
                g.setFill(colours.labelBackground());
                g.fillRoundRect(mx - 14, my - 11, 28, 22, 10, 10);
                g.setFill(active ? EDGE_ACTIVE : colours.muted());
                g.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
                g.setTextAlign(TextAlignment.CENTER);
                g.setTextBaseline(VPos.CENTER);
                g.fillText(Integer.toString(road[2]), mx, my);
            }
        }

        for (int v = 0; v < graph.size(); v++) {
            double cx = x(v, width);
            double cy = y(v, height);
            Color fill;
            if (v == step.current()) {
                fill = CURRENT;
            } else if (step.done()[v]) {
                fill = DONE;
            } else if (step.waiting().contains(v)) {
                fill = WAITING;
            } else {
                fill = colours.vertex();
            }
            if (v == step.current()) {
                g.setFill(CURRENT.deriveColor(0, 1, 1, 0.25));
                g.fillOval(cx - RADIUS - 8, cy - RADIUS - 8, (RADIUS + 8) * 2, (RADIUS + 8) * 2);
            }
            g.setFill(fill);
            g.fillOval(cx - RADIUS, cy - RADIUS, RADIUS * 2, RADIUS * 2);
            if (fill == colours.vertex()) {
                g.setStroke(colours.vertexBorder());
                g.setLineWidth(2);
                g.strokeOval(cx - RADIUS, cy - RADIUS, RADIUS * 2, RADIUS * 2);
            }
            g.setFill(fill == colours.vertex() ? colours.vertexText() : fill == CURRENT ? Color.WHITE : ON_COLOUR_TEXT);
            g.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
            g.setTextAlign(TextAlignment.CENTER);
            g.setTextBaseline(VPos.CENTER);
            g.fillText(GraphTracer.name(v), cx, cy);

            if (showWeights && step.distances() != null) {
                int d = step.distances()[v];
                g.setFill(step.done()[v] ? DONE : colours.muted());
                g.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
                double labelY = SampleGraph.POSITIONS[v][1] > 0.5 ? cy + RADIUS + 14 : cy - RADIUS - 14;
                g.fillText(d == Integer.MAX_VALUE ? "∞" : "d = " + d, cx, labelY);
            }
        }
    }

    private static double x(int vertex, double width) {
        double margin = RADIUS + 16;
        return margin + SampleGraph.POSITIONS[vertex][0] * (width - 2 * margin);
    }

    private static double y(int vertex, double height) {
        double margin = RADIUS + 26;
        return margin + SampleGraph.POSITIONS[vertex][1] * (height - 2 * margin);
    }
}
