package com.jadenreynolds;

import com.jadenreynolds.domain.Borrower;
import com.jadenreynolds.domain.CheckoutRecord;
import com.jadenreynolds.domain.EquipmentItem;
import com.jadenreynolds.domain.InventoryService;
import com.jadenreynolds.domain.ItemCondition;
import com.jadenreynolds.domain.SampleDataSeeder;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Controls the primary equipment inventory and checkout JavaFX view.
 */
public class PrimaryController {

    @FXML private TextField searchField;
    @FXML private ComboBox<String> conditionFilterBox;
    @FXML private CheckBox overdueOnlyCheckBox;

    @FXML private TableView<EquipmentItem> equipmentTable;
    @FXML private TableColumn<EquipmentItem, String> idCol;
    @FXML private TableColumn<EquipmentItem, String> nameCol;
    @FXML private TableColumn<EquipmentItem, String> categoryCol;
    @FXML private TableColumn<EquipmentItem, String> conditionCol;
    @FXML private TableColumn<EquipmentItem, String> statusCol;
    @FXML private TableColumn<EquipmentItem, String> dueBorrowerCol;

    @FXML private ComboBox<Borrower> borrowerComboBox;
    @FXML private Label borrowerStatusLabel;
    @FXML private DatePicker datePicker;
    @FXML private Label statusLabel;

    private final InventoryService service = new InventoryService();
    private final ObservableList<EquipmentItem> visibleItems = FXCollections.observableArrayList();

    /**
     * Initializes the controller, sample data, table configuration, and UI bindings.
     */
    @FXML
    public void initialize() {
        SampleDataSeeder.seed(service);

        conditionFilterBox.setItems(FXCollections.observableArrayList(
                "ALL",
                ItemCondition.EXCELLENT.name(),
                ItemCondition.GOOD.name(),
                ItemCondition.NEEDS_REPAIR.name()
        ));
        conditionFilterBox.setValue("ALL");

        datePicker.setValue(LocalDate.now().plusDays(7));

        configureTableColumns();
        equipmentTable.setItems(visibleItems);
        equipmentTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> updateStatusForSelection(newVal));

        configureBorrowerComboBox();
        refreshAll();
    }

    private void configureTableColumns() {
        idCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getItemId()));
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        categoryCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCategory()));
        conditionCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCondition().name()));

        statusCol.setCellValueFactory(data -> {
            EquipmentItem item = data.getValue();
            if (item.getCondition() == ItemCondition.NEEDS_REPAIR) {
                return new SimpleStringProperty("Needs Repair");
            }
            return new SimpleStringProperty(item.isAvailable() ? "Available" : "Checked Out");
        });

        dueBorrowerCol.setCellValueFactory(data -> {
            CheckoutRecord active = service.getActiveRecordForItem(data.getValue().getItemId());
            if (active == null) {
                return new SimpleStringProperty("-");
            }
            String overdueTag = active.isOverdue(LocalDate.now()) ? " [OVERDUE]" : "";
            return new SimpleStringProperty(
                    "due: " + active.getDueDate() + " / " + active.getBorrower().getFullName() + overdueTag);
        });
    }

    private void configureBorrowerComboBox() {
        StringConverter<Borrower> converter = new StringConverter<>() {
            /**
             * Converts a borrower into the text shown in the borrower controls.
             *
             * @param b the borrower to format
             * @return the formatted borrower description, or an empty string for {@code null}
             */
            @Override
            public String toString(Borrower b) {
                if (b == null) {
                    return "";
                }
                int active = service.getActiveCheckoutCount(b.getBorrowerId());
                return b.getBorrowerId() + ": " + b.getFullName() + " (" + active + "/" + b.getMaxAllowedItems() + ")";
            }

            /**
             * Converts text back into a borrower; borrower values are selected directly by the UI.
             *
             * @param string the text to convert
             * @return always {@code null}
             */
            @Override
            public Borrower fromString(String string) {
                return null;
            }
        };

        borrowerComboBox.setConverter(converter);
        borrowerComboBox.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Borrower b, boolean empty) {
                super.updateItem(b, empty);
                setText(empty || b == null ? null : converter.toString(b));
            }
        });
    }

    @FXML
    private void handleFilterChange() {
        refreshTable();
    }

    @FXML
    private void handleBorrowerSelected() {
        updateBorrowerStatusLabel();
    }

    @FXML
    private void handleCheckoutItem() {
        EquipmentItem selectedItem = equipmentTable.getSelectionModel().getSelectedItem();
        Borrower selectedBorrower = borrowerComboBox.getValue();
        LocalDate dueDate = datePicker.getValue();

        if (selectedItem == null) {
            setStatus("Please select an equipment item first.", true);
            return;
        }
        if (selectedBorrower == null) {
            setStatus("Please select a borrower first.", true);
            return;
        }
        if (dueDate == null) {
            setStatus("Please choose a due date.", true);
            return;
        }

        try {
            CheckoutRecord record = service.checkoutItem(
                    selectedItem.getItemId(), selectedBorrower.getBorrowerId(), dueDate);
            refreshAll();
            setStatus("Checked out '" + selectedItem.getName() + "' (" + selectedItem.getItemId()
                    + ") to " + selectedBorrower.getFullName() + " — Record " + record.getRecordId(), false);
        } catch (IllegalStateException | IllegalArgumentException ex) {
            setStatus("Cannot checkout '" + selectedItem.getName() + " (" + selectedItem.getItemId()
                    + ")' - " + ex.getMessage(), true);
        }
    }

    @FXML
    private void handleReturnItem() {
        EquipmentItem selectedItem = equipmentTable.getSelectionModel().getSelectedItem();
        LocalDate returnDate = datePicker.getValue() != null ? datePicker.getValue() : LocalDate.now();

        if (selectedItem == null) {
            setStatus("Please select a checked-out equipment item to return.", true);
            return;
        }

        try {
            service.returnItem(selectedItem.getItemId(), returnDate);
            refreshAll();
            setStatus("Returned '" + selectedItem.getName() + "' (" + selectedItem.getItemId()
                    + ") on " + returnDate + ".", false);
        } catch (IllegalStateException | IllegalArgumentException ex) {
            setStatus("Cannot return '" + selectedItem.getName() + " (" + selectedItem.getItemId()
                    + ")' - " + ex.getMessage(), true);
        }
    }

    @FXML
    private void handleAddEquipment() {
        Dialog<EquipmentItem> dialog = new Dialog<>();
        dialog.setTitle("Add Equipment");
        dialog.setHeaderText("Add a new EquipmentItem to inventory");

        ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        TextField idField = new TextField();
        idField.setPromptText("EQ-1008");
        TextField nameField = new TextField();
        nameField.setPromptText("Sony A7 IV");
        TextField categoryField = new TextField();
        categoryField.setPromptText("Camera");
        ComboBox<ItemCondition> condBox = new ComboBox<>(
                FXCollections.observableArrayList(ItemCondition.values()));
        condBox.setValue(ItemCondition.EXCELLENT);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        grid.addRow(0, new Label("Item ID:"), idField);
        grid.addRow(1, new Label("Name:"), nameField);
        grid.addRow(2, new Label("Category:"), categoryField);
        grid.addRow(3, new Label("Condition:"), condBox);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == addButtonType) {
                return new EquipmentItem(
                        idField.getText(), nameField.getText(), categoryField.getText(), condBox.getValue());
            }
            return null;
        });

        Optional<EquipmentItem> result = dialog.showAndWait();
        result.ifPresent(item -> {
            try {
                service.addItem(item);
                refreshTable();
                setStatus("Added item '" + item.getName() + "' (" + item.getItemId() + ").", false);
            } catch (IllegalArgumentException ex) {
                setStatus("Failed to add item: " + ex.getMessage(), true);
            }
        });
    }

    @FXML
    private void handleRegisterBorrower() {
        Dialog<Borrower> dialog = new Dialog<>();
        dialog.setTitle("Register Borrower");
        dialog.setHeaderText("Register a new Borrower");

        ButtonType regButtonType = new ButtonType("Register", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(regButtonType, ButtonType.CANCEL);

        TextField idField = new TextField();
        idField.setPromptText("B-5001");
        TextField nameField = new TextField();
        nameField.setPromptText("Jordan Taylor");
        TextField emailField = new TextField();
        emailField.setPromptText("jordan@example.com");
        TextField maxField = new TextField("3");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        grid.addRow(0, new Label("Borrower ID:"), idField);
        grid.addRow(1, new Label("Full Name:"), nameField);
        grid.addRow(2, new Label("Email:"), emailField);
        grid.addRow(3, new Label("Max Allowed Items:"), maxField);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == regButtonType) {
                int max = Integer.parseInt(maxField.getText().trim());
                return new Borrower(idField.getText(), nameField.getText(), emailField.getText(), max);
            }
            return null;
        });

        try {
            Optional<Borrower> result = dialog.showAndWait();
            result.ifPresent(b -> {
                service.registerBorrower(b);
                refreshBorrowers();
                borrowerComboBox.setValue(b);
                setStatus("Registered borrower '" + b.getFullName() + "' (" + b.getBorrowerId() + ").", false);
            });
        } catch (NumberFormatException ex) {
            setStatus("Max Allowed Items must be a valid whole number.", true);
        } catch (IllegalArgumentException ex) {
            setStatus("Failed to register borrower: " + ex.getMessage(), true);
        }
    }

    @FXML
    private void handleViewActiveRecords() {
        List<CheckoutRecord> active = service.getActiveRecords();
        StringBuilder sb = new StringBuilder();
        if (active.isEmpty()) {
            sb.append("No active checkout records.");
        } else {
            for (CheckoutRecord r : active) {
                boolean overdue = r.isOverdue(LocalDate.now());
                sb.append(r.getRecordId())
                        .append(" | Item: ").append(r.getItem().getItemId()).append(" (").append(r.getItem().getName()).append(")")
                        .append(" | Borrower: ").append(r.getBorrower().getFullName()).append(" (").append(r.getBorrower().getBorrowerId()).append(")")
                        .append(" | Due: ").append(r.getDueDate())
                        .append(overdue ? " [OVERDUE]" : "")
                        .append("\n");
            }
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Active Checkout Records");
        alert.setHeaderText("Active Checkouts (" + active.size() + ")");
        TextArea area = new TextArea(sb.toString());
        area.setEditable(false);
        area.setPrefSize(520, 220);
        alert.getDialogPane().setContent(area);
        alert.showAndWait();
    }

    private void refreshAll() {
        refreshTable();
        refreshBorrowers();
    }

    private void refreshTable() {
        String keyword = searchField.getText();
        String selectedCond = conditionFilterBox.getValue();
        boolean overdueOnly = overdueOnlyCheckBox.isSelected();
        LocalDate today = LocalDate.now();

        List<EquipmentItem> filtered = service.searchItems(keyword).stream()
                .filter(item -> selectedCond == null || "ALL".equals(selectedCond)
                        || item.getCondition().name().equals(selectedCond))
                .filter(item -> {
                    if (!overdueOnly) {
                        return true;
                    }
                    CheckoutRecord active = service.getActiveRecordForItem(item.getItemId());
                    return active != null && active.isOverdue(today);
                })
                .toList();

        visibleItems.setAll(filtered);
        equipmentTable.refresh();
    }

    private void refreshBorrowers() {
        Borrower current = borrowerComboBox.getValue();
        borrowerComboBox.setItems(FXCollections.observableArrayList(service.getBorrowers()));
        if (current != null) {
            borrowerComboBox.getItems().stream()
                    .filter(b -> b.getBorrowerId().equals(current.getBorrowerId()))
                    .findFirst()
                    .ifPresent(borrowerComboBox::setValue);
        } else if (!borrowerComboBox.getItems().isEmpty()) {
            borrowerComboBox.setValue(borrowerComboBox.getItems().get(0));
        }
        updateBorrowerStatusLabel();
    }

    private void updateBorrowerStatusLabel() {
        Borrower b = borrowerComboBox.getValue();
        if (b == null) {
            borrowerStatusLabel.setText("No borrower selected.");
            return;
        }
        int active = service.getActiveCheckoutCount(b.getBorrowerId());
        boolean overdue = service.hasOverdueItems(b.getBorrowerId(), LocalDate.now());
        boolean canBorrow = b.canBorrowMore(active) && !overdue;
        borrowerStatusLabel.setText(String.format(
                "canBorrowMore: %s (%d/%d active)%s",
                canBorrow ? "Yes" : "No",
                active,
                b.getMaxAllowedItems(),
                overdue ? " — Has Overdue!" : ""
        ));
    }

    private void updateStatusForSelection(EquipmentItem item) {
        if (item != null) {
            setStatus("Selected: " + item.getItemId() + " — " + item.getName()
                    + " (" + item.getCondition() + ")", false);
        }
    }

    private void setStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.setStyle(isError
                ? "-fx-text-fill: #fca5a5; -fx-font-weight: bold;"
                : "-fx-text-fill: #86efac;");
    }
}
