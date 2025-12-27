package com.example.fooddelivery.utils;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class StyleUtils {

    // Цвета
    public static final Color PRIMARY_COLOR = Color.web("#4CAF50");
    public static final Color SECONDARY_COLOR = Color.web("#2196F3");
    public static final Color ERROR_COLOR = Color.web("#F44336");
    public static final Color SUCCESS_COLOR = Color.web("#8BC34A");

    // Применить стиль к кнопке
    public static void applyPrimaryStyle(Button button) {
        button.setStyle("-fx-background-color: " + PRIMARY_COLOR + "; -fx-text-fill: white;");
        button.setFont(Font.font("Arial", 12));
    }

    public static void applySuccessStyle(Button button) {
        button.setStyle("-fx-background-color: " + SUCCESS_COLOR + "; -fx-text-fill: white;");
    }

    public static void applyErrorStyle(Button button) {
        button.setStyle("-fx-background-color: " + ERROR_COLOR + "; -fx-text-fill: white;");
    }

    // Стиль для таблицы
    public static void applyTableStyle(TableView<?> tableView) {
        tableView.setStyle("-fx-background-color: #f5f5f5; -fx-border-color: #ddd;");
    }

    public static void applyColumnStyle(TableColumn<?, ?> column) {
        column.setStyle("-fx-alignment: CENTER;");
    }

    // Показать информационное сообщение
    public static void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Показать ошибку
    public static void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}