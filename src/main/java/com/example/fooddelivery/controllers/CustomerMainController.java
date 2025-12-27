package com.example.fooddelivery.controllers;

import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import com.example.fooddelivery.models.Customer;
import com.example.fooddelivery.models.Order;
import com.example.fooddelivery.models.OrderStatus;
import com.example.fooddelivery.services.AuthService;
import com.example.fooddelivery.services.DataService;
import com.example.fooddelivery.services.OrderService;
import com.example.fooddelivery.services.RestaurantService;
import javafx.stage.Stage;

import java.util.stream.Collectors;

public class CustomerMainController {

    @FXML private TabPane mainTabPane; // ← ОБЯЗАТЕЛЬНО ДОЛЖНО БЫТЬ!
    @FXML private Label welcomeLabel;

    // Вкладка заказов
    @FXML private TableView<Order> ordersTable;
    @FXML private TableColumn<Order, String> colOrderId;
    @FXML private TableColumn<Order, String> colRestaurant;
    @FXML private TableColumn<Order, String> colStatus;
    @FXML private TableColumn<Order, Double> colTotal;
    @FXML private Button btnRefreshOrders;

    // Вкладка ресторанов
    @FXML private Tab restaurantsTab; // ← Добавь это поле

    private AuthService authService;
    private DataService dataService;
    private RestaurantService restaurantService;
    private OrderService orderService;
    private Customer customer;

    public void setServices(AuthService authService, DataService dataService,
                            RestaurantService restaurantService, OrderService orderService) {
        this.authService = authService;
        this.dataService = dataService;
        this.restaurantService = restaurantService;
        this.orderService = orderService;
        this.customer = (Customer) authService.getCurrentUser();

        initializeUI();
        loadOrders();
        loadRestaurantsTab(); // ← Вызываем загрузку вкладки
    }

    private void initializeUI() {
        welcomeLabel.setText("Добро пожаловать, " + customer.getName() + "!");

        // Заказы
        colOrderId.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getId()));
        colRestaurant.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getRestaurant().getName()));
        colStatus.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getStatus().getDisplayName()));
        colTotal.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getTotalAmount()));

        // Цветной статус
        colStatus.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    getStyleClass().removeIf(s -> s.startsWith("status-"));
                } else {
                    setText(status);
                    getStyleClass().removeIf(s -> s.startsWith("status-")); // ← УДАЛЯЕМ ВСЕ СТАТУСНЫЕ КЛАССЫ

                    OrderStatus orderStatus = getOrderStatusByDisplayName(status);
                    if (orderStatus != null) {
                        switch (orderStatus) {
                            case PENDING -> getStyleClass().add("status-pending");
                            case CONFIRMED -> getStyleClass().add("status-confirmed");
                            case PREPARING -> getStyleClass().add("status-preparing");
                            case READY -> getStyleClass().add("status-ready");
                            case ASSIGNED -> getStyleClass().add("status-assigned");
                            case IN_DELIVERY -> getStyleClass().add("status-in-delivery");
                            case DELIVERED -> getStyleClass().add("status-delivered");
                            case CANCELLED -> getStyleClass().add("status-cancelled");
                        }
                    }
                }
            }
        });

        // Кнопка обновления
        btnRefreshOrders.setOnAction(event -> loadOrders());
    }

    private OrderStatus getOrderStatusByDisplayName(String displayName) {
        for (OrderStatus status : OrderStatus.values()) {
            if (status.getDisplayName().equals(displayName)) {
                return status;
            }
        }
        return null;
    }

    private void loadOrders() {
        var orders = orderService.getOrdersByCustomer(customer.getId());
        ordersTable.setItems(FXCollections.observableArrayList(orders));
    }

    private void loadRestaurantsTab() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/fooddelivery/views/restaurant-list-view.fxml"));
            Parent restaurantListRoot = loader.load();

            RestaurantListController restaurantListController = loader.getController();

            // ПЕРЕДАЁМ СЕРВИСЫ!
            restaurantListController.setServices(authService, dataService, restaurantService, orderService, customer);

            // Добавляем в TabPane
            restaurantsTab.setContent(restaurantListRoot);

        } catch (Exception e) {
            System.err.println("Ошибка загрузки вкладки ресторанов: " + e.getMessage());
            e.printStackTrace();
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
}