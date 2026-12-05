package com.algolearn.content;

import com.algolearn.model.Lesson;
import com.algolearn.model.Level;
import com.algolearn.model.LevelId;
import com.algolearn.model.Question;
import com.algolearn.model.Visualization;

import java.util.List;

/**
 * Level 2, Intermediate: Working Smarter. Lesson text comes from
 * docs/learning-material.md and the quiz from docs/quiz-questions.md.
 */
public final class IntermediateLevel {

    private IntermediateLevel() {
    }

    public static Level create() {
        return new Level(
                LevelId.INTERMEDIATE,
                "Working Smarter",
                "Use sorted data to search much faster, and meet divide and conquer with merge sort.",
                List.of(binarySearch(), insertionSort(), mergeSort()),
                quiz());
    }

    private static Lesson binarySearch() {
        return Lesson.named("Binary Search")
                .summary("On sorted data, halve the search area at every step.")
                .explanation("""
                        If the array is sorted, we don't need to check every element. Like opening a \
                        dictionary in the middle, we look at the middle element and throw away the half \
                        that cannot contain the target.
                        """)
                .steps("Keep two markers, low and high, around the possible area.",
                        "Look at the middle element.",
                        "If it is the target, you're done.",
                        "If it is smaller than the target, search the right half (low = mid + 1).",
                        "If it is bigger, search the left half (high = mid − 1).",
                        "If low passes high, the target isn't there.")
                .note("Why it's fast", "Each step halves the area. 1,000,000 elements need only about "
                        + "20 steps (2²⁰ ≈ 1,000,000).")
                .note("Important", "It only works on sorted data.")
                .realLife("Finding a word in a dictionary or a page number in a book.")
                .code("""
                        public static int search(int[] sorted, int target) {
                            int low = 0;
                            int high = sorted.length - 1;
                            while (low <= high) {
                                int mid = low + (high - low) / 2;
                                if (sorted[mid] == target) {
                                    return mid;
                                } else if (sorted[mid] < target) {
                                    low = mid + 1;    // search the right half
                                } else {
                                    high = mid - 1;   // search the left half
                                }
                            }
                            return -1;                // not found
                        }
                        """)
                .complexity("O(log n)", "O(1)")
                .build();
    }

    private static Lesson insertionSort() {
        return Lesson.named("Insertion Sort")
                .summary("Build a sorted section by inserting each new value in the right place.")
                .explanation("""
                        Insertion sort works like sorting playing cards in your hand: pick up one card at \
                        a time and slide it into the correct position among the cards you already hold.
                        """)
                .steps("Treat the first element as a sorted section.",
                        "Take the next element (the \"key\").",
                        "Shift every bigger value in the sorted section one step right.",
                        "Insert the key into the gap.",
                        "Repeat for every element.")
                .note("Good to know", "The worst case (reversed array) is O(n²), but on nearly sorted data "
                        + "it's almost O(n). That's why real sorting libraries use it for small or "
                        + "almost-sorted pieces.")
                .realLife("Sorting the cards in your hand during a card game.")
                .code("""
                        public static void sort(int[] array) {
                            for (int i = 1; i < array.length; i++) {
                                int key = array[i];
                                int j = i - 1;
                                while (j >= 0 && array[j] > key) {
                                    array[j + 1] = array[j];   // shift right
                                    j--;
                                }
                                array[j + 1] = key;            // insert
                            }
                        }
                        """)
                .complexity("O(n²), best case O(n)", "O(1)")
                .visualization(Visualization.INSERTION_SORT)
                .build();
    }

    private static Lesson mergeSort() {
        return Lesson.named("Merge Sort")
                .summary("Divide the array in half, sort each half, then merge them.")
                .explanation("""
                        Merge sort uses divide and conquer: break a big problem into smaller ones of the \
                        same kind, solve them, and combine the answers.
                        """)
                .steps("An array with 0 or 1 elements is already sorted.",
                        "Split the array into a left half and a right half.",
                        "Sort each half with merge sort (the method calls itself: recursion).",
                        "Merge the two sorted halves by repeatedly taking the smaller front element.")
                .note("Why it's fast", "Splitting gives about log n levels, and each level does n work, "
                        + "so it's O(n log n) always. Sorting 1,000,000 values takes about 20 million steps "
                        + "instead of about 1,000,000,000,000 for an O(n²) sort.")
                .note("Cost", "It needs an extra array (O(n) memory).")
                .realLife("Two people each sort half of a pile of exam papers, then combine their piles.")
                .code("""
                        static void sort(int[] a, int[] buf, int left, int right) {
                            if (left >= right) return;
                            int mid = left + (right - left) / 2;
                            sort(a, buf, left, mid);          // sort left half
                            sort(a, buf, mid + 1, right);     // sort right half
                            merge(a, buf, left, mid, right);  // combine them
                        }

                        static void merge(int[] a, int[] buf, int left, int mid, int right) {
                            System.arraycopy(a, left, buf, left, right - left + 1);
                            int i = left, j = mid + 1, k = left;
                            while (i <= mid && j <= right) {
                                a[k++] = (buf[i] <= buf[j]) ? buf[i++] : buf[j++];
                            }
                            while (i <= mid)   a[k++] = buf[i++];
                            while (j <= right) a[k++] = buf[j++];
                        }
                        """)
                .complexity("O(n log n)", "O(n)")
                .visualization(Visualization.MERGE_SORT)
                .build();
    }

    private static List<Question> quiz() {
        return List.of(
                new Question("Binary search needs sorted data",
                        "What must be true about an array before you use binary search on it?",
                        List.of("It must have an even length",
                                "It must be sorted",
                                "It must contain no negative numbers",
                                "Nothing, it works on any array"),
                        1,
                        "Binary search discards half by comparing with the middle, which only makes sense on sorted data."),
                new Question("Steps for 1,000,000 elements",
                        "About how many steps does binary search need for 1,000,000 sorted elements?",
                        List.of("About 20", "About 1,000", "About 500,000", "About 1,000,000"),
                        0,
                        "Each step halves the area, and 2²⁰ ≈ 1,000,000, so about 20 steps."),
                new Question("When insertion sort is fast",
                        "When is insertion sort fast?",
                        List.of("When the array is reversed",
                                "When the array is nearly sorted",
                                "When all values are negative",
                                "Never, it is always O(n²)"),
                        1,
                        "On nearly sorted data each value only shifts a little, so it runs in about O(n)."),
                new Question("Merge sort strategy",
                        "What strategy does merge sort use?",
                        List.of("Greedy", "Brute force", "Divide and conquer", "Random guessing"),
                        2,
                        "It splits the array into halves, sorts each half, and combines the results."),
                new Question("Merge sort complexity",
                        "What is the time complexity of merge sort?",
                        List.of("O(n)", "O(log n)", "O(n log n)", "O(n²)"),
                        2,
                        "About log n levels of splitting, and each level does O(n) merging work."));
    }
}
