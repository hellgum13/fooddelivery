package com.example.fooddelivery.controllers;

import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import com.example.fooddelivery.models.Customer;
import com.example.fooddelivery.models.Order;
import com.example.fooddelivery.models.OrderStatus;
import com.example.fooddelivery.services.OrderService;

public class OrderListController {

    @FXML private TableView<Order> ordersTable;
    @FXML private TableColumn<Order, String> colOrderId;
    @FXML private TableColumn<Order, String> colRestaurant;
    @FXML private TableColumn<Order, String> colStatus;
    @FXML private TableColumn<Order, Double> colTotal;
    @FXML private Button btnLeaveReview;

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
        colRestaurant.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getRestaurant().getName()));
        colStatus.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getStatus().toString()));
        colTotal.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getTotalAmount()));

        // Правильный биндинг для кнопки "Оставить отзыв"
        btnLeaveReview.disableProperty().bind(Bindings.createBooleanBinding(() -> {
            Order selected = ordersTable.getSelectionModel().getSelectedItem();
            return selected == null || selected.getStatus() != OrderStatus.DELIVERED;
        }, ordersTable.getSelectionModel().selectedItemProperty()));

        colStatus.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    switch (status) {
                        case "PENDING" -> setStyle("-fx-text-fill: orange;");
                        case "CONFIRMED" -> setStyle("-fx-text-fill: blue;");
                        case "DELIVERED" -> setStyle("-fx-text-fill: green;");
                        case "CANCELLED" -> setStyle("-fx-text-fill: red;");
                        default -> setStyle("");
                    }
                }
            }
        });


    }

    private void loadOrders() {
        var orders = orderService.getOrdersByCustomer(customer.getId());
        ordersTable.setItems(FXCollections.observableArrayList(orders));
    }

    @FXML
    private void handleLeaveReview() {
        Order selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите заказ");
            return;
        }
        if (selected.getStatus() != OrderStatus.DELIVERED) {
            showAlert("Ошибка", "Можно оставить отзыв только на доставленный заказ");
            return;
        }

        // Показываем диалог для отзыва
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Оставить отзыв");
        dialog.setHeaderText("Оцените заказ #" + selected.getId());

        Label ratingLabel = new Label("Рейтинг (1-5):");
        Slider ratingSlider = new Slider(1, 5, 3);
        ratingSlider.setShowTickLabels(true);
        ratingSlider.setShowTickMarks(true);
        ratingSlider.setMajorTickUnit(1);
        ratingSlider.setMinorTickCount(0);
        ratingSlider.setSnapToTicks(true);

        Label commentLabel = new Label("Комментарий:");
        TextArea commentArea = new TextArea();
        commentArea.setPrefRowCount(4);

        VBox content = new VBox(10);
        content.getChildren().addAll(ratingLabel, ratingSlider, commentLabel, commentArea);
        dialog.getDialogPane().setContent(content);

        ButtonType submitButton = new ButtonType("Отправить", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("Отмена", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(submitButton, cancelButton);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == submitButton) {
                int rating = (int) ratingSlider.getValue();
                String comment = commentArea.getText().trim();
                try {
                    orderService.addReviewToOrder(selected.getId(), rating, comment);
                    showAlert("Успех", "Отзыв отправлен!");
                    loadOrders(); // Обновляем таблицу
                } catch (Exception e) {
                    showAlert("Ошибка", e.getMessage());
                }
            }
            return buttonType;
        });

        dialog.showAndWait();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}