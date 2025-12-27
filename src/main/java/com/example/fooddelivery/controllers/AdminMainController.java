package com.example.fooddelivery.controllers;

import com.example.fooddelivery.models.MenuItem;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import com.example.fooddelivery.models.*;
import com.example.fooddelivery.services.AuthService;
import com.example.fooddelivery.services.DataService;
import com.example.fooddelivery.services.OrderService;
import com.example.fooddelivery.services.RestaurantService;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class AdminMainController {

    @FXML private TabPane adminTabPane;
    @FXML private Label welcomeLabel;

    // Вкладка пользователей
    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, String> colUserId;
    @FXML private TableColumn<User, String> colUserName;
    @FXML private TableColumn<User, String> colUserRole;
    @FXML private TableColumn<User, String> colUserLogin;
    @FXML private TextField managerNameField;
    @FXML private TextField managerLoginField;
    @FXML private TextField managerPasswordField;
    @FXML private TextField managerPhoneField;
    @FXML private TextField managerEmailField;
    @FXML private ComboBox<String> managerRestaurantCombo;
    @FXML private Button btnCreateManager;

    // Вкладка ресторанов
    @FXML private TableView<Restaurant> restaurantsTable;
    @FXML private TableColumn<Restaurant, String> colRestId;
    @FXML private TableColumn<Restaurant, String> colRestName;
    @FXML private TableColumn<Restaurant, String> colRestAddress;
    @FXML private TableColumn<Restaurant, String> colRestCuisine;
    @FXML private TextField restNameField;
    @FXML private TextField restAddressField;
    @FXML private TextField restCuisineField;
    @FXML private Button btnAddRestaurant;
    @FXML private Button btnRemoveRestaurant;

    // Вкладка аналитики
    @FXML private Label totalRevenueLabel;
    @FXML private Label totalOrdersLabel;
    @FXML private Label activeRestaurantsLabel;
    @FXML private Label forecastLabel;

    private AuthService authService;
    private DataService dataService;
    private RestaurantService restaurantService;
    private OrderService orderService;
    private Admin admin;

    public void setServices(AuthService authService, DataService dataService,
                            RestaurantService restaurantService, OrderService orderService) {
        this.authService = authService;
        this.dataService = dataService;
        this.restaurantService = restaurantService;
        this.orderService = orderService;
        this.admin = (Admin) authService.getCurrentUser();

        initializeUI();
        loadUsers();
        loadRestaurants();
        loadAnalytics();
    }

    private void initializeUI() {
        // Приветствие
        welcomeLabel.setText("Добро пожаловать, " + admin.getName() + "! (Администратор)");

        // Пользователи
        colUserId.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getId()));
        colUserName.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getName()));
        colUserRole.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getRole().toString()));
        colUserLogin.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getLogin()));

        // Рестораны
        colRestId.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getId()));
        colRestName.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getName()));
        colRestAddress.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getAddress()));
        colRestCuisine.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getCuisineType()));

        // Инициализация комбо-бокса ресторанов
        initializeRestaurantCombo();
    }

    private void initializeRestaurantCombo() {
        List<String> restaurantNames = restaurantService.getAllRestaurants().stream()
                .map(r -> r.getId() + " - " + r.getName())
                .collect(Collectors.toList());
        managerRestaurantCombo.setItems(FXCollections.observableArrayList(restaurantNames));
        if (!restaurantNames.isEmpty()) {
            managerRestaurantCombo.setValue(restaurantNames.get(0));
        }
    }

    private void loadUsers() {
        usersTable.setItems(FXCollections.observableArrayList(dataService.getUsers()));
    }

    private void loadRestaurants() {
        restaurantsTable.setItems(FXCollections.observableArrayList(restaurantService.getAllRestaurants()));
    }

    private void loadAnalytics() {
        List<Order> allOrders = orderService.getAllOrders();
        List<User> allUsers = dataService.getUsers();

        // Выручка за 30 дней
        LocalDate thirtyDaysAgo = LocalDate.now().minusDays(30);
        double revenue30Days = allOrders.stream()
                .filter(order -> order.getCreatedAt().toLocalDate().isAfter(thirtyDaysAgo))
                .mapToDouble(Order::getTotalAmount)
                .sum();

        // Активные рестораны (с заказами за 7 дней)
        LocalDate sevenDaysAgo = LocalDate.now().minusDays(7);
        Set<String> activeRestaurantIds = allOrders.stream()
                .filter(order -> order.getCreatedAt().toLocalDate().isAfter(sevenDaysAgo))
                .map(order -> order.getRestaurant().getId())
                .collect(Collectors.toSet());
        long activeRestaurants = activeRestaurantIds.size();

        // Всего пользователей (поскольку у нас нет даты регистрации)
        long totalUsers = allUsers.size();

        // Топ-3 ресторанов по выручке
        Map<String, Double> revenueByRestaurant = allOrders.stream()
                .collect(Collectors.groupingBy(
                        order -> order.getRestaurant().getName(),
                        Collectors.summingDouble(Order::getTotalAmount)
                ));
        String topRestaurants = revenueByRestaurant.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(3)
                .map(entry -> "• " + entry.getKey() + ": " + String.format("%.0f", entry.getValue()) + "₽")
                .collect(Collectors.joining("\n"));

        // Процент отменённых заказов
        long cancelledOrders = allOrders.stream()
                .filter(order -> order.getStatus() == OrderStatus.CANCELLED)
                .count();
        double cancellationRate = allOrders.isEmpty() ? 0 : (cancelledOrders * 100.0 / allOrders.size());

        // Общая статистика
        // Было:
        totalRevenueLabel.setText("Выручка (30 дней): " + String.format("%.0f", revenue30Days) + "₽");

// Стало (лучше):
        totalRevenueLabel.setText("Выручка (30 дней): " + String.format("%.0f ₽", revenue30Days));
        totalOrdersLabel.setText("Всего заказов: " + allOrders.size());
        activeRestaurantsLabel.setText("Активные рестораны (7 дней): " + activeRestaurants);
        forecastLabel.setText(
                "👥 Всего пользователей: " + totalUsers + "\n" +
                        "🚫 Отменено заказов: " + String.format("%.1f", cancellationRate) + "%\n" +
                        "🏆 Топ-3 ресторана по выручке:\n" + (topRestaurants.isEmpty() ? "Нет данных" : topRestaurants)
        );
    }

    @FXML
    private void handleCreateManager() {
        String name = managerNameField.getText().trim();
        String login = managerLoginField.getText().trim();
        String password = managerPasswordField.getText().trim();
        String phone = managerPhoneField.getText().trim();
        String email = managerEmailField.getText().trim();
        String restaurantSelection = managerRestaurantCombo.getValue();

        if (name.isEmpty() || login.isEmpty() || password.isEmpty() || phone.isEmpty() || email.isEmpty()) {
            showAlert("Ошибка", "Заполните все поля");
            return;
        }

        if (restaurantSelection == null) {
            showAlert("Ошибка", "Выберите ресторан для менеджера");
            return;
        }

        try {
            String restaurantId = restaurantSelection.split(" - ")[0];
            String managerId = "M" + (dataService.getUsers().size() + 1);

            Manager manager = new Manager(managerId, name, phone, email, login, password, restaurantId);
            dataService.addUser(manager);
            dataService.saveData();

            loadUsers();
            managerNameField.clear();
            managerLoginField.clear();
            managerPasswordField.clear();
            managerPhoneField.clear();
            managerEmailField.clear();

            showAlert("Успех", "Менеджер " + name + " создан и привязан к ресторану!");

        } catch (Exception e) {
            showAlert("Ошибка", e.getMessage());
        }
    }

    @FXML
    private void handleAddRestaurant() {
        String name = restNameField.getText().trim();
        String address = restAddressField.getText().trim();
        String cuisine = restCuisineField.getText().trim();

        if (name.isEmpty() || address.isEmpty() || cuisine.isEmpty()) {
            showAlert("Ошибка", "Заполните все поля");
            return;
        }

        try {
            String restId = "R" + (restaurantService.getAllRestaurants().size() + 100);
            Restaurant restaurant = new Restaurant(restId, name, address, cuisine,
                    java.time.LocalTime.MIDNIGHT, java.time.LocalTime.MAX);

            // Добавляем базовое блюдо в меню
            MenuItem defaultItem = new MenuItem("M1", "Базовое блюдо", 100.0, "Общее", true);
            restaurant.addMenuItem(defaultItem);

            restaurantService.addRestaurant(restaurant);
            // dataService.saveData(); ← Теперь сохраняется внутри restaurantService

            loadRestaurants();
            initializeRestaurantCombo();
            restNameField.clear();
            restAddressField.clear();
            restCuisineField.clear();

            showAlert("Успех", "Ресторан " + name + " добавлен!");

        } catch (Exception e) {
            showAlert("Ошибка", e.getMessage());
        }
    }

    @FXML
    private void handleRemoveRestaurant() {
        Restaurant selected = restaurantsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите ресторан для удаления");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение удаления");
        alert.setHeaderText(null);
        alert.setContentText("Вы действительно хотите удалить ресторан '" + selected.getName() + "'?");

        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                restaurantService.removeRestaurant(selected.getId());
                dataService.saveData();
                loadRestaurants();
                initializeRestaurantCombo();
                showAlert("Успех", "Ресторан удален!");
            } catch (Exception e) {
                showAlert("Ошибка", e.getMessage());
            }
        }
    }

    @FXML
    private void handleLogout() {
        try {
            authService.logout();
            var loader = new FXMLLoader(getClass().getResource("/com/example/fooddelivery/views/login-view.fxml"));
            var root = loader.load();
            var controller = (LoginController) loader.getController();

            // ЭТА СТРОКА РЕШАЕТ ПРОБЛЕМУ:
            controller.setServices(authService, dataService, restaurantService, orderService);

            var stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.setScene(new Scene((Parent) root));
            stage.setTitle("Food Delivery — Вход");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRefresh() {
        loadUsers();
        loadRestaurants();
        loadAnalytics();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}