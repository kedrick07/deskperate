package io.github.kedrick07.deskperate.ui;

import javafx.scene.control.Alert;

/** Shared user-facing error dialog for recoverable application failures. */
public final class UiAlerts {

    private UiAlerts() {
    }

    public static void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
