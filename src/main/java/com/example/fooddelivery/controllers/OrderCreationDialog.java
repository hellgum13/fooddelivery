package com.example.fooddelivery.controllers;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import com.example.fooddelivery.models.Customer;
import com.example.fooddelivery.models.MenuItem;
import com.example.fooddelivery.models.Order;
import com.example.fooddelivery.models.Restaurant;
import com.example.fooddelivery.services.OrderService;

import java.util.ArrayList;
import java.util.List;

public class OrderCreationDialog extends Dialog<Void> {
    private Restaurant restaurant;
    private Customer customer;
    private OrderService orderService;
    private TableView<MenuItem> menuTable;
    private ComboBox<Integer> quantityCombo;
    private TableView<OrderItemDisplay> orderItemsTable;
    private Label totalLabel;
    private List<OrderItemDisplay> currentOrderItems;

    public OrderCreationDialog(Restaurant restaurant, Customer customer, OrderService orderService) {
        this.restaurant = restaurant;
        this.customer = customer;
        this.orderService = orderService;
        this.currentOrderItems = new ArrayList<>();

        setTitle("Создание заказа - " + restaurant.getName());
        setHeaderText("Выберите блюда для заказа");

        ButtonType confirmButton = new ButtonType("Оплатить", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("Отмена", ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().addAll(confirmButton, cancelButton);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        // Меню ресторана
        menuTable = new TableView<>();
        menuTable.setPrefHeight(200);
        TableColumn<MenuItem, String> nameCol = new TableColumn<>("Блюдо");
        nameCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getName()));
        nameCol.setPrefWidth(200);

        TableColumn<MenuItem, Double> priceCol = new TableColumn<>("Цена");
        priceCol.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getPrice()));
        priceCol.setPrefWidth(80);

        menuTable.getColumns().addAll(nameCol, priceCol);
        menuTable.setItems(FXCollections.observableArrayList(restaurant.getMenu()));
        menuTable.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        // Количество
        quantityCombo = new ComboBox<>(FXCollections.observableArrayList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10));
        quantityCombo.setValue(1);

        // Кнопка "Добавить в заказ"
        Button addToOrderBtn = new Button("Добавить в заказ");
        addToOrderBtn.setOnAction(e -> addToOrder());

        // Текущий заказ
        orderItemsTable = new TableView<>();
        orderItemsTable.setPrefHeight(150);
        TableColumn<OrderItemDisplay, String> orderNameCol = new TableColumn<>("Блюдо");
        orderNameCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getItemName()));
        orderNameCol.setPrefWidth(200);

        TableColumn<OrderItemDisplay, Integer> orderQtyCol = new TableColumn<>("Кол-во");
        orderQtyCol.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getQuantity()));
        orderQtyCol.setPrefWidth(80);

        TableColumn<OrderItemDisplay, Double> orderPriceCol = new TableColumn<>("Сумма");
        orderPriceCol.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getTotalPrice()));
        orderPriceCol.setPrefWidth(80);

        orderItemsTable.getColumns().addAll(orderNameCol, orderQtyCol, orderPriceCol);

        // Итоговая сумма
        totalLabel = new Label("Итого: 0.00 руб.");
        totalLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        // Кнопка "Очистить заказ"
        Button clearOrderBtn = new Button("Очистить заказ");
        clearOrderBtn.setOnAction(e -> clearOrder());

        VBox leftPane = new VBox(10);
        leftPane.getChildren().addAll(new Label("Меню:"), menuTable, new Label("Количество:"), quantityCombo, addToOrderBtn);

        VBox rightPane = new VBox(10);
        rightPane.getChildren().addAll(new Label("Ваш заказ:"), orderItemsTable, totalLabel, clearOrderBtn);

        HBox mainBox = new HBox(20);
        mainBox.getChildren().addAll(leftPane, rightPane);
        getDialogPane().setContent(mainBox);

        // Обработка кнопки "Оплатить" — теперь корректно возвращает Void
        setResultConverter(dialogButton -> {
            if (dialogButton == confirmButton) {
                if (currentOrderItems.isEmpty()) {
                    showAlert("Ошибка", "Добавьте хотя бы одно блюдо в заказ");
                    return null; // ← Возвращаем null, так как тип Void
                }
                createOrder();
            }
            return null; // ← Всегда возвращаем null
        });
    }

    private void addToOrder() {
        MenuItem selected = menuTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите блюдо из меню");
            return;
        }
        int quantity = quantityCombo.getValue();

        // Проверяем, есть ли уже это блюдо в заказе
        boolean found = false;
        for (OrderItemDisplay item : currentOrderItems) {
            if (item.getMenuItem().getId().equals(selected.getId())) {
                item.setQuantity(item.getQuantity() + quantity);
                found = true;
                break;
            }
        }
        if (!found) {
            currentOrderItems.add(new OrderItemDisplay(selected, quantity));
        }

        updateOrderDisplay();
    }

    private void clearOrder() {
        currentOrderItems.clear();
        updateOrderDisplay();
    }

    private void updateOrderDisplay() {
        orderItemsTable.setItems(FXCollections.observableArrayList(currentOrderItems));
        double total = currentOrderItems.stream().mapToDouble(OrderItemDisplay::getTotalPrice).sum();
        totalLabel.setText(String.format("Итого: %.2f ₽", total));
    }

    private void createOrder() {
        try {
            // Создаем заказ
            Order order = orderService.createOrder(customer.getId(), restaurant.getId());

            // Добавляем все блюда
            for (OrderItemDisplay item : currentOrderItems) {
                orderService.addItemToOrder(order.getId(), item.getMenuItem().getId(), item.getQuantity());
            }

            showAlert("Успех", "Заказ #" + order.getId() + " успешно создан и оплачен!");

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

    // Вспомогательный класс для отображения заказа
    private static class OrderItemDisplay {
        private MenuItem menuItem;
        private int quantity;

        public OrderItemDisplay(MenuItem menuItem, int quantity) {
            this.menuItem = menuItem;
            this.quantity = quantity;
        }

        public MenuItem getMenuItem() { return menuItem; }
        public String getItemName() { return menuItem.getName(); }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
        public double getTotalPrice() { return menuItem.getPrice() * quantity; }
    }
}