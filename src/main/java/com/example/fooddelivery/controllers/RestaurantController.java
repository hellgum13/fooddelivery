package com.example.fooddelivery.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import com.example.fooddelivery.models.*;
import com.example.fooddelivery.services.RestaurantService;

import java.util.List;
import java.util.stream.Collectors;

public class RestaurantController {

    @FXML private TableView<Restaurant> tableViewRestaurants;
    @FXML private TableColumn<Restaurant, String> colName;
    @FXML private TableColumn<Restaurant, String> colCuisine;
    @FXML private TableColumn<Restaurant, Double> colRating;

    @FXML private TableView<MenuItem> tableViewMenu;
    @FXML private TableColumn<MenuItem, String> colItemName;
    @FXML private TableColumn<MenuItem, String> colCategory;
    @FXML private TableColumn<MenuItem, Double> colPrice;

    @FXML private TextField searchField;

    private RestaurantService restaurantService;
    private ObservableList<Restaurant> restaurants;

    public void setServices(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @FXML
    private void initialize() {
        if (restaurantService == null) return;

        restaurants = FXCollections.observableArrayList();
        tableViewRestaurants.setItems(restaurants);

        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colCuisine.setCellValueFactory(new PropertyValueFactory<>("cuisineType"));
        colRating.setCellValueFactory(new PropertyValueFactory<>("rating"));

        colItemName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));

        tableViewRestaurants.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                tableViewMenu.setItems(FXCollections.observableArrayList(selected.getMenu()));
            }
        });

        loadRestaurants();
    }

    private void loadRestaurants() {
        if (restaurantService == null) return;
        restaurants.setAll(restaurantService.getAllRestaurants());
    }

    @FXML
    private void handleSearch() {
        if (restaurantService == null || searchField == null) return;
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadRestaurants();
        } else {
            List<Restaurant> foundRestaurants = restaurantService.getAllRestaurants().stream()
                    .filter(r -> r.getMenu().stream()
                            .anyMatch(item -> item.getName().toLowerCase().contains(keyword.toLowerCase())))
                    .collect(Collectors.toList());
            tableViewRestaurants.setItems(FXCollections.observableArrayList(foundRestaurants));
        }
    }
}