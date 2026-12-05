package com.algolearn.visualizer;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;

/**
 * The colours the visualizers draw with. The canvas can't be styled with CSS,
 * so the visualizer looks at the background of the card it sits on and picks
 * the matching palette: light colours on a light page, dark ones on a dark page.
 * The highlight colours (comparing, moving, sorted, pivot) are the same in both.
 */
public record VisualizerColors(
        Color bar, Color valueText,
        Color edge, Color vertex, Color vertexBorder, Color vertexText, Color labelBackground, Color muted) {

    public static final Color COMPARING = Color.web("#E3A63F");
    public static final Color MOVING = Color.web("#C23A62");
    public static final Color SORTED = Color.web("#4CC38A");
    public static final Color PIVOT = Color.web("#A08CF0");
    public static final Color ON_COLOUR_TEXT = Color.web("#120E10");

    public static final VisualizerColors DARK = new VisualizerColors(
            Color.web("#5A2C3C"), Color.web("#C7B9BF"),
            Color.web("#3A3034"), Color.web("#2A2225"), Color.web("#4A3D42"), Color.web("#F5EDF0"),
            Color.web("#1D1719"), Color.web("#A3959B"));

    public static final VisualizerColors LIGHT = new VisualizerColors(
            Color.web("#E9C9D4"), Color.web("#4A3F44"),
            Color.web("#D9CBD1"), Color.web("#FFFFFF"), Color.web("#C9B6BE"), Color.web("#231A1E"),
            Color.web("#FFFFFF"), Color.web("#6E6266"));

    /** The palette that suits the background behind {@code node}. */
    public static VisualizerColors matching(Node node) {
        for (Parent p = node.getParent(); p != null; p = p.getParent()) {
            if (p instanceof Region region) {
                Background background = region.getBackground();
                if (background != null) {
                    for (BackgroundFill fill : background.getFills()) {
                        if (fill.getFill() instanceof Color color && color.getOpacity() > 0.5) {
                            return color.getBrightness() > 0.5 ? LIGHT : DARK;
                        }
                    }
                }
            }
        }
        return DARK;
    }
}
