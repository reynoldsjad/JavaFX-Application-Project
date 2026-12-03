package com.jadenreynolds.domain;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class ItemConditionTest {

    @Test
    void definesDistinctNonNullConditions() {
        assertNotNull(ItemCondition.EXCELLENT);
        assertNotNull(ItemCondition.GOOD);
        assertNotNull(ItemCondition.NEEDS_REPAIR);

        assertNotEquals(ItemCondition.EXCELLENT, ItemCondition.GOOD);
        assertNotEquals(ItemCondition.GOOD, ItemCondition.NEEDS_REPAIR);
        assertNotEquals(ItemCondition.EXCELLENT, ItemCondition.NEEDS_REPAIR);
    }
}