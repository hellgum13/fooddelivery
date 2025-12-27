package com.example.fooddelivery.controllers;

import com.example.fooddelivery.services.AuthService;
import com.example.fooddelivery.services.DataService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import com.example.fooddelivery.models.Customer;
import com.example.fooddelivery.models.Restaurant;
import com.example.fooddelivery.services.OrderService;
import com.example.fooddelivery.services.RestaurantService;

import java.util.List;
import java.util.stream.Collectors;

public class RestaurantListController {

    @FXML private TableView<Restaurant> restaurantsTable;
    @FXML private TableColumn<Restaurant, String> colId;
    @FXML private TableColumn<Restaurant, String> colName;
    @FXML private TableColumn<Restaurant, String> colAddress;
    @FXML private TableColumn<Restaurant, String> colCuisine;
    @FXML private TableColumn<Restaurant, Double> colRating; // Изменил тип на Double
    @FXML private TextField searchField;

    private RestaurantService restaurantService;
    private OrderService orderService;
    private Customer customer;
    private Restaurant selectedRestaurant;
    private AuthService authService;
    private DataService dataService;

    public void setServices(AuthService authService, DataService dataService,
                            RestaurantService restaurantService, OrderService orderService,
                            Customer customer) {
        this.authService = authService;
        this.dataService = dataService;
        this.restaurantService = restaurantService;
        this.orderService = orderService;
        this.customer = customer;

        // ИНИЦИАЛИЗИРУЕМ ТОЛЬКО ПОСЛЕ ПЕРЕДАЧИ СЕРВИСОВ!
        initializeUI();
        loadRestaurants();
    }

    private void initializeUI() {
        colId.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getId()));
        colName.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getName()));
        colAddress.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getAddress()));
        colCuisine.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getCuisineType()));
        colRating.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getRating()));

        restaurantsTable.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            selectedRestaurant = selected;
        });
    }

    private void loadRestaurants() {
        // Теперь restaurantService точно не null!
        List<Restaurant> restaurants = restaurantService.getAllRestaurants();
        restaurantsTable.setItems(FXCollections.observableArrayList(restaurants));
    }

    @FXML
    private void handleSearch() {
        String keyword = searchField.getText().trim().toLowerCase();
        if (keyword.isEmpty()) {
            loadRestaurants();
        } else {
            List<Restaurant> filtered = restaurantService.getAllRestaurants().stream()
                    .filter(r -> r.getName().toLowerCase().contains(keyword) ||
                            r.getMenu().stream().anyMatch(item ->
                                    item.getName().toLowerCase().contains(keyword)))
                    .collect(Collectors.toList());
            restaurantsTable.setItems(FXCollections.observableArrayList(filtered));
        }
    }

    @FXML
    private void handleCreateOrder() {
        if (selectedRestaurant == null) {
            showAlert("Ошибка", "Выберите ресторан");
            return;
        }

        // Открываем модальное окно создания заказа
        OrderCreationDialog dialog = new OrderCreationDialog(selectedRestaurant, customer, orderService);
        dialog.showAndWait();

        // После создания заказа обновляем список (если нужно)
        loadRestaurants();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}