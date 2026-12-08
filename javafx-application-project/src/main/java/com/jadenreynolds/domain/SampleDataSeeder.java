package com.jadenreynolds.domain;

import java.time.LocalDate;

/**
 * Seeds the inventory service with sample equipment, borrowers, and checkouts.
 */
public final class SampleDataSeeder {

    private SampleDataSeeder() {
    }

    /**
     * Populates the supplied inventory service with demonstration data.
     *
     * @param service the inventory service to populate
     * @throws NullPointerException if {@code service} is {@code null}
     */
    public static void seed(InventoryService service) {
        EquipmentItem eq1001 = new EquipmentItem("EQ-1001", "Canon EOS R5", "Camera", ItemCondition.EXCELLENT);
        EquipmentItem eq1002 = new EquipmentItem("EQ-1002", "Manfrotto Tripod", "Support", ItemCondition.GOOD);
        EquipmentItem eq1003 = new EquipmentItem("EQ-1003", "Sennheiser Mic", "Audio", ItemCondition.EXCELLENT);
        EquipmentItem eq1004 = new EquipmentItem("EQ-1004", "MacBook Pro 14\"", "Computer", ItemCondition.EXCELLENT);
        EquipmentItem eq1005 = new EquipmentItem("EQ-1005", "LED Light Panel", "Lighting", ItemCondition.NEEDS_REPAIR);
        EquipmentItem eq1006 = new EquipmentItem("EQ-1006", "Zoom H6 Recorder", "Audio", ItemCondition.GOOD);
        EquipmentItem eq1007 = new EquipmentItem("EQ-1007", "GoPro Hero 11", "Camera", ItemCondition.EXCELLENT);

        service.addItem(eq1001);
        service.addItem(eq1002);
        service.addItem(eq1003);
        service.addItem(eq1004);
        service.addItem(eq1005);
        service.addItem(eq1006);
        service.addItem(eq1007);

        Borrower john = new Borrower("B-2045", "John Doe", "john.doe@example.com", 3);
        Borrower alice = new Borrower("B-3012", "Alice Smith", "alice.smith@example.com", 3);
        Borrower bob = new Borrower("B-4401", "Bob Brown", "bob.brown@example.com", 3);

        service.registerBorrower(john);
        service.registerBorrower(alice);
        service.registerBorrower(bob);

        LocalDate today = LocalDate.now();
        // Active checkout for Manfrotto Tripod (EQ-1002)
        service.checkoutItem("EQ-1002", "B-2045", today.minusDays(2), today.plusDays(5));
        // Overdue checkout for Zoom H6 Recorder (EQ-1006)
        service.checkoutItem("EQ-1006", "B-3012", today.minusDays(12), today.minusDays(3));
    }
}
