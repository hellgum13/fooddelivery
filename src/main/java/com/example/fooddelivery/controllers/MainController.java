package com.example.fooddelivery.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import com.example.fooddelivery.services.*;

import java.io.IOException;

public class MainController {

    @FXML private Button btnOrders;
    @FXML private Button btnRestaurants;
    @FXML private Button btnDelivery;
    @FXML private Button btnAnalytics;

    private DataService dataService;
    private OrderService orderService;
    private RestaurantService restaurantService;
    private DeliveryService deliveryService;
    private AnalyticsService analyticsService;

    public void setServices(DataService dataService, OrderService orderService,
                            RestaurantService restaurantService, DeliveryService deliveryService,
                            AnalyticsService analyticsService) {
        this.dataService = dataService;
        this.orderService = orderService;
        this.restaurantService = restaurantService;
        this.deliveryService = deliveryService;
        this.analyticsService = analyticsService;
    }

    // ✅ ПРАВИЛЬНЫЙ МЕТОД — без setController
    private void switchToScene(String fxmlFile) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/fooddelivery/views/" + fxmlFile));

        // 🔴 НЕ НУЖНО: loader.setController(...)

        Parent root = loader.load();

        // Получаем контроллер, созданный FXMLLoader'ом
        Object controller = loader.getController();

        // Передаём сервисы
        if (controller instanceof OrderController) {
            ((OrderController) controller).setServices(dataService, orderService, restaurantService);
        } else if (controller instanceof RestaurantController) {
            ((RestaurantController) controller).setServices(restaurantService);
        } else if (controller instanceof DeliveryController) {
            ((DeliveryController) controller).setServices(deliveryService, orderService, dataService);
        } else if (controller instanceof AnalyticsController) {
            ((AnalyticsController) controller).setServices(analyticsService, dataService);
        }

        Stage stage = (Stage) btnOrders.getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle(fxmlFile.replace("-view.fxml", "").replace("-", " "));
    }

    @FXML
    private void handleOrders() throws IOException {
        switchToScene("order-view.fxml");
    }

    @FXML
    private void handleRestaurants() throws IOException {
        switchToScene("restaurant-view.fxml");
    }

    @FXML
    private void handleDelivery() throws IOException {
        switchToScene("delivery-view.fxml");
    }

    @FXML
    private void handleAnalytics() throws IOException {
        switchToScene("analytics-view.fxml");
    }
}