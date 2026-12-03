package com.jadenreynolds.domain;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InventoryServiceTest {

    private InventoryService service;
    private EquipmentItem camera;
    private EquipmentItem brokenMic;
    private Borrower borrower;

    @BeforeEach
    void setUp() {
        service = new InventoryService();
        camera = new EquipmentItem("EQ-1", "Canon EOS R6", "Cameras", ItemCondition.GOOD);
        brokenMic = new EquipmentItem("EQ-2", "Broken Mic", "Audio", ItemCondition.NEEDS_REPAIR);
        borrower = new Borrower("B-1", "Jordan Lee", "jordan@example.com", 3);

        service.addItem(camera);
        service.addItem(brokenMic);
        service.registerBorrower(borrower);
    }

    @Test
    void getAvailableItemsExcludesUnavailableAndRepairItems() {
        List<EquipmentItem> available = service.getAvailableItems();

        assertEquals(1, available.size());
        assertEquals("EQ-1", available.get(0).getItemId());
    }

    @Test
    void searchItemsMatchesCaseInsensitiveNameOrCategory() {
        List<EquipmentItem> results = service.searchItems("canon");

        assertEquals(1, results.size());
        assertEquals("EQ-1", results.get(0).getItemId());
    }

    @Test
    void checkoutItemMarksItemUnavailableAndCreatesRecord() {
        LocalDate dueDate = LocalDate.now().plusDays(7);
        CheckoutRecord record = service.checkoutItem("EQ-1", "B-1", dueDate);

        assertNotNull(record);
        assertFalse(camera.isAvailable());
        assertTrue(service.getAvailableItems().isEmpty());
    }

    @Test
    void returnItemRestoresAvailabilityAndClosesRecord() {
        LocalDate dueDate = LocalDate.now().plusDays(7);
        CheckoutRecord record = service.checkoutItem("EQ-1", "B-1", dueDate);

        service.returnItem("EQ-1", LocalDate.now());

        assertTrue(camera.isAvailable());
        assertNotNull(record.getReturnDate());
    }

    @Test
    void checkoutItemBlocksNeedsRepairItem() {
        LocalDate dueDate = LocalDate.now().plusDays(7);

        assertThrows(IllegalStateException.class,
                () -> service.checkoutItem("EQ-2", "B-1", dueDate));
        assertTrue(brokenMic.isAvailable());
    }

    @Test
    void checkoutItemRejectsBorrowerAtMaxAllowedItems() {
        Borrower limitedBorrower = new Borrower("B-2", "Alex Rivera", "alex@example.com", 1);
        EquipmentItem secondCamera = new EquipmentItem(
                "EQ-3", "Sony FX3", "Cameras", ItemCondition.EXCELLENT);
        service.registerBorrower(limitedBorrower);
        service.addItem(secondCamera);

        LocalDate dueDate = LocalDate.now().plusDays(7);
        service.checkoutItem("EQ-1", "B-2", dueDate);

        assertThrows(IllegalStateException.class,
                () -> service.checkoutItem("EQ-3", "B-2", dueDate));
        assertTrue(secondCamera.isAvailable());
    }

    @Test
    void overdueRecordsAreDetectedAndBlockNewCheckouts() {
        LocalDate checkoutDate = LocalDate.of(2026, 11, 20);
        LocalDate dueDate = LocalDate.of(2026, 11, 25);
        LocalDate currentDate = LocalDate.of(2026, 12, 3);

        CheckoutRecord overdueRecord = service.checkoutItem("EQ-1", "B-1", checkoutDate, dueDate);;
        // If your checkoutItem uses LocalDate.now(), construct CheckoutRecord directly
        // and add it via a test helper or overridable clock/date parameter so dates are deterministic:
        EquipmentItem secondItem = new EquipmentItem(
                "EQ-3", "Aputure 120d", "Lighting", ItemCondition.GOOD);
        service.addItem(secondItem);

        List<CheckoutRecord> overdue = service.getOverdueRecords(currentDate);
        assertEquals(1, overdue.size());
        assertEquals(overdueRecord.getRecordId(), overdue.get(0).getRecordId());
        assertTrue(service.hasOverdueItems("B-1", currentDate));

        assertThrows(IllegalStateException.class,
                () -> service.checkoutItem("EQ-3", "B-1", currentDate.plusDays(5)));
    }
}
