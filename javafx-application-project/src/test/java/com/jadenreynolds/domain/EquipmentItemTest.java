package com.jadenreynolds.domain;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class EquipmentItemTest {

    @Test
    void newAvailableItemInGoodConditionCanBeCheckedOut() {
        EquipmentItem item = new EquipmentItem(
                "EQ-101", "Canon EOS R6", "Cameras", ItemCondition.GOOD);

        assertEquals("EQ-101", item.getItemId());
        assertEquals("Canon EOS R6", item.getName());
        assertEquals("Cameras", item.getCategory());
        assertEquals(ItemCondition.GOOD, item.getCondition());
        assertTrue(item.isAvailable());
        assertTrue(item.canBeCheckedOut());
    }

    @Test
    void markCheckedOutAndMarkReturnedUpdateAvailability() {
        EquipmentItem item = new EquipmentItem(
                "EQ-102", "Shure SM7B", "Audio", ItemCondition.EXCELLENT);

        item.markCheckedOut();
        assertFalse(item.isAvailable());
        assertFalse(item.canBeCheckedOut());

        item.markReturned();
        assertTrue(item.isAvailable());
        assertTrue(item.canBeCheckedOut());
    }

    @Test
    void itemNeedingRepairCannotBeCheckedOut() {
        EquipmentItem item = new EquipmentItem(
                "EQ-103", "Manfrotto Tripod", "Supports", ItemCondition.NEEDS_REPAIR);

        assertFalse(item.canBeCheckedOut());
    }
}
