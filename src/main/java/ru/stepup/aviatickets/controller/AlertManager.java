package ru.stepup.aviatickets.controller;

import javafx.scene.control.Alert;

import java.util.Objects;

public class AlertManager {
    private static final String CSS_FILE = "/css/alert.css";

    public static void showError(String title, String content) {
        showStyledAlert(Alert.AlertType.ERROR, title, content);
    }

    public static void showInformation(String title, String content) {
        showStyledAlert(Alert.AlertType.INFORMATION, title, content);
    }

    private static void showStyledAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        styleAlert(alert);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private static void styleAlert(Alert alert) {
        try {
            alert.getDialogPane().getStylesheets().add(Objects.requireNonNull(AlertManager.class.getResource(CSS_FILE)).toExternalForm());

            String styleClass = switch (alert.getAlertType()) {
                case ERROR -> "error";
                case INFORMATION -> "information";
                default -> "";
            };
            alert.getDialogPane().getStyleClass().add(styleClass);
        } catch (Exception e) {
            System.err.println("Ошибка применения стиля: " + e.getMessage());
        }
    }
}