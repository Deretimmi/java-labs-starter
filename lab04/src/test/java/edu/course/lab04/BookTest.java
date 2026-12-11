package edu.course.lab04;

import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookTest {

    @Test
    void findsValueInHashMapByDifferentBookInstanceWithSameIsbn() {
        HashMap<Book, String> shelfByBook = new HashMap<>();
        Book firstCopy = new Book("978-0134685991", "Effective Java");
        Book secondCopy = new Book("978-0134685991", "Effective Java (3rd Edition)");

        shelfByBook.put(firstCopy, "Shelf A-1");

        assertNotSame(firstCopy, secondCopy);
        assertEquals(firstCopy, secondCopy);
        assertEquals(firstCopy.hashCode(), secondCopy.hashCode());
        assertEquals("Shelf A-1", shelfByBook.get(secondCopy));
    }

    @Test
    void booksWithDifferentIsbnAreNotEqual() {
        Book firstBook = new Book("978-0134685991", "Effective Java");
        Book secondBook = new Book("978-0596009205", "Head First Java");

        assertNotEquals(firstBook, secondBook);
        assertFalse(firstBook.equals(secondBook));
    }

    @Test
    void equalsReturnsFalseForNullAndDifferentType() {
        Book book = new Book("978-0134685991", "Effective Java");

        assertFalse(book.equals(null));
        assertFalse(book.equals("978-0134685991"));
        assertTrue(book.equals(book));
    }
}
