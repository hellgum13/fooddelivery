package com.example.fooddelivery.controllers;

import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import com.example.fooddelivery.services.AnalyticsService;

public class ManagerAnalyticsController {

    @FXML private BarChart<String, Number> performanceChart;

    private AnalyticsService analyticsService;
    private String restaurantId;

    public void setServices(AnalyticsService analyticsService, String restaurantId) {
        this.analyticsService = analyticsService;
        this.restaurantId = restaurantId;
        initializeChart();
    }

    private void initializeChart() {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        performanceChart = new BarChart<>(xAxis, yAxis);
        performanceChart.setTitle("Аналитика ресторана");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Показатели");
        series.getData().add(new XYChart.Data<>("Рейтинг", 4.5));
        series.getData().add(new XYChart.Data<>("Заказы", 20));
        series.getData().add(new XYChart.Data<>("Выручка", 500.0));

        performanceChart.getData().add(series);
    }
}