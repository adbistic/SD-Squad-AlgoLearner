-- AlgoLearn progress database (H2). Runs every time the server starts;
-- IF NOT EXISTS keeps the data that is already there.

-- One row per finished lesson.
CREATE TABLE IF NOT EXISTS lesson_progress (
    level        VARCHAR(20) NOT NULL,
    lesson_index INT         NOT NULL,
    completed_at TIMESTAMP   DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (level, lesson_index)
);

-- One row per quiz attempt. Best score and "passed" are calculated from these rows.
CREATE TABLE IF NOT EXISTS quiz_attempt (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    level    VARCHAR(20) NOT NULL,
    percent  INT         NOT NULL,
    passed   BOOLEAN     NOT NULL,
    taken_at TIMESTAMP   DEFAULT CURRENT_TIMESTAMP
);
