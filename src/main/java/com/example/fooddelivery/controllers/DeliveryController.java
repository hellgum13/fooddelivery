package com.example.fooddelivery.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import com.example.fooddelivery.models.*;
import com.example.fooddelivery.services.*;

public class DeliveryController {

    @FXML private TableView<Delivery> tableViewDeliveries;
    @FXML private TableColumn<Delivery, String> colDeliveryId;
    @FXML private TableColumn<Delivery, String> colOrder;
    @FXML private TableColumn<Delivery, String> colCourier;
    @FXML private TableColumn<Delivery, String> colStatus;

    @FXML private ComboBox<String> comboOrders;
    @FXML private ComboBox<String> comboCouriers;
    @FXML private Spinner<Double> spinnerDistance;
    @FXML private Button btnAssign;
    @FXML private Button btnPickUp;
    @FXML private Button btnDeliver;

    private DeliveryService deliveryService;
    private OrderService orderService;
    private DataService dataService;
    private ObservableList<Delivery> deliveries;

    public void setServices(DeliveryService deliveryService, OrderService orderService, DataService dataService) {
        this.deliveryService = deliveryService;
        this.orderService = orderService;
        this.dataService = dataService;
    }

    @FXML
    private void initialize() {
        if (dataService == null) return;

        deliveries = FXCollections.observableArrayList();
        tableViewDeliveries.setItems(deliveries);

        colDeliveryId.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getId()));
        colOrder.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getOrder().getId()));
        colCourier.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getCourier().getName()));
        colStatus.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getStatus()));

        spinnerDistance = new Spinner<>(0.1, 50.0, 5.0, 0.5);

        refreshDeliveries();
        loadOrders();
        loadCouriers();
    }

    private void loadOrders() {
        if (dataService == null || comboOrders == null) return;
        ObservableList<String> orderIds = FXCollections.observableArrayList();
        dataService.getOrders().stream()
                .filter(o -> "confirmed".equals(o.getStatus()))
                .forEach(o -> orderIds.add(o.getId()));
        comboOrders.setItems(orderIds);
    }

    private void loadCouriers() {
        if (dataService == null || comboCouriers == null) return;
        ObservableList<String> courierIds = FXCollections.observableArrayList();
        dataService.getCouriers().stream()
                .filter(Courier::isAvailable)
                .forEach(k -> courierIds.add(k.getId() + " - " + k.getName()));
        comboCouriers.setItems(courierIds);
    }

    private void refreshDeliveries() {
        if (dataService == null || deliveries == null) return;
        deliveries.setAll(dataService.getOrders().stream()
                .map(Order::getDelivery)
                .filter(d -> d != null)
                .toList());
    }

    @FXML
    private void handleAssign() {
        if (comboOrders == null || comboCouriers == null || spinnerDistance == null) return;
        String orderId = comboOrders.getValue();
        String courierStr = comboCouriers.getValue();
        if (orderId == null || courierStr == null) {
            showAlert("Ошибка", "Выберите заказ и курьера");
            return;
        }
        String courierId = courierStr.split(" - ")[0];
        double distance = spinnerDistance.getValue();
        try {
            deliveryService.assignDelivery(orderId, courierId, distance);
            refreshDeliveries();
            loadCouriers();
            showAlert("Успех", "Доставка назначена");
        } catch (Exception e) {
            showAlert("Ошибка", e.getMessage());
        }
    }

    @FXML
    private void handlePickUp() {
        Delivery selected = tableViewDeliveries.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите доставку");
            return;
        }
        try {
            deliveryService.markPickedUp(selected.getId());
            refreshDeliveries();
            showAlert("Успех", "Товар забран");
        } catch (Exception e) {
            showAlert("Ошибка", e.getMessage());
        }
    }

    @FXML
    private void handleDeliver() {
        Delivery selected = tableViewDeliveries.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите доставку");
            return;
        }
        try {
            deliveryService.markDelivered(selected.getId());
            refreshDeliveries();
            loadCouriers();
            showAlert("Успех", "Доставка завершена");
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