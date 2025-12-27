package com.example.fooddelivery.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import com.example.fooddelivery.models.User;
import com.example.fooddelivery.services.AuthService;
import com.example.fooddelivery.services.DataService;
import javafx.stage.Stage;

public class RegisterController {

    @FXML private TextField nameField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextField loginField;
    @FXML private PasswordField passwordField;
    @FXML private TextField addressField;
    @FXML private ComboBox<String> roleCombo;
    @FXML private Label errorLabel;


    private AuthService authService;
    private DataService dataService;

    public void setServices(AuthService authService, DataService dataService) {
        this.authService = authService;
        this.dataService = dataService;
        initializeRoleCombo();
    }

    private void initializeRoleCombo() {
        roleCombo.getItems().addAll("CUSTOMER", "COURIER");
        roleCombo.setValue("CUSTOMER");
    }

    @FXML
    private void handleRegister() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String login = loginField.getText().trim();
        String password = passwordField.getText();
        String address = addressField.getText().trim();
        String role = roleCombo.getValue();

        if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || login.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Заполните все обязательные поля");
            return;
        }

        try {
            User newUser;
            switch (role) {
                case "CUSTOMER":
                    newUser = authService.registerCustomer(name, phone, email, login, password, address);
                    break;
                case "COURIER":
                    newUser = authService.registerCourier(name, phone, email, login, password, "Автомобиль");
                    break;
                default:
                    errorLabel.setText("Неизвестная роль");
                    return;
            }

            errorLabel.setText("Регистрация успешна!");
            // НЕ НУЖНО вызывать authService.login() — это сделано в LoginController
            goToLogin();

        } catch (Exception e) {
            errorLabel.setText(e.getMessage());
        }
    }

    private void goToLogin() {
        try {
            // Загружаем логин-окно
            var loader = new FXMLLoader(getClass().getResource("/com/example/fooddelivery/views/login-view.fxml"));
            var root = loader.load();
            var stage = (javafx.stage.Stage) nameField.getScene().getWindow();
            stage.setScene(new Scene((Parent) root));
            stage.setTitle("Food Delivery — Вход");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBack() {
        try {
            var loader = new FXMLLoader(getClass().getResource("/com/example/fooddelivery/views/login-view.fxml"));
            var root = loader.load();
            var stage = (Stage) nameField.getScene().getWindow();
            stage.setScene(new Scene((Parent) root));
            stage.setTitle("Food Delivery — Вход");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}