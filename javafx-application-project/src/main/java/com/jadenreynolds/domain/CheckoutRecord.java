package com.jadenreynolds.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public class CheckoutRecord {
    private final String recordId;
    private final EquipmentItem item;
    private final Borrower borrower;
    private final LocalDate checkoutDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    public CheckoutRecord(
            String recordId,
            EquipmentItem item,
            Borrower borrower,
            LocalDate checkoutDate,
            LocalDate dueDate) {
        if (recordId == null || recordId.isBlank()) {
            throw new IllegalArgumentException("Record ID must not be blank");
        }
        this.recordId = recordId.trim();
        this.item = Objects.requireNonNull(item, "Item must not be null");
        this.borrower = Objects.requireNonNull(borrower, "Borrower must not be null");
        this.checkoutDate = Objects.requireNonNull(checkoutDate, "Checkout date must not be null");
        this.dueDate = Objects.requireNonNull(dueDate, "Due date must not be null");
        if (dueDate.isBefore(checkoutDate)) {
            throw new IllegalArgumentException("Due date cannot be before checkout date");
        }
        this.returnDate = null;
    }

    public boolean isOverdue(LocalDate currentDate) {
        Objects.requireNonNull(currentDate, "Current date must not be null");
        return returnDate == null && currentDate.isAfter(dueDate);
    }

    public long getDaysOverdue(LocalDate currentDate) {
        if (!isOverdue(currentDate)) {
            return 0;
        }
        return ChronoUnit.DAYS.between(dueDate, currentDate);
    }

    public void closeRecord(LocalDate returnDate) {
        Objects.requireNonNull(returnDate, "Return date must not be null");
        if (this.returnDate != null) {
            throw new IllegalStateException("Checkout record is already closed");
        }
        if (returnDate.isBefore(checkoutDate)) {
            throw new IllegalArgumentException("Return date cannot be before checkout date");
        }
        this.returnDate = returnDate;
    }

    public String getRecordId() {
        return recordId;
    }

    public EquipmentItem getItem() {
        return item;
    }

    public Borrower getBorrower() {
        return borrower;
    }

    public LocalDate getCheckoutDate() {
        return checkoutDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }
}
