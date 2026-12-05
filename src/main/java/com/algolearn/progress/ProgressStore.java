package com.algolearn.progress;

import com.algolearn.api.ProgressSnapshot;
import com.algolearn.model.LevelId;

/**
 * Where progress is kept. ProgressManager only talks to this interface, so it
 * doesn't care whether the data goes to the progress server or to a local file.
 */
public interface ProgressStore {

    /** Everything saved so far. */
    ProgressSnapshot load();

    void saveLesson(LevelId level, int index);

    void saveQuizAttempt(LevelId level, int percent, boolean passed);

    void reset();
}
