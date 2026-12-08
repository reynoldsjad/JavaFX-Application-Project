package com.jadenreynolds.domain;

import java.util.Objects;

/**
 * Represents an equipment item in the inventory.
 */
public class EquipmentItem {
    private final String itemId;
    private final String name;
    private final String category;
    private ItemCondition condition;
    private boolean available;

    /**
     * Creates an available equipment item with the supplied details.
     *
     * @param itemId the unique item identifier
     * @param name the item name
     * @param category the item's category
     * @param condition the item's initial condition
     * @throws IllegalArgumentException if an identifier or text value is blank
     * @throws NullPointerException if {@code condition} is {@code null}
     */
    public EquipmentItem(String itemId, String name, String category, ItemCondition condition) {
        if (itemId == null || itemId.isBlank()) {
            throw new IllegalArgumentException("Item ID must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Item name must not be blank");
        }
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Category must not be blank");
        }
        this.itemId = itemId.trim();
        this.name = name.trim();
        this.category = category.trim();
        this.condition = Objects.requireNonNull(condition, "Condition must not be null");
        this.available = true;
    }

    /**
     * Reports whether the item is available and not marked as needing repair.
     *
     * @return {@code true} if the item can be checked out
     */
    public boolean canBeCheckedOut() {
        return available && condition != ItemCondition.NEEDS_REPAIR;
    }

    /**
     * Marks this item as checked out.
     *
     * @throws IllegalStateException if the item is unavailable or needs repair
     */
    public void markCheckedOut() {
        if (!canBeCheckedOut()) {
            throw new IllegalStateException("Item cannot be checked out: " + itemId);
        }
        this.available = false;
    }

    /**
     * Marks this item as returned and available.
     */
    public void markReturned() {
        this.available = true;
    }

    /** @return {@code true} if the item is currently marked available */
    public boolean isAvailable() {
        return available;
    }

    /** @return the item identifier */
    public String getItemId() {
        return itemId;
    }

    /** @return the item name */
    public String getName() {
        return name;
    }

    /** @return the item category */
    public String getCategory() {
        return category;
    }

    /** @return the item's current condition */
    public ItemCondition getCondition() {
        return condition;
    }

    /**
     * Updates the item's condition.
     *
     * @param condition the new condition
     * @throws NullPointerException if {@code condition} is {@code null}
     */
    public void setCondition(ItemCondition condition) {
        this.condition = Objects.requireNonNull(condition, "Condition must not be null");
    }
}