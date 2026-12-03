module com.jadenreynolds {
    requires javafx.controls;
    requires javafx.fxml;
    requires transitive javafx.graphics;

    opens com.jadenreynolds to javafx.fxml;
    exports com.jadenreynolds;
}
