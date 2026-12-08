package com.jadenreynolds.domain;

/**
 * Represents a person who may borrow equipment from the inventory.
 */
public class Borrower {
    private final String borrowerId;
    private final String fullName;
    private final String email;
    private final int maxAllowedItems;

    /**
     * Creates a borrower with an identifier, name, email address, and checkout limit.
     *
     * @param borrowerId the unique borrower identifier
     * @param fullName the borrower's full name
     * @param email the borrower's email address
     * @param maxAllowedItems the maximum number of items the borrower may have checked out
     * @throws IllegalArgumentException if any text value is blank or the checkout limit is not positive
     */
    public Borrower(String borrowerId, String fullName, String email, int maxAllowedItems) {
        if (borrowerId == null || borrowerId.isBlank()) {
            throw new IllegalArgumentException("Borrower ID must not be blank");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name must not be blank");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email must not be blank");
        }
        if (maxAllowedItems <= 0) {
            throw new IllegalArgumentException("Max allowed items must be greater than zero");
        }
        this.borrowerId = borrowerId.trim();
        this.fullName = fullName.trim();
        this.email = email.trim();
        this.maxAllowedItems = maxAllowedItems;
    }

    /**
     * Reports whether the borrower may check out another item.
     *
     * @param currentActiveCount the borrower's current number of active checkouts
     * @return {@code true} if the current count is below the checkout limit
     */
    public boolean canBorrowMore(int currentActiveCount) {
        return currentActiveCount < maxAllowedItems;
    }

    /**
     * Returns the borrower identifier.
     *
     * @return the borrower identifier
     */
    public String getBorrowerId() {
        return borrowerId;
    }

    /**
     * Returns the borrower's full name.
     *
     * @return the full name
     */
    public String getFullName() {
        return fullName;
    }

    /**
     * Returns the borrower's email address.
     *
     * @return the email address
     */
    public String getEmail() {
        return email;
    }

    /**
     * Returns the maximum number of items this borrower may check out.
     *
     * @return the maximum allowed item count
     */
    public int getMaxAllowedItems() {
        return maxAllowedItems;
    }
}
