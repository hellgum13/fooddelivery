package com.example.fooddelivery.controllers;

import com.example.fooddelivery.services.RestaurantService;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import com.example.fooddelivery.models.Courier;
import com.example.fooddelivery.models.Order;
import com.example.fooddelivery.models.OrderStatus;
import com.example.fooddelivery.services.AuthService;
import com.example.fooddelivery.services.DataService;
import com.example.fooddelivery.services.OrderService;
import javafx.stage.Stage;

import java.util.stream.Collectors;

public class CourierMainController {

    @FXML private TabPane courierTabPane;
    @FXML private TableView<Order> availableOrdersTable;
    @FXML private TableColumn<Order, String> colOrderId;
    @FXML private TableColumn<Order, String> colCustomer;
    @FXML private TableColumn<Order, String> colRestaurant;
    @FXML private TableColumn<Order, String> colStatus;
    @FXML private TableColumn<Order, Double> colTotal;
    @FXML private Button btnTakeOrder;
    @FXML private Button btnStartDelivery;
    @FXML private Button btnCompleteDelivery;
    @FXML private Label welcomeLabel;

    private AuthService authService;
    private DataService dataService;
    private OrderService orderService;
    private Courier courier;
    private RestaurantService restaurantService;

    public void setServices(AuthService authService, DataService dataService, OrderService orderService) {
        this.authService = authService;
        this.dataService = dataService;
        this.orderService = orderService;
        this.courier = (Courier) authService.getCurrentUser();

        initializeUI();
        loadAvailableOrders();
    }

    private void initializeUI() {
        colOrderId.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getId()));
        colCustomer.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getCustomer().getName()));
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

        // Приветствие
        welcomeLabel.setText("Добро пожаловать, " + courier.getName() + "!");

        // Кнопки управления
        setupButtonBindings();
    }

    private void setupButtonBindings() {
        // Кнопка "Взять заказ" — доступна только для READY
        btnTakeOrder.disableProperty().bind(Bindings.createBooleanBinding(() -> {
            Order selected = availableOrdersTable.getSelectionModel().getSelectedItem();
            return selected == null || selected.getStatus() != OrderStatus.READY;
        }, availableOrdersTable.getSelectionModel().selectedItemProperty()));

        // Кнопка "Начать доставку" — доступна только для ASSIGNED
        btnStartDelivery.disableProperty().bind(Bindings.createBooleanBinding(() -> {
            Order selected = availableOrdersTable.getSelectionModel().getSelectedItem();
            return selected == null || selected.getStatus() != OrderStatus.ASSIGNED;
        }, availableOrdersTable.getSelectionModel().selectedItemProperty()));

        // Кнопка "Завершить доставку" — доступна только для IN_DELIVERY
        btnCompleteDelivery.disableProperty().bind(Bindings.createBooleanBinding(() -> {
            Order selected = availableOrdersTable.getSelectionModel().getSelectedItem();
            return selected == null || selected.getStatus() != OrderStatus.IN_DELIVERY;
        }, availableOrdersTable.getSelectionModel().selectedItemProperty()));
    }

    private OrderStatus getOrderStatusByDisplayName(String displayName) {
        for (OrderStatus status : OrderStatus.values()) {
            if (status.getDisplayName().equals(displayName)) {
                return status;
            }
        }
        return null;
    }

    private void loadAvailableOrders() {
        var orders = orderService.getAllOrders().stream()
                .filter(order ->
                        // Курьер видит заказы READY (готовые к выдаче)
                        order.getStatus() == OrderStatus.READY ||
                                // И свои заказы (ASSIGNED, IN_DELIVERY)
                                (order.getCourier() != null &&
                                        order.getCourier().getId().equals(courier.getId()))
                )
                .collect(Collectors.toList());
        availableOrdersTable.setItems(FXCollections.observableArrayList(orders));
    }

    @FXML
    private void handleLogout() {
        try {
            authService.logout();
            var loader = new FXMLLoader(getClass().getResource("/com/example/fooddelivery/views/login-view.fxml"));
            var root = loader.load();
            var controller = (LoginController) loader.getController();
            // ПЕРЕДАЁМ СЕРВИСЫ!
            controller.setServices(authService, dataService, restaurantService, orderService);
            var stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.setScene(new Scene((Parent) root));
            stage.setTitle("Food Delivery — Вход");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleTakeOrder() {
        Order selected = availableOrdersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите заказ");
            return;
        }
        if (selected.getStatus() != OrderStatus.READY) {
            showAlert("Ошибка", "Можно взять только заказ со статусом 'Готов к выдаче'");
            return;
        }

        try {


            // Обновляем статус в объекте
            selected.setStatus(OrderStatus.ASSIGNED);
            selected.setCourier(courier);

            // ОБНОВЛЯЕМ ТАБЛИЦУ
            availableOrdersTable.refresh();

            showAlert("Успех", "Заказ #" + selected.getId() + " назначен вам!");
            loadAvailableOrders();
        } catch (Exception e) {
            showAlert("Ошибка", e.getMessage());
        }
    }

    @FXML
    private void handleStartDelivery() {
        Order selected = availableOrdersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите заказ");
            return;
        }
        if (selected.getStatus() != OrderStatus.ASSIGNED) {
            showAlert("Ошибка", "Можно начать доставку только для заказа со статусом 'Назначен курьер'");
            return;
        }

        try {
            orderService.updateOrderStatus(selected.getId(), OrderStatus.IN_DELIVERY);
            showAlert("Успех", "Доставка заказа #" + selected.getId() + " начата!");
            loadAvailableOrders();
        } catch (Exception e) {
            showAlert("Ошибка", e.getMessage());
        }
    }

    @FXML
    private void handleCompleteDelivery() {
        Order selected = availableOrdersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите заказ");
            return;
        }
        if (selected.getStatus() != OrderStatus.IN_DELIVERY) {
            showAlert("Ошибка", "Можно завершить доставку только для заказа со статусом 'В доставке'");
            return;
        }

        try {
            orderService.updateOrderStatus(selected.getId(), OrderStatus.DELIVERED);
            showAlert("Успех", "Заказ #" + selected.getId() + " успешно доставлен!");
            loadAvailableOrders();
        } catch (Exception e) {
            showAlert("Ошибка", e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}