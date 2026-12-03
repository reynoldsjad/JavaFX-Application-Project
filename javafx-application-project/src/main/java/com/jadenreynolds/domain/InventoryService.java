package com.jadenreynolds.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class InventoryService {
    private final List<EquipmentItem> items = new ArrayList<>();
    private final List<Borrower> borrowers = new ArrayList<>();
    private final List<CheckoutRecord> records = new ArrayList<>();

    public void addItem(EquipmentItem item) {
        Objects.requireNonNull(item, "Item must not be null");
        items.add(item);
    }

    public void registerBorrower(Borrower borrower) {
        Objects.requireNonNull(borrower, "Borrower must not be null");
        borrowers.add(borrower);
    }

    public CheckoutRecord checkoutItem(String itemId, String borrowerId, LocalDate dueDate) {
    return checkoutItem(itemId, borrowerId, LocalDate.now(), dueDate);
}

public CheckoutRecord checkoutItem( // Opens the method and receives item ID, borrower ID, checkout date, and due date.
        String itemId, String borrowerId, LocalDate checkoutDate, LocalDate dueDate) { // Starts the method with the specified checkout date and due date.
    Objects.requireNonNull(checkoutDate, "Checkout date must not be null"); // Ensures the checkout date is not null.
    Objects.requireNonNull(dueDate, "Due date must not be null"); // Ensures the due date is not null.
    EquipmentItem item = findItemById(itemId); // Retrieves the item by its ID.
    Borrower borrower = findBorrowerById(borrowerId); // Retrieves the borrower by its ID.


    if (!item.canBeCheckedOut()) { // Checks if the item can be checked out.
        throw new IllegalStateException("Item is not available for checkout: " + itemId); // Throws an exception if the item cannot be checked out.
    }

    int activeCount = countActiveCheckoutsForBorrower(borrowerId); // Counts the number of active checkouts for the borrower.
    if (!borrower.canBorrowMore(activeCount)) { // Checks if the borrower can borrow more items.
        throw new IllegalStateException("Borrower has reached maximum allowed items"); // Throws an exception if the borrower cannot borrow more items.
    }

    if (hasOverdueItems(borrowerId, checkoutDate)) { // Checks if the borrower has any overdue items.
        throw new IllegalStateException("Borrower has overdue items"); // Throws an error to prevent the borrower from checking out new items while having overdue items.
    }

    item.markCheckedOut(); // Marks the item as checked out and unavailable for further checkout.
    String recordId = "REC-" + (records.size() + 1); // Generates a unique record ID for the checkout.
    CheckoutRecord record = new CheckoutRecord( // Creates a new checkout record with the specified details.
            recordId, item, borrower, checkoutDate, dueDate); // Initializes the checkout record with the specified details.
    records.add(record); // Adds the checkout record to the list of records.
    return record; // Returns the newly created checkout record.
} // End of the checkoutItem method.

    public void returnItem(String itemId, LocalDate returnDate) {
        Objects.requireNonNull(returnDate, "Return date must not be null");
        EquipmentItem item = findItemById(itemId);

        CheckoutRecord activeRecord = records.stream()
                .filter(r -> r.getItem().getItemId().equals(itemId) && r.getReturnDate() == null)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No active checkout found for item: " + itemId));

        activeRecord.closeRecord(returnDate);
        item.markReturned();
    }

    public boolean hasOverdueItems(String borrowerId, LocalDate currentDate) {
        Objects.requireNonNull(currentDate, "Current date must not be null");
        return records.stream()
                .anyMatch(r -> r.getBorrower().getBorrowerId().equals(borrowerId)
                        && r.isOverdue(currentDate));
    }

    public List<EquipmentItem> getAllItems() {
        return List.copyOf(items);
    }

    public List<Borrower> getBorrowers() {
        return List.copyOf(borrowers);
    }

    public List<CheckoutRecord> getActiveRecords() {
        return records.stream()
                .filter(r -> r.getReturnDate() == null)
                .toList();
    }

    public CheckoutRecord getActiveRecordForItem(String itemId) {
        return records.stream()
                .filter(r -> r.getItem().getItemId().equals(itemId) && r.getReturnDate() == null)
                .findFirst()
                .orElse(null);
    }

    public int getActiveCheckoutCount(String borrowerId) {
        return countActiveCheckoutsForBorrower(borrowerId);
    }

    public List<EquipmentItem> getAvailableItems() {
        return items.stream()
                .filter(EquipmentItem::canBeCheckedOut)
                .toList();
    }

    public List<CheckoutRecord> getOverdueRecords(LocalDate currentDate) {
        Objects.requireNonNull(currentDate, "Current date must not be null");
        return records.stream()
                .filter(r -> r.isOverdue(currentDate))
                .toList();
    }

    public List<EquipmentItem> searchItems(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return List.copyOf(items);
        }
        String query = keyword.trim().toLowerCase();
        return items.stream()
                .filter(item -> item.getName().toLowerCase().contains(query)
                        || item.getCategory().toLowerCase().contains(query)
                        || item.getItemId().toLowerCase().contains(query))
                .toList();
    }

    private int countActiveCheckoutsForBorrower(String borrowerId) {
        return (int) records.stream()
                .filter(r -> r.getBorrower().getBorrowerId().equals(borrowerId)
                        && r.getReturnDate() == null)
                .count();
    }

    private EquipmentItem findItemById(String itemId) {
        return items.stream()
                .filter(i -> i.getItemId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Item not found: " + itemId));
    }

    private Borrower findBorrowerById(String borrowerId) {
        return borrowers.stream()
                .filter(b -> b.getBorrowerId().equals(borrowerId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Borrower not found: " + borrowerId));
    }
}