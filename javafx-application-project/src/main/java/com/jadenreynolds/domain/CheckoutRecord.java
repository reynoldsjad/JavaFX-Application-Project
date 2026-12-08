package com.jadenreynolds.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Records an equipment checkout, including its borrower, dates, and return status.
 */
public class CheckoutRecord {
    private final String recordId;
    private final EquipmentItem item;
    private final Borrower borrower;
    private final LocalDate checkoutDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    /**
     * Creates an active checkout record.
     *
     * @param recordId the unique record identifier
     * @param item the equipment item being checked out
     * @param borrower the person borrowing the item
     * @param checkoutDate the date of checkout
     * @param dueDate the date by which the item is due
     * @throws IllegalArgumentException if a required text value is blank or the due date is before checkout
     * @throws NullPointerException if a required object or date is {@code null}
     */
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

    /**
     * Reports whether this record is overdue on the supplied date.
     *
     * @param currentDate the date to compare with the due date
     * @return {@code true} if the record is active and past its due date
     * @throws NullPointerException if {@code currentDate} is {@code null}
     */
    public boolean isOverdue(LocalDate currentDate) {
        Objects.requireNonNull(currentDate, "Current date must not be null");
        return returnDate == null && currentDate.isAfter(dueDate);
    }

    /**
     * Calculates how many days this record is overdue on the supplied date.
     *
     * @param currentDate the date used to calculate the overdue period
     * @return the number of overdue days, or zero if the record is not overdue
     */
    public long getDaysOverdue(LocalDate currentDate) {
        if (!isOverdue(currentDate)) {
            return 0;
        }
        return ChronoUnit.DAYS.between(dueDate, currentDate);
    }

    /**
     * Marks this checkout as returned on the supplied date.
     *
     * @param returnDate the date the item was returned
     * @throws IllegalStateException if this record has already been closed
     * @throws IllegalArgumentException if the return date is before the checkout date
     * @throws NullPointerException if {@code returnDate} is {@code null}
     */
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

    /** @return the checkout record identifier */
    public String getRecordId() {
        return recordId;
    }

    /** @return the equipment item associated with this record */
    public EquipmentItem getItem() {
        return item;
    }

    /** @return the borrower associated with this record */
    public Borrower getBorrower() {
        return borrower;
    }

    /** @return the checkout date */
    public LocalDate getCheckoutDate() {
        return checkoutDate;
    }

    /** @return the due date */
    public LocalDate getDueDate() {
        return dueDate;
    }

    /** @return the return date, or {@code null} when the record is still active */
    public LocalDate getReturnDate() {
        return returnDate;
    }
}
