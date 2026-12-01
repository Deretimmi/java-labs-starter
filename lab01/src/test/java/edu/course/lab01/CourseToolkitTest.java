package edu.course.lab01;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CourseToolkitTest {

    // --- isEven (стартовые + подготовительная часть) ---

    @Test
    void returnsTrueForPositiveEvenNumber() {
        assertTrue(CourseToolkit.isEven(4));
    }

    @Test
    void returnsFalseForPositiveOddNumber() {
        assertFalse(CourseToolkit.isEven(5));
    }

    @Test
    void returnsTrueForZero() {
        assertTrue(CourseToolkit.isEven(0));
    }

    @Test
    void returnsTrueForNegativeEvenNumber() {
        int number = -8;
        boolean result = CourseToolkit.isEven(number);
        assertTrue(result);
    }

    // --- isPrime ---

    @Test
    void returnsFalseForNumbersLessThanTwo() {
        assertFalse(CourseToolkit.isPrime(-5));
        assertFalse(CourseToolkit.isPrime(0));
        assertFalse(CourseToolkit.isPrime(1));
    }

    @Test
    void returnsTrueForTwo() {
        assertTrue(CourseToolkit.isPrime(2));
    }

    @Test
    void returnsTrueForPrimeNumber() {
        assertTrue(CourseToolkit.isPrime(17));
    }

    @Test
    void returnsFalseForCompositeNumber() {
        assertFalse(CourseToolkit.isPrime(15));
    }

    @Test
    void returnsFalseForSquareOfPrimeNumber() {
        assertFalse(CourseToolkit.isPrime(49));
    }

    // --- isPalindrome ---

    @Test
    void returnsTrueForSimplePalindrome() {
        assertTrue(CourseToolkit.isPalindrome("level"));
    }

    @Test
    void returnsFalseForNonPalindrome() {
        assertFalse(CourseToolkit.isPalindrome("java"));
    }

    @Test
    void isCaseSensitiveInPalindromeCheck() {
        assertFalse(CourseToolkit.isPalindrome("Level"));
    }

    @Test
    void treatsSpacesAsSignificantInPalindromeCheck() {
        assertFalse(CourseToolkit.isPalindrome("nurses run"));
        assertTrue(CourseToolkit.isPalindrome("a b a"));
    }

    @Test
    void returnsTrueForEmptyString() {
        assertTrue(CourseToolkit.isPalindrome(""));
    }

    @Test
    void throwsExceptionWhenPalindromeInputIsNull() {
        assertThrows(IllegalArgumentException.class, () -> CourseToolkit.isPalindrome(null));
    }

    // --- average ---

    @Test
    void calculatesFractionalAverageAndDoesNotMutateArray() {
        int[] values = {1, 2, 3, 4};
        int[] snapshot = {1, 2, 3, 4};

        double result = CourseToolkit.average(values);

        assertEquals(2.5, result, 1e-9);
        assertArrayEquals(snapshot, values);
    }

    @Test
    void calculatesAverageForNegativeNumbers() {
        int[] values = {-5, -2};

        double result = CourseToolkit.average(values);

        assertEquals(-3.5, result, 1e-9);
    }

    @Test
    void throwsExceptionWhenAverageInputIsNull() {
        assertThrows(IllegalArgumentException.class, () -> CourseToolkit.average(null));
    }

    @Test
    void throwsExceptionWhenAverageInputIsEmpty() {
        assertThrows(IllegalArgumentException.class, () -> CourseToolkit.average(new int[0]));
    }
}
