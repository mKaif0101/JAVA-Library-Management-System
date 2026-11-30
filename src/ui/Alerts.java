package ui;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

// Small pop-up messages used by all screens
public class Alerts {

    public static void info(String text) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, text);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    public static void error(String text) {
        Alert alert = new Alert(Alert.AlertType.ERROR, text);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    // Asks Yes / No. Returns true if the user clicked Yes.
    public static boolean confirm(String text) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, text, ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        ButtonType answer = alert.showAndWait().orElse(ButtonType.NO);
        return answer == ButtonType.YES;
    }
}
