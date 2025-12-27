package com.example.fooddelivery.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import com.example.fooddelivery.models.Customer;
import com.example.fooddelivery.services.AnalyticsService;
import com.example.fooddelivery.services.DataService;

public class AnalyticsController {

    @FXML private BarChart<String, Number> chartPerformance;
    @FXML private TableView<Customer> tableHighSpenders;
    @FXML private TableColumn<Customer, String> colCustomerName;
    @FXML private TableColumn<Customer, Double> colSpent;
    @FXML private Label lblTopDish;

    private AnalyticsService analyticsService;
    private DataService dataService;

    public void setServices(AnalyticsService analyticsService, DataService dataService) {
        this.analyticsService = analyticsService;
        this.dataService = dataService;
    }

    @FXML
    private void initialize() {
        if (analyticsService == null || dataService == null) return;

        colCustomerName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colSpent.setCellValueFactory(new PropertyValueFactory<>("totalSpent"));

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        chartPerformance = new BarChart<>(xAxis, yAxis);
        chartPerformance.setTitle("Эффективность ресторанов");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        analyticsService.getRestaurantPerformanceScores().forEach((name, score) -> {
            series.getData().add(new XYChart.Data<>(name, score));
        });
        chartPerformance.getData().add(series);

        var clusters = analyticsService.clusterCustomersBySpending();
        ObservableList<Customer> highSpenders = FXCollections.observableArrayList(clusters.get("high"));
        tableHighSpenders.setItems(highSpenders);

        var topItems = analyticsService.getTopMenuItems(1);
        if (!topItems.isEmpty()) {
            lblTopDish.setText("Популярное блюдо: " + topItems.get(0).getName());
        } else {
            lblTopDish.setText("Нет данных");
        }
    }
}