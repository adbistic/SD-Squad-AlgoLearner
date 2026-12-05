package com.algolearn.quiz;

import com.algolearn.model.Question;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The quiz engine. Keeps track of the current question, the student's answers
 * and the score. It has no UI code, so it can be unit tested on its own.
 */
public class Quiz {

    /** Minimum percentage needed to pass a milestone quiz and unlock the next level. */
    public static final int PASS_PERCENT = 60;

    private static final int NOT_ANSWERED = -1;

    private final List<Question> questions;
    private final int[] answers;
    private int currentIndex;

    public Quiz(List<Question> questions) {
        if (questions == null || questions.isEmpty()) {
            throw new IllegalArgumentException("A quiz needs at least one question");
        }
        this.questions = List.copyOf(questions);
        this.answers = new int[questions.size()];
        Arrays.fill(answers, NOT_ANSWERED);
    }

    public int size() {
        return questions.size();
    }

    public int currentIndex() {
        return currentIndex;
    }

    public Question currentQuestion() {
        return questions.get(currentIndex);
    }

    public boolean isCurrentAnswered() {
        return answers[currentIndex] != NOT_ANSWERED;
    }

    public boolean isLastQuestion() {
        return currentIndex == questions.size() - 1;
    }

    /**
     * Records the student's answer to the current question.
     *
     * @return true if the answer is correct
     */
    public boolean answer(int optionIndex) {
        Question question = currentQuestion();
        if (isCurrentAnswered()) {
            throw new IllegalStateException("This question was already answered");
        }
        if (optionIndex < 0 || optionIndex >= question.options().size()) {
            throw new IllegalArgumentException("No option " + optionIndex);
        }
        answers[currentIndex] = optionIndex;
        return question.isCorrect(optionIndex);
    }

    /**
     * Moves to the next question.
     *
     * @return false if there is no next question
     */
    public boolean next() {
        if (!isCurrentAnswered()) {
            throw new IllegalStateException("Answer the current question first");
        }
        if (isLastQuestion()) {
            return false;
        }
        currentIndex++;
        return true;
    }

    public boolean isFinished() {
        return Arrays.stream(answers).noneMatch(a -> a == NOT_ANSWERED);
    }

    /** How many questions have an answer so far. */
    public int answeredCount() {
        return (int) Arrays.stream(answers).filter(a -> a != NOT_ANSWERED).count();
    }

    /** Number of correct answers so far. */
    public int score() {
        int correct = 0;
        for (int i = 0; i < questions.size(); i++) {
            if (questions.get(i).isCorrect(answers[i])) {
                correct++;
            }
        }
        return correct;
    }

    public int percent() {
        return Math.round(score() * 100f / questions.size());
    }

    public boolean passed() {
        return percent() >= PASS_PERCENT;
    }

    public List<Question> questions() {
        return questions;
    }

    /** The option the student picked for question {@code index}, or -1 if unanswered. */
    public int answerAt(int index) {
        return answers[index];
    }

    public boolean isCorrectAt(int index) {
        return questions.get(index).isCorrect(answers[index]);
    }

    public List<Integer> wrongAnswerIndexes() {
        List<Integer> wrong = new ArrayList<>();
        for (int i = 0; i < questions.size(); i++) {
            if (!isCorrectAt(i)) {
                wrong.add(i);
            }
        }
        return wrong;
    }
}
