package com.jadenreynolds.domain;

import java.util.Objects;

public class EquipmentItem {
    private final String itemId;
    private final String name;
    private final String category;
    private ItemCondition condition;
    private boolean available;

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

    public boolean canBeCheckedOut() {
        return available && condition != ItemCondition.NEEDS_REPAIR;
    }

    public void markCheckedOut() {
        if (!canBeCheckedOut()) {
            throw new IllegalStateException("Item cannot be checked out: " + itemId);
        }
        this.available = false;
    }

    public void markReturned() {
        this.available = true;
    }

    public boolean isAvailable() {
        return available;
    }

    public String getItemId() {
        return itemId;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public ItemCondition getCondition() {
        return condition;
    }

    public void setCondition(ItemCondition condition) {
        this.condition = Objects.requireNonNull(condition, "Condition must not be null");
    }
}