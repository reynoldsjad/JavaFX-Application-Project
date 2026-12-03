package com.jadenreynolds.domain;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class BorrowerTest {

    @Test
    void canBorrowMoreReturnsTrueBelowLimitAndFalseAtOrAboveLimit() {
        Borrower borrower = new Borrower("B-101", "Jordan Lee", "jordan@example.com", 2);

        assertEquals("B-101", borrower.getBorrowerId());
        assertEquals("Jordan Lee", borrower.getFullName());
        assertEquals("jordan@example.com", borrower.getEmail());
        assertEquals(2, borrower.getMaxAllowedItems());

        assertTrue(borrower.canBorrowMore(0));
        assertTrue(borrower.canBorrowMore(1));
        assertFalse(borrower.canBorrowMore(2));
        assertFalse(borrower.canBorrowMore(3));
    }

    @Test
    void rejectsInvalidBorrowerFields() {
        assertThrows(IllegalArgumentException.class,
                () -> new Borrower("", "Jordan Lee", "jordan@example.com", 2));
        assertThrows(IllegalArgumentException.class,
                () -> new Borrower("B-102", "Jordan Lee", "jordan@example.com", 0));
    }
}
