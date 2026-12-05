package com.algolearn.content;

import com.algolearn.model.Lesson;
import com.algolearn.model.Level;
import com.algolearn.model.LevelId;
import com.algolearn.model.Question;
import com.algolearn.model.Visualization;

import java.util.List;

/**
 * Level 1, Easy: First Steps. Lesson text comes from docs/learning-material.md
 * and the quiz from docs/quiz-questions.md.
 */
public final class EasyLevel {

    private EasyLevel() {
    }

    public static Level create() {
        return new Level(
                LevelId.EASY,
                "First Steps",
                "What an algorithm is, how we measure its speed, and your first search and sorting algorithms.",
                List.of(linearSearch(), bubbleSort(), selectionSort()),
                quiz());
    }

    private static Lesson linearSearch() {
        return Lesson.named("Linear Search & Big-O")
                .summary("Check every item one by one, and learn how we describe an algorithm's speed.")
                .explanation("""
                        An algorithm is a clear, step-by-step recipe for solving a problem. Linear search \
                        is the simplest way to find a value in a list: start at the first element and \
                        compare each one with the target until you find it or reach the end.
                        """)
                .steps("Look at the element at position 0.",
                        "If it equals the target, return its position.",
                        "Otherwise move to the next position and repeat.",
                        "If you reach the end without finding it, return -1.")
                .note("What is Big-O?", "Big-O describes how the running time grows when the input gets "
                        + "bigger. With n elements, linear search may need to check all n in the worst case, "
                        + "so it is O(n) (\"linear time\"). It only needs one counter as extra memory, so its "
                        + "space is O(1) (\"constant space\").")
                .realLife("Looking for a friend's name on an unsorted guest list, one line at a time.")
                .code("""
                        public static int search(int[] array, int target) {
                            for (int i = 0; i < array.length; i++) {
                                if (array[i] == target) {
                                    return i;   // found it
                                }
                            }
                            return -1;          // not in the array
                        }
                        """)
                .complexity("O(n)", "O(1)")
                .build();
    }

    private static Lesson bubbleSort() {
        return Lesson.named("Bubble Sort")
                .summary("Swap neighbours that are in the wrong order until nothing moves.")
                .explanation("""
                        Sorting means putting values in order, for example from smallest to largest. \
                        Bubble sort repeatedly compares neighbours and swaps them when they are in the \
                        wrong order. After each pass, the largest remaining value "bubbles up" to the end.
                        """)
                .steps("Compare each pair of neighbours from left to right.",
                        "If the left one is bigger, swap them.",
                        "After one pass, the largest value is at the end.",
                        "Repeat, ignoring the already-sorted end.",
                        "If a whole pass makes no swaps, the array is sorted, so stop early.")
                .note("Example", "[5, 1, 4, 2] → after pass 1: [1, 4, 2, 5] → after pass 2: [1, 2, 4, 5] ✔")
                .realLife("Lining up students by height by letting neighbours swap places.")
                .code("""
                        public static void sort(int[] array) {
                            int n = array.length;
                            for (int pass = 0; pass < n - 1; pass++) {
                                boolean swapped = false;
                                for (int j = 0; j < n - 1 - pass; j++) {
                                    if (array[j] > array[j + 1]) {
                                        // swap neighbours
                                        int temp = array[j];
                                        array[j] = array[j + 1];
                                        array[j + 1] = temp;
                                        swapped = true;
                                    }
                                }
                                if (!swapped) {
                                    return;   // already sorted
                                }
                            }
                        }
                        """)
                .complexity("O(n²)", "O(1)")
                .visualization(Visualization.BUBBLE_SORT)
                .build();
    }

    private static Lesson selectionSort() {
        return Lesson.named("Selection Sort")
                .summary("Repeatedly select the smallest remaining value and move it to the front.")
                .explanation("""
                        Selection sort splits the array into a sorted part (left) and an unsorted part \
                        (right). Each round it finds the smallest value in the unsorted part and moves it \
                        to the end of the sorted part.
                        """)
                .steps("Find the smallest value in the unsorted part.",
                        "Swap it with the first element of the unsorted part.",
                        "The sorted part grows by one.",
                        "Repeat until the unsorted part is empty.")
                .note("Example", "[5, 2, 8, 1] → swap 1 to the front → [1, 2, 8, 5] → 2 stays → "
                        + "swap 5 forward → [1, 2, 5, 8] ✔")
                .note("Good to know", "It always does about n × n comparisons, even on sorted data, "
                        + "but it makes very few swaps (at most n − 1).")
                .realLife("Picking the smallest card from the table again and again and placing it in a row.")
                .code("""
                        public static void sort(int[] array) {
                            int n = array.length;
                            for (int i = 0; i < n - 1; i++) {
                                int minIndex = i;
                                for (int j = i + 1; j < n; j++) {
                                    if (array[j] < array[minIndex]) {
                                        minIndex = j;
                                    }
                                }
                                // move the smallest value to the front
                                int temp = array[i];
                                array[i] = array[minIndex];
                                array[minIndex] = temp;
                            }
                        }
                        """)
                .complexity("O(n²)", "O(1)")
                .visualization(Visualization.SELECTION_SORT)
                .build();
    }

    private static List<Question> quiz() {
        return List.of(
                new Question("Linear search return value",
                        "What does linear search return if the target is not in the array?",
                        List.of("0", "-1", "The last index", "It throws an exception"),
                        1,
                        "We return -1 because it can never be a valid index."),
                new Question("Worst case of linear search",
                        "What is the worst-case time complexity of linear search on n elements?",
                        List.of("O(1)", "O(log n)", "O(n)", "O(n²)"),
                        2,
                        "In the worst case the target is last or missing, so all n elements are checked."),
                new Question("Bubble sort after one pass",
                        "In bubble sort, what is guaranteed after the first full pass?",
                        List.of("The smallest value is at the front",
                                "The largest value is at the end",
                                "The array is sorted",
                                "Nothing is guaranteed"),
                        1,
                        "Each swap carries the biggest value seen so far to the right, so it ends up last."),
                new Question("Selection sort first swap",
                        "Selection sort on [5, 2, 8, 1]: what does the array look like after the first swap?",
                        List.of("[2, 5, 8, 1]", "[1, 2, 8, 5]", "[1, 5, 8, 2]", "[5, 2, 1, 8]"),
                        1,
                        "The smallest value 1 swaps with the first element 5; nothing else moves."),
                new Question("When bubble sort stops early",
                        "Why can bubble sort stop early?",
                        List.of("When a pass makes no swaps",
                                "When it finds the target",
                                "After exactly n / 2 passes",
                                "It can never stop early"),
                        0,
                        "If no neighbours were swapped in a whole pass, every pair is in order, so the array is sorted."));
    }
}
