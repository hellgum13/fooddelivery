package com.example.fooddelivery.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import com.example.fooddelivery.models.User;
import com.example.fooddelivery.models.UserRole;
import com.example.fooddelivery.services.*;

import java.io.IOException;

public class LoginController {
    @FXML private TextField loginField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    // Поля для сервисов
    private AuthService authService;
    private DataService dataService;
    private RestaurantService restaurantService;
    private OrderService orderService;

    // УДАЛИ метод initialize() - он не нужен!

    // НОВЫЙ МЕТОД: получение сервисов из Application
    public void setServices(AuthService authService, DataService dataService,
                            RestaurantService restaurantService, OrderService orderService) {
        this.authService = authService;
        this.dataService = dataService;
        this.restaurantService = restaurantService;
        this.orderService = orderService;
    }

    @FXML
    private void handleLogin() {
        String login = loginField.getText().trim();
        String password = passwordField.getText();

        if (login.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Введите логин и пароль");
            return;
        }

        User user = authService.authenticate(login, password);
        if (user != null) {
            errorLabel.setText("");
            handleUserRole(user);
        } else {
            errorLabel.setText("Неверный логин или пароль");
        }
    }

    private void handleUserRole(User user) {
        try {
            Stage stage = (Stage) loginField.getScene().getWindow();
            switch (user.getRole()) {
                case CUSTOMER -> showCustomerView(stage);
                case COURIER -> showCourierView(stage);
                case MANAGER -> showManagerView(stage);
                case ADMIN -> showAdminView(stage);
                default -> errorLabel.setText("Неизвестная роль пользователя");
            }
        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText("Ошибка при загрузке интерфейса: " + e.getMessage());
        }
    }

    @FXML
    private void handleRegister() {
        try {
            var loader = new FXMLLoader(getClass().getResource("/com/example/fooddelivery/views/register-view.fxml"));
            var root = loader.load();
            var controller = (RegisterController) loader.getController();

            // Передаем ТЕ ЖЕ САМЫЕ сервисы!
            controller.setServices(authService, dataService);

            var stage = (Stage) loginField.getScene().getWindow();
            stage.setScene(new Scene((Parent) root));
            stage.setTitle("Food Delivery — Регистрация");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось открыть страницу регистрации");
        }
    }

    private void showCustomerView(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/fooddelivery/views/customer-main-view.fxml"));
        Parent root = loader.load();
        CustomerMainController controller = (CustomerMainController) loader.getController();
        controller.setServices(authService, dataService, restaurantService, orderService);
        stage.setScene(new Scene(root));
        stage.setTitle("Клиент — Food Delivery");
    }

    private void showCourierView(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/fooddelivery/views/courier-main-view.fxml"));
        Parent root = loader.load();
        CourierMainController controller = (CourierMainController) loader.getController();
        controller.setServices(authService, dataService, orderService);
        stage.setScene(new Scene(root));
        stage.setTitle("Курьер — Food Delivery");
    }

    private void showManagerView(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/fooddelivery/views/manager-main-view.fxml"));
        Parent root = loader.load();
        ManagerMainController controller = (ManagerMainController) loader.getController();
        controller.setServices(authService, dataService, restaurantService, orderService);
        stage.setScene(new Scene(root));
        stage.setTitle("Менеджер — Food Delivery");
    }

    private void showAdminView(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/fooddelivery/views/admin-main-view.fxml"));
        Parent root = loader.load();
        AdminMainController controller = (AdminMainController) loader.getController();
        controller.setServices(authService, dataService, restaurantService, orderService);
        stage.setScene(new Scene(root));
        stage.setTitle("Админ — Food Delivery");
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}