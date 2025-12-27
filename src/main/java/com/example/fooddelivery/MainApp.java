package com.example.fooddelivery;

import com.example.fooddelivery.controllers.LoginController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import com.example.fooddelivery.models.UserRole;
import com.example.fooddelivery.services.*;

public class MainApp extends Application {

    private DataService dataService;
    private RestaurantService restaurantService;
    private OrderService orderService;
    private DeliveryService deliveryService;
    private AnalyticsService analyticsService;
    private AuthService authService;

    @Override
    public void start(Stage primaryStage) throws Exception {
        dataService = new DataService();

        authService = new AuthService(dataService);
        restaurantService = new RestaurantService(dataService); // ← Передаём dataService
        orderService = new OrderService(dataService, restaurantService);
        deliveryService = new DeliveryService(dataService);
        analyticsService = new AnalyticsService(dataService);

        showLoginView(primaryStage);
    }

    private void showLoginView(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/fooddelivery/views/login-view.fxml"));
        Parent root = loader.load();

        // ЯВНОЕ ПРИВЕДЕНИЕ ТИПА
        LoginController controller = (LoginController) loader.getController();

        // ОБЯЗАТЕЛЬНО передаем сервисы!
        controller.setServices(authService, dataService, restaurantService, orderService);

        Scene scene = new Scene(root, 420, 550);
        stage.setTitle("Food Delivery — Вход");
        stage.setScene(scene);
        stage.show();
    }

    // НОВЫЙ МЕТОД: показ интерфейса в зависимости от роли
    public void showMainView(Stage stage) throws Exception {
        UserRole role = authService.getCurrentUser().getRole();
        switch (role) {
            case CUSTOMER -> showCustomerView(stage);
            case COURIER -> showCourierView(stage);
            case MANAGER -> showManagerView(stage);
            case ADMIN -> showAdminView(stage);
            default -> throw new IllegalStateException("Неизвестная роль: " + role);
        }
    }

    private void showCustomerView(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/fooddelivery/views/customer-main-view.fxml"));
        Parent root = loader.load();
        com.example.fooddelivery.controllers.CustomerMainController controller = loader.getController();
        controller.setServices(authService, dataService, restaurantService, orderService);
        stage.setScene(new Scene(root, 2000, 1000));
        stage.setTitle("Food Delivery — Клиент");
    }

    private void showCourierView(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/fooddelivery/views/courier-main-view.fxml"));
        Parent root = loader.load();
        com.example.fooddelivery.controllers.CourierMainController controller = loader.getController();
        controller.setServices(authService, dataService, orderService);
        stage.setScene(new Scene(root, 1300, 800));
        stage.setTitle("Food Delivery — Курьер");
    }

    private void showManagerView(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/fooddelivery/views/manager-main-view.fxml"));
        Parent root = loader.load();
        com.example.fooddelivery.controllers.ManagerMainController controller = loader.getController();
        controller.setServices(authService, dataService, restaurantService, orderService);
        stage.setScene(new Scene(root, 1300, 800));
        stage.setTitle("Food Delivery — Менеджер");
    }

    private void showAdminView(Stage stage) throws Exception {
        // ИСПРАВЛЕНО: правильный FXML и контроллер
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/fooddelivery/views/admin-main-view.fxml"));
        Parent root = loader.load();
        com.example.fooddelivery.controllers.AdminMainController controller = loader.getController();
        controller.setServices(authService, dataService, restaurantService, orderService);
        stage.setScene(new Scene(root, 1300, 800));
        stage.setTitle("Food Delivery — Админ");
    }

    public static void main(String[] args) {
        launch(args);
    }
}