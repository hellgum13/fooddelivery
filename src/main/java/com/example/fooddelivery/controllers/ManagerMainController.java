package com.example.fooddelivery.controllers;

import com.example.fooddelivery.models.MenuItem;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import com.example.fooddelivery.models.*;
import com.example.fooddelivery.services.AuthService;
import com.example.fooddelivery.services.DataService;
import com.example.fooddelivery.services.OrderService;
import com.example.fooddelivery.services.RestaurantService;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ManagerMainController {

    @FXML private TabPane managerTabPane;
    @FXML private Label welcomeLabel;

    // Вкладка заказов
    @FXML private TableView<Order> ordersTable;
    @FXML private TableColumn<Order, String> colOrderId;
    @FXML private TableColumn<Order, String> colCustomer;
    @FXML private TableColumn<Order, String> colStatus;
    @FXML private TableColumn<Order, Double> colTotal;
    @FXML private Button btnConfirm;
    @FXML private Button btnStartPrep;
    @FXML private Button btnMarkReady;

    // Вкладка меню
    @FXML private TableView<MenuItem> menuTable;
    @FXML private TableColumn<MenuItem, String> colMenuItemId;
    @FXML private TableColumn<MenuItem, String> colMenuItemName;
    @FXML private TableColumn<MenuItem, Double> colMenuItemPrice;
    @FXML private TableColumn<MenuItem, String> colMenuItemCategory;
    @FXML private TextField itemNameField;
    @FXML private TextField itemPriceField;
    @FXML private TextField itemCategoryField;
    @FXML private Button btnAddItem;
    @FXML private Button btnRemoveItem;

    // Вкладка аналитики
    @FXML private Label totalOrdersLabel;
    @FXML private Label avgOrderAmountLabel;
    @FXML private Label restaurantRatingLabel;
    @FXML private Label revenueLabel;

    private AuthService authService;
    private DataService dataService;
    private RestaurantService restaurantService;
    private OrderService orderService;
    private Manager manager;
    private Restaurant managedRestaurant;

    public void setServices(AuthService authService, DataService dataService,
                            RestaurantService restaurantService, OrderService orderService) {
        this.authService = authService;
        this.dataService = dataService;
        this.restaurantService = restaurantService;
        this.orderService = orderService;
        this.manager = (Manager) authService.getCurrentUser();

        // Защита от null
        this.managedRestaurant = restaurantService.getRestaurantById(manager.getRestaurantId());
        if (this.managedRestaurant == null) {
            String errorMsg = "Ошибка: ресторан с ID '" + manager.getRestaurantId() +
                    "' не найден. Доступные рестораны: " +
                    dataService.getRestaurants().stream()
                            .map(Restaurant::getId)
                            .collect(Collectors.joining(", "));
            throw new IllegalStateException(errorMsg);
        }

        initializeUI();
        loadOrders();
        loadMenu();
        loadAnalytics();
    }

    private void initializeUI() {
        // Приветствие
        welcomeLabel.setText("Добро пожаловать, " + manager.getName() + "! (" + managedRestaurant.getName() + ")");

        // Заказы
        colOrderId.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getId()));
        colCustomer.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getCustomer().getName()));
        colStatus.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getStatus().getDisplayName()));
        colTotal.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getTotalAmount()));

        // Цветной статус
        setupStatusColoring();

        // Управление статусами заказов
        setupOrderStatusBindings();

        // Меню
        colMenuItemId.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getId()));
        colMenuItemName.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getName()));
        colMenuItemPrice.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getPrice()));
        colMenuItemCategory.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getCategory()));
    }

    private void setupStatusColoring() {
        colStatus.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    getStyleClass().removeIf(s -> s.startsWith("status-"));
                } else {
                    setText(status);
                    getStyleClass().removeIf(s -> s.startsWith("status-")); // ← УДАЛЯЕМ ВСЕ СТАТУСНЫЕ КЛАССЫ

                    OrderStatus orderStatus = getOrderStatusByDisplayName(status);
                    if (orderStatus != null) {
                        switch (orderStatus) {
                            case PENDING -> getStyleClass().add("status-pending");
                            case CONFIRMED -> getStyleClass().add("status-confirmed");
                            case PREPARING -> getStyleClass().add("status-preparing");
                            case READY -> getStyleClass().add("status-ready");
                            case ASSIGNED -> getStyleClass().add("status-assigned");
                            case IN_DELIVERY -> getStyleClass().add("status-in-delivery");
                            case DELIVERED -> getStyleClass().add("status-delivered");
                            case CANCELLED -> getStyleClass().add("status-cancelled");
                        }
                    }
                }
            }
        });
    }

    private void setupOrderStatusBindings() {
        btnConfirm.disableProperty().bind(Bindings.createBooleanBinding(() -> {
            Order selected = ordersTable.getSelectionModel().getSelectedItem();
            return selected == null || selected.getStatus() != OrderStatus.PENDING;
        }, ordersTable.getSelectionModel().selectedItemProperty()));

        btnStartPrep.disableProperty().bind(Bindings.createBooleanBinding(() -> {
            Order selected = ordersTable.getSelectionModel().getSelectedItem();
            return selected == null || selected.getStatus() != OrderStatus.CONFIRMED;
        }, ordersTable.getSelectionModel().selectedItemProperty()));

        btnMarkReady.disableProperty().bind(Bindings.createBooleanBinding(() -> {
            Order selected = ordersTable.getSelectionModel().getSelectedItem();
            return selected == null || selected.getStatus() != OrderStatus.PREPARING;
        }, ordersTable.getSelectionModel().selectedItemProperty()));
    }

    private OrderStatus getOrderStatusByDisplayName(String displayName) {
        for (OrderStatus status : OrderStatus.values()) {
            if (status.getDisplayName().equals(displayName)) {
                return status;
            }
        }
        return null;
    }

    private void loadOrders() {
        List<Order> orders = orderService.getOrdersByRestaurant(managedRestaurant.getId());
        ordersTable.setItems(FXCollections.observableArrayList(orders));
    }

    private void loadMenu() {
        menuTable.setItems(FXCollections.observableArrayList(managedRestaurant.getMenu()));
    }

    private void loadAnalytics() {
        List<Order> orders = orderService.getOrdersByRestaurant(managedRestaurant.getId());
        long totalOrders = orders.size();
        double totalRevenue = orders.stream().mapToDouble(Order::getTotalAmount).sum();
        double avgOrderAmount = totalOrders > 0 ? totalRevenue / totalOrders : 0.0;
        double rating = managedRestaurant.getRating();

        // Базовая статистика
        totalOrdersLabel.setText("Всего заказов: " + totalOrders);
        avgOrderAmountLabel.setText("Средний чек: " + String.format("%.2f ₽", avgOrderAmount));
        restaurantRatingLabel.setText("Рейтинг ресторана: " + String.format("%.2f", rating) + "/5.0");
        revenueLabel.setText("Выручка: " + String.format("%.2f", totalRevenue) + " руб.");

        // Прогнозирование спроса (метод скользящего среднего)
        String demandForecast = calculateDemandForecast(orders);
        if (!demandForecast.isEmpty()) {
            revenueLabel.setText(revenueLabel.getText() + "\n" + demandForecast);
        }
    }

    private String calculateDemandForecast(List<Order> orders) {
        if (orders.size() < 3) {
            return "Недостаточно данных для прогнозирования спроса";
        }

        // Группируем заказы по дням
        Map<String, Long> ordersByDay = orders.stream()
                .collect(Collectors.groupingBy(
                        order -> order.getCreatedAt().toLocalDate().toString(),
                        Collectors.counting()
                ));

        // Берем последние 3 дня для прогноза
        List<Long> recentOrders = ordersByDay.values().stream()
                .skip(Math.max(0, ordersByDay.size() - 3))
                .collect(Collectors.toList());

        if (recentOrders.size() < 2) {
            return "Недостаточно данных для прогноза";
        }

        // Простое скользящее среднее
        double avgRecent = recentOrders.stream().mapToLong(Long::longValue).average().orElse(0.0);

        // Прогноз на завтра
        int forecast = (int) Math.round(avgRecent);

        return "🔮 Прогноз на завтра: ~" + forecast + " заказов";
    }

    @FXML
    private void handleConfirmOrder() {
        Order selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите заказ");
            return;
        }
        if (selected.getStatus() != OrderStatus.PENDING) {
            showAlert("Ошибка", "Можно подтвердить только заказ со статусом 'Ожидает подтверждения'");
            return;
        }

        try {
            orderService.updateOrderStatus(selected.getId(), OrderStatus.CONFIRMED);

            // Обновляем статус в объекте
            selected.setStatus(OrderStatus.CONFIRMED);

            // ОБНОВЛЯЕМ ТАБЛИЦУ
            ordersTable.refresh();

            showAlert("Успех", "Заказ #" + selected.getId() + " подтвержден!");
            loadAnalytics();
        } catch (Exception e) {
            showAlert("Ошибка", e.getMessage());
        }
    }

    @FXML
    private void handleStartPreparation() {
        Order selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите заказ");
            return;
        }
        if (selected.getStatus() != OrderStatus.CONFIRMED) {
            showAlert("Ошибка", "Можно начать приготовление только для подтверждённого заказа");
            return;
        }

        try {
            // ОБНОВЛЯЕМ СТАТУС ЧЕРЕЗ СЕРВИС
            orderService.updateOrderStatus(selected.getId(), OrderStatus.PREPARING);

            // ПРИНУДИТЕЛЬНО ОБНОВЛЯЕМ СТАТУС В ОБЪЕКТЕ
            selected.setStatus(OrderStatus.PREPARING);

            // ОБНОВЛЯЕМ ТАБЛИЦУ
            ordersTable.refresh();

            // ПЕРЕЗАГРУЖАЕМ ДАННЫЕ
            loadOrders();

            showAlert("Успех", "Приготовление заказа #" + selected.getId() + " начато!");
        } catch (Exception e) {
            showAlert("Ошибка", e.getMessage());
        }
    }

    @FXML
    private void handleMarkReady() {
        Order selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите заказ");
            return;
        }
        if (selected.getStatus() != OrderStatus.PREPARING) {
            showAlert("Ошибка", "Можно отметить как готовый только заказ в статусе 'Готовится'");
            return;
        }

        try {
            orderService.updateOrderStatus(selected.getId(), OrderStatus.READY);

            // Принудительно обновляем статус в объекте
            selected.setStatus(OrderStatus.READY);

            // Обновляем отображение таблицы
            ordersTable.refresh();

            showAlert("Успех", "Заказ #" + selected.getId() + " готов к выдаче!");
        } catch (Exception e) {
            showAlert("Ошибка", e.getMessage());
        }
    }

    @FXML
    private void handleAddMenuItem() {
        String name = itemNameField.getText().trim();
        String priceStr = itemPriceField.getText().trim();
        String category = itemCategoryField.getText().trim();

        if (name.isEmpty() || priceStr.isEmpty() || category.isEmpty()) {
            showAlert("Ошибка", "Заполните все поля");
            return;
        }

        try {
            double price = Double.parseDouble(priceStr);
            if (price <= 0) {
                showAlert("Ошибка", "Цена должна быть положительной");
                return;
            }

            String itemId = "M" + (managedRestaurant.getMenu().size() + 1);
            MenuItem newItem = new MenuItem(itemId, name, price, category, true);
            managedRestaurant.addMenuItem(newItem);

            // Сохраняем изменения
            dataService.saveData();

            loadMenu();
            itemNameField.clear();
            itemPriceField.clear();
            itemCategoryField.clear();
            showAlert("Успех", "Блюдо добавлено в меню!");

        } catch (NumberFormatException e) {
            showAlert("Ошибка", "Неверный формат цены");
        } catch (Exception e) {
            showAlert("Ошибка", e.getMessage());
        }
    }

    @FXML
    private void handleRemoveMenuItem() {
        MenuItem selected = menuTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите блюдо из меню");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение удаления");
        alert.setHeaderText(null);
        alert.setContentText("Вы действительно хотите удалить блюдо '" + selected.getName() + "' из меню?");

        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            managedRestaurant.removeMenuItem(selected);
            dataService.saveData();
            loadMenu();
            showAlert("Успех", "Блюдо удалено из меню!");
        }
    }

    @FXML
    private void handleLogout() {
        try {
            authService.logout();
            var loader = new FXMLLoader(getClass().getResource("/com/example/fooddelivery/views/login-view.fxml"));
            var root = loader.load();
            var controller = (LoginController) loader.getController();

            // ЭТА СТРОКА РЕШАЕТ ПРОБЛЕМУ:
            controller.setServices(authService, dataService, restaurantService, orderService);

            var stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.setScene(new Scene((Parent) root));
            stage.setTitle("Food Delivery — Вход");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRefresh() {
        loadOrders();
        loadMenu();
        loadAnalytics();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}