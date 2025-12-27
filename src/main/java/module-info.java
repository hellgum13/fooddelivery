module FoodDeliverySystem {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;

    // Экспортируем пакеты контроллеров для JavaFX
    exports com.example.fooddelivery.controllers to javafx.fxml;

    // Открываем пакеты для рефлексии (обязательно!)
    opens com.example.fooddelivery to javafx.fxml, javafx.graphics;
    opens com.example.fooddelivery.controllers to javafx.fxml;
    opens com.example.fooddelivery.models to javafx.base;
    opens com.example.fooddelivery.services to javafx.base;
    opens com.example.fooddelivery.utils to javafx.base;
    opens com.example.fooddelivery.views to javafx.fxml;
}