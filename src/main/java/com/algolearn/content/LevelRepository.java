package com.algolearn.content;

import com.algolearn.model.Level;
import com.algolearn.model.LevelId;

import java.util.List;

/**
 * The single place the app gets its levels from.
 */
public final class LevelRepository {

    private static final List<Level> LEVELS = List.of(
            EasyLevel.create(),
            IntermediateLevel.create(),
            HardLevel.create());

    private LevelRepository() {
    }

    /** All levels in unlock order: Easy, Intermediate, Hard. */
    public static List<Level> all() {
        return LEVELS;
    }

    public static Level byId(LevelId id) {
        return LEVELS.stream()
                .filter(level -> level.id() == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No level " + id));
    }
}
