package com.example.fooddelivery.controllers;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import com.example.fooddelivery.models.Order;
import com.example.fooddelivery.models.Restaurant;
import com.example.fooddelivery.models.OrderStatus;
import com.example.fooddelivery.services.OrderService;
import com.example.fooddelivery.services.RestaurantService;

import java.util.List;

public class ManagerOrdersController {

    @FXML private TableView<Order> tableViewOrders;
    @FXML private TableColumn<Order, String> colOrderId;
    @FXML private TableColumn<Order, String> colCustomer;
    @FXML private TableColumn<Order, String> colRestaurant;
    @FXML private TableColumn<Order, Double> colTotal;

    private OrderService orderService;
    private RestaurantService restaurantService;
    private Restaurant managerRestaurant;

    public void setServices(OrderService orderService, RestaurantService restaurantService, Restaurant managerRestaurant) {
        this.orderService = orderService;
        this.restaurantService = restaurantService;
        this.managerRestaurant = managerRestaurant;
        initializeUI();
        loadOrders();
    }

    private void initializeUI() {
        // Настройка колонок таблицы
        colOrderId.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getId()));
        colCustomer.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getCustomer().getName()));
        colRestaurant.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getRestaurant().getName()));
        colTotal.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getTotalAmount()));

        // Настройка колонки действий (кнопки)
        colTotal.setCellFactory(param -> new TableCell<Order, Double>() {
            private final Button confirmButton = new Button("Подтвердить");
            private final Button cancelButton = new Button("Отменить");

            {
                confirmButton.setOnAction(event -> {
                    Order order = getTableView().getItems().get(getIndex());
                    handleConfirmOrder(order);
                });
                cancelButton.setOnAction(event -> {
                    Order order = getTableView().getItems().get(getIndex());
                    handleCancelOrder(order);
                });
            }

            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Order order = getTableView().getItems().get(getIndex());
                    confirmButton.setDisable(order.getStatus() != OrderStatus.PENDING);
                    cancelButton.setDisable(order.getStatus() == OrderStatus.CANCELLED || order.getStatus() == OrderStatus.DELIVERED);
                    setGraphic(new HBox(5, confirmButton, cancelButton));
                }
            }
        });
    }

    private void loadOrders() {
        List<Order> orders = orderService.getOrdersByRestaurant(managerRestaurant.getId());
        tableViewOrders.setItems(FXCollections.observableArrayList(orders));
    }

    // Обработчики для кнопок в FXML (на случай, если таблица пуста)
    @FXML
    private void handleConfirmOrder() {
        Order selected = tableViewOrders.getSelectionModel().getSelectedItem();
        if (selected != null) {
            handleConfirmOrder(selected);
        } else {
            showAlert("Ошибка", "Выберите заказ для подтверждения");
        }
    }

    @FXML
    private void handleCancelOrder() {
        Order selected = tableViewOrders.getSelectionModel().getSelectedItem();
        if (selected != null) {
            handleCancelOrder(selected);
        } else {
            showAlert("Ошибка", "Выберите заказ для отмены");
        }
    }

    // Внутренние методы обработки
    private void handleConfirmOrder(Order order) {
        try {
            orderService.updateOrderStatus(order.getId(), OrderStatus.CONFIRMED);
            showAlert("Успех", "Заказ подтверждён!");
            loadOrders(); // Обновляем таблицу
        } catch (Exception e) {
            showAlert("Ошибка", e.getMessage());
        }
    }

    private void handleCancelOrder(Order order) {
        try {
            orderService.updateOrderStatus(order.getId(), OrderStatus.CANCELLED);
            showAlert("Успех", "Заказ отменён!");
            loadOrders(); // Обновляем таблицу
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