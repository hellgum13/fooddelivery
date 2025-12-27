package com.example.fooddelivery.controllers;

import com.example.fooddelivery.models.OrderStatus;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import com.example.fooddelivery.models.Customer;
import com.example.fooddelivery.models.Order;
import com.example.fooddelivery.models.Review;
import com.example.fooddelivery.services.OrderService;
import javafx.stage.Stage;

import java.util.List;

public class CustomerOrdersController {

    @FXML private TableView<Order> ordersTable;
    @FXML private TableColumn<Order, String> colOrderId;
    @FXML private TableColumn<Order, String> colRestaurant;
    @FXML private TableColumn<Order, String> colStatus;
    @FXML private TableColumn<Order, Double> colTotal;
    @FXML private TableColumn<Order, Void> colActions;
    @FXML private TextField reviewRating;
    @FXML private TextArea reviewComment;

    private OrderService orderService;
    private Customer customer;

    public void setServices(OrderService orderService, Customer customer) {
        this.orderService = orderService;
        this.customer = customer;
        initializeUI();
        loadOrders();
    }

    private void initializeUI() {
        colOrderId.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getId()));
        colRestaurant.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getRestaurant().getName()));
        colStatus.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getStatus().getDisplayName()));
        colTotal.setCellValueFactory(data ->
                new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getTotalAmount()));

        colActions.setCellFactory(param -> new TableCell<>() {
            private final Button reviewButton = new Button("Оставить отзыв");

            {
                reviewButton.setOnAction(event -> {
                    Order order = getTableView().getItems().get(getIndex());
                    handleSubmitReview(order);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Order order = getTableView().getItems().get(getIndex());
                    reviewButton.setDisable(order.getStatus() != OrderStatus.DELIVERED);
                    setGraphic(reviewButton);
                }
            }
        });
    }

    private void loadOrders() {
        List<Order> orders = orderService.getOrdersByCustomer(customer.getId());
        ordersTable.setItems(FXCollections.observableArrayList(orders));
    }

    @FXML
    private void handleSubmitReview() {
        Order selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            handleSubmitReview(selected);
        } else {
            showAlert("Ошибка", "Выберите заказ для отзыва");
        }
    }

    @FXML


    private void handleSubmitReview(Order order) {
        try {
            if (order.getStatus() != OrderStatus.DELIVERED) {
                throw new IllegalStateException("Можно оставить отзыв только на доставленный заказ");
            }

            int rating = Integer.parseInt(reviewRating.getText().trim());
            if (rating < 1 || rating > 5) throw new NumberFormatException();
            String comment = reviewComment != null ? reviewComment.getText() : "";

            orderService.addReviewToOrder(order.getId(), rating, comment);
            showAlert("Успех", "Отзыв добавлен!");

            // Обновляем таблицу
            loadOrders();
            reviewRating.clear();
            reviewComment.clear();

        } catch (NumberFormatException e) {
            showAlert("Ошибка", "Рейтинг должен быть числом от 1 до 5");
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