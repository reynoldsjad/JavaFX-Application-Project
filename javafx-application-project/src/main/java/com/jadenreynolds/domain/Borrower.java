package com.jadenreynolds.domain;

public class Borrower {
    private final String borrowerId;
    private final String fullName;
    private final String email;
    private final int maxAllowedItems;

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

    public boolean canBorrowMore(int currentActiveCount) {
        return currentActiveCount < maxAllowedItems;
    }

    public String getBorrowerId() {
        return borrowerId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public int getMaxAllowedItems() {
        return maxAllowedItems;
    }
}
