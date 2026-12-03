package com.jadenreynolds.domain;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class CheckoutRecordTest {

    @Test
    void activeRecordIsOverdueOnlyAfterDueDate() {
        EquipmentItem item = new EquipmentItem("EQ-1", "Canon EOS R6", "Cameras", ItemCondition.GOOD);
        Borrower borrower = new Borrower("B-1", "Jordan Lee", "jordan@example.com", 3);
        LocalDate checkoutDate = LocalDate.of(2026, 12, 1);
        LocalDate dueDate = LocalDate.of(2026, 12, 5);

        CheckoutRecord record = new CheckoutRecord("REC-1", item, borrower, checkoutDate, dueDate);

        assertFalse(record.isOverdue(LocalDate.of(2026, 12, 5)));
        assertEquals(0, record.getDaysOverdue(LocalDate.of(2026, 12, 5)));

        assertTrue(record.isOverdue(LocalDate.of(2026, 12, 8)));
        assertEquals(3, record.getDaysOverdue(LocalDate.of(2026, 12, 8)));
    }

    @Test
    void closedRecordIsNoLongerOverdue() {
        EquipmentItem item = new EquipmentItem("EQ-1", "Canon EOS R6", "Cameras", ItemCondition.GOOD);
        Borrower borrower = new Borrower("B-1", "Jordan Lee", "jordan@example.com", 3);
        LocalDate checkoutDate = LocalDate.of(2026, 12, 1);
        LocalDate dueDate = LocalDate.of(2026, 12, 5);

        CheckoutRecord record = new CheckoutRecord("REC-1", item, borrower, checkoutDate, dueDate);
        record.closeRecord(LocalDate.of(2026, 12, 6));

        assertEquals(LocalDate.of(2026, 12, 6), record.getReturnDate());
        assertFalse(record.isOverdue(LocalDate.of(2026, 12, 10)));
        assertEquals(0, record.getDaysOverdue(LocalDate.of(2026, 12, 10)));
    }
}
