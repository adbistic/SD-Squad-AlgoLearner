package com.algolearn;

/**
 * Plain main class that starts the JavaFX app.
 * <p>
 * Running {@link App} directly from an IDE can fail with "JavaFX runtime
 * components are missing" when JavaFX is on the classpath instead of the
 * module path. Starting from a class that does not extend Application avoids that,
 * so in IntelliJ just run this file.
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        App.main(args);
    }
}
