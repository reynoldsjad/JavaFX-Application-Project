package com.jadenreynolds;

import java.io.IOException;
import javafx.fxml.FXML;

/**
 * Controls the secondary JavaFX view and navigation back to the primary view.
 */
public class SecondaryController {

    @FXML
    private void switchToPrimary() throws IOException {
        App.setRoot("primary");
    }
}