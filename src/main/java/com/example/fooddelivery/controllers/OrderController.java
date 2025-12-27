package com.example.fooddelivery.controllers;

import com.example.fooddelivery.models.MenuItem;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import com.example.fooddelivery.models.*;
import com.example.fooddelivery.services.*;

import java.util.List;

public class OrderController {

    @FXML private TableView<Order> tableViewOrders;
    @FXML private TableColumn<Order, String> colOrderId;
    @FXML private TableColumn<Order, String> colCustomer;
    @FXML private TableColumn<Order, String> colRestaurant;
    @FXML private TableColumn<Order, String> colStatus;
    @FXML private TableColumn<Order, Double> colTotal;

    @FXML private ComboBox<String> comboCustomers;
    @FXML private ComboBox<String> comboRestaurants;
    @FXML private ComboBox<String> comboMenuItems;
    @FXML private Spinner<Integer> spinnerQuantity;
    @FXML private Button btnCreateOrder;
    @FXML private Button btnAddItem;
    @FXML private Button btnConfirm;
    @FXML private TextField reviewRating;
    @FXML private TextArea reviewComment;
    @FXML private Button btnSubmitReview;

    private DataService dataService;
    private OrderService orderService;
    private RestaurantService restaurantService;
    private ObservableList<Order> orders;

    public void setServices(DataService dataService, OrderService orderService, RestaurantService restaurantService) {
        this.dataService = dataService;
        this.orderService = orderService;
        this.restaurantService = restaurantService;
    }

    @FXML
    private void initialize() {
        orders = FXCollections.observableArrayList();
        if (tableViewOrders != null) {
            tableViewOrders.setItems(orders);
        }

        setupColumns();
        setupSpinner();
    }

    private void setupColumns() {
        if (colOrderId != null) {
            colOrderId.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getId()));
        }
        if (colCustomer != null) {
            colCustomer.setCellValueFactory(data ->
                    new SimpleStringProperty(data.getValue().getCustomer().getName()));
        }
        if (colRestaurant != null) {
            colRestaurant.setCellValueFactory(data ->
                    new SimpleStringProperty(data.getValue().getRestaurant().getName()));
        }
        if (colStatus != null) {
            // ✅ ИСПРАВЛЕНО: преобразование OrderStatus в String
            colStatus.setCellValueFactory(data ->
                    new SimpleStringProperty(data.getValue().getStatus().getDisplayName()));
        }
        if (colTotal != null) {
            colTotal.setCellValueFactory(data ->
                    new SimpleObjectProperty<>(data.getValue().getTotalAmount()));
        }
    }

    private void setupSpinner() {
        if (spinnerQuantity != null) {
            SpinnerValueFactory<Integer> valueFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10, 1);
            spinnerQuantity.setValueFactory(valueFactory);
        }
    }

    private void loadCustomers() {
        if (comboCustomers == null || dataService == null) return;
        List<Customer> customers = dataService.getCustomers();
        ObservableList<String> customerNames = FXCollections.observableArrayList();
        for (Customer c : customers) {
            customerNames.add(c.getId() + " - " + c.getName());
        }
        comboCustomers.setItems(customerNames);
    }

    private void loadRestaurants() {
        if (comboRestaurants == null || restaurantService == null) return;
        List<Restaurant> restaurants = restaurantService.getAllRestaurants();
        ObservableList<String> restaurantNames = FXCollections.observableArrayList();
        for (Restaurant r : restaurants) {
            restaurantNames.add(r.getId() + " - " + r.getName());
        }
        comboRestaurants.setItems(restaurantNames);
        comboRestaurants.setOnAction(e -> loadMenuItems());
    }

    private void loadMenuItems() {
        if (comboRestaurants == null || comboMenuItems == null || restaurantService == null) return;
        String selected = comboRestaurants.getValue();
        if (selected == null) return;
        String id = selected.split(" - ")[0];
        List<MenuItem> items = restaurantService.getMenuByRestaurant(id);
        ObservableList<String> itemNames = FXCollections.observableArrayList();
        for (MenuItem item : items) {
            itemNames.add(item.getId() + " - " + item.getName());
        }
        comboMenuItems.setItems(itemNames);
    }

    private void loadOrders() {
        if (orders == null || dataService == null) return;
        orders.setAll(dataService.getOrders());
    }

    @FXML
    private void handleCreateOrder() {
        if (comboCustomers == null || comboRestaurants == null) return;
        String customerStr = comboCustomers.getValue();
        String restaurantStr = comboRestaurants.getValue();
        if (customerStr == null || restaurantStr == null) {
            showAlert("Ошибка", "Выберите клиента и ресторан");
            return;
        }
        String customerId = customerStr.split(" - ")[0];
        String restaurantId = restaurantStr.split(" - ")[0];
        try {
            orderService.createOrder(customerId, restaurantId);
            loadOrders();
            showAlert("Успех", "Заказ создан");
        } catch (Exception e) {
            showAlert("Ошибка", e.getMessage());
        }
    }

    @FXML
    private void handleAddItem() {
        if (tableViewOrders == null || comboMenuItems == null || spinnerQuantity == null) return;
        Order selected = tableViewOrders.getSelectionModel().getSelectedItem();
        String itemStr = comboMenuItems.getValue();
        if (selected == null || itemStr == null) {
            showAlert("Ошибка", "Выберите заказ и блюдо");
            return;
        }
        String itemId = itemStr.split(" - ")[0];
        int qty = spinnerQuantity.getValue();
        try {
            orderService.addItemToOrder(selected.getId(), itemId, qty);
            loadOrders();
            showAlert("Успех", "Позиция добавлена");
        } catch (Exception e) {
            showAlert("Ошибка", e.getMessage());
        }
    }

    @FXML
    private void handleConfirmOrder() {
        Order selected = tableViewOrders.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                orderService.updateOrderStatus(selected.getId(), OrderStatus.CONFIRMED);
                showAlert("Успех", "Заказ подтверждён!");
                loadOrders(); // Обновляем таблицу
            } catch (Exception e) {
                showAlert("Ошибка", e.getMessage());
            }
        } else {
            showAlert("Ошибка", "Выберите заказ для подтверждения");
        }
    }

    @FXML
    private void handleSubmitReview() {
        if (tableViewOrders == null) return;
        Order selected = tableViewOrders.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите заказ");
            return;
        }
        try {
            int rating = Integer.parseInt(reviewRating.getText().trim());
            if (rating < 1 || rating > 5) throw new NumberFormatException();
            String comment = reviewComment != null ? reviewComment.getText() : "";
            orderService.addReviewToOrder(selected.getId(), rating, comment);
            showAlert("Успех", "Отзыв добавлен");
        } catch (NumberFormatException e) {
            showAlert("Ошибка", "Рейтинг должен быть числом от 1 до 5");
        } catch (Exception e) {
            showAlert("Ошибка", "Нельзя оставить отзыв: " + e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Метод для обновления данных из MainController
    public void refreshData() {
        if (dataService == null || restaurantService == null) return;
        loadCustomers();
        loadRestaurants();
        loadOrders();
    }
}