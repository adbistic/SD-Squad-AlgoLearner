package com.algolearn;

import com.algolearn.content.LevelRepository;
import com.algolearn.progress.ProgressManager;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

/**
 * JavaFX entry point: creates the window and shows the home screen.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) {
        Scene scene = new Scene(new StackPane(), 1280, 800);
        scene.setFill(Color.web("#120E10"));
        scene.getStylesheets().add(App.class.getResource("styles.css").toExternalForm());

        Navigator navigator = new Navigator(scene, ProgressManager.createDefault(), LevelRepository.all());
        navigator.showHome();

        stage.setTitle("AlgoLearn · Learn algorithms step by step");
        stage.getIcons().add(appIcon(scene));
        stage.setMinWidth(1100);
        stage.setMinHeight(720);
        stage.setScene(scene);
        stage.show();
    }

    /** Draws the bordeaux "A" logo as the window icon. */
    private static Image appIcon(Scene scene) {
        Label mark = new Label("A");
        mark.getStyleClass().add("logo-mark");
        mark.setStyle("-fx-min-width: 64px; -fx-min-height: 64px; -fx-font-size: 34px; -fx-background-radius: 16px;");
        StackPane holder = new StackPane(mark);
        holder.setStyle("-fx-background-color: transparent;");
        Scene iconScene = new Scene(holder, Color.TRANSPARENT);
        iconScene.getStylesheets().addAll(scene.getStylesheets());
        SnapshotParameters parameters = new SnapshotParameters();
        parameters.setFill(Color.TRANSPARENT);
        return holder.snapshot(parameters, null);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
