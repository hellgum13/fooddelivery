package com.example.fooddelivery.services;

import com.example.fooddelivery.models.*;
import java.io.*;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

public class DataService {
    private static final String DATA_DIR = "data/";
    private static final String USERS_FILE = DATA_DIR + "users.txt";
    private static final String RESTAURANTS_FILE = DATA_DIR + "restaurants.txt";
    private static final String MENU_FILE = DATA_DIR + "menu.txt";
    private static final String ORDERS_FILE = DATA_DIR + "orders.txt";

    LocalTime openTime = LocalTime.MIDNIGHT; // 00:00
    LocalTime closeTime = LocalTime.MAX;    // 23:59:59.999999999

    private List<User> users;
    private List<Restaurant> restaurants;
    private List<Order> orders;

    public DataService() {
        this.users = new ArrayList<>();
        this.restaurants = new ArrayList<>();
        this.orders = new ArrayList<>();

        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        loadFromTxtFiles();
        System.out.println("Загружено: " + users.size() + " пользователей, " +
                restaurants.size() + " ресторанов, " +
                orders.size() + " заказов");
    }

    private void loadFromTxtFiles() {
        loadUsers();
        loadRestaurants();
        loadMenu();
        loadOrders();
    }

    private void loadUsers() {
        users.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|");
                if (parts.length < 7) continue;

                String id = parts[0];
                String type = parts[1];
                String name = parts[2];
                String phone = parts[3];
                String email = parts[4];
                String login = parts[5];
                String password = parts[6]; // ← ОТКРЫТЫЙ ПАРОЛЬ
                String extra = parts.length > 7 ? parts[7] : "";

                switch (type) {
                    case "ADMIN" -> users.add(new Admin(id, name, phone, email, login, password));
                    case "CUSTOMER" -> {
                        if (extra.trim().isEmpty()) extra = "Адрес не указан";
                        users.add(new Customer(id, name, phone, email, login, password, extra));
                    }
                    case "COURIER" -> {
                        if (extra.trim().isEmpty()) extra = "Автомобиль";
                        users.add(new Courier(id, name, phone, email, login, password, extra));
                    }
                    case "MANAGER" -> {
                        if (extra.trim().isEmpty()) extra = "R001";
                        users.add(new Manager(id, name, phone, email, login, password, extra));
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Файлы данных не найдены, будут созданы при регистрации");
        }
    }



    // В DataService.java добавь:
    public void addUser(User user) {
        users.add(user);
    }


    private void loadRestaurants() {
        restaurants.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(RESTAURANTS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|");
                if (parts.length < 6) continue;

                String id = parts[0];
                String name = parts[1];
                String address = parts[2];
                String cuisine = parts[3];
                LocalTime openTime = LocalTime.parse(parts[4]);
                LocalTime closeTime = LocalTime.parse(parts[5]);

                restaurants.add(new Restaurant(id, name, address, cuisine, openTime, closeTime));
            }
        } catch (IOException e) {
            System.out.println("Файл restaurants.txt не найден");
        }
    }

    private void loadMenu() {
        try (BufferedReader reader = new BufferedReader(new FileReader(MENU_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|");
                if (parts.length < 6) continue;

                String restaurantId = parts[0];
                String type = parts[1];
                String id = parts[2];
                String name = parts[3];
                double price = Double.parseDouble(parts[4]);

                Restaurant restaurant = findRestaurantById(restaurantId);
                if (restaurant == null) continue;

                switch (type) {
                    case "MAIN_COURSE" -> {
                        int prepTime = Integer.parseInt(parts[5]);
                        String desc = parts.length > 6 ? parts[6] : "";
                        restaurant.addMenuItem(new MainCourse(id, name, price, "Основное", prepTime, desc));
                    }
                    case "APPETIZER" -> {
                        boolean isSpicy = Boolean.parseBoolean(parts[5]);
                        String desc = parts.length > 6 ? parts[6] : "";
                        restaurant.addMenuItem(new Appetizer(id, name, price, isSpicy, desc));
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Файл menu.txt не найден");
        }
    }

    private void loadOrders() {
        orders.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(ORDERS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|");
                if (parts.length < 6) continue;

                String id = parts[0];
                String customerId = parts[1];
                String restaurantId = parts[2];
                OrderStatus status = OrderStatus.valueOf(parts[3]);
                double total = Double.parseDouble(parts[4]); // ← СЧИТЫВАЕМ СУММУ
                String address = parts[5];

                Customer customer = (Customer) findUserById(customerId);
                Restaurant restaurant = findRestaurantById(restaurantId);
                if (customer != null && restaurant != null) {
                    // Создаем заказ с сохранённой суммой
                    Order order = new Order(id, customer, restaurant, status, total);
                    orders.add(order);
                    customer.addOrder(order);
                }
            }
        } catch (IOException e) {
            System.out.println("Файл orders.txt не найден");
        }
    }

    public void saveData() {
        saveUsers();
        saveRestaurants();
        saveMenu();
        saveOrders();
    }



    private void saveUsers() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(USERS_FILE))) {
            for (User user : users) {
                String line = user.getId() + "|" + user.getRole() + "|" + user.getName() + "|" +
                        user.getPhone() + "|" + user.getEmail() + "|" + user.getLogin() + "|" +
                        user.getPassword(); // ← ОТКРЫТЫЙ ПАРОЛЬ

                if (user instanceof Customer customer) {
                    line += "|" + customer.getAddress();
                } else if (user instanceof Courier courier) {
                    line += "|" + courier.getVehicleType();
                } else if (user instanceof Manager manager) {
                    line += "|" + manager.getRestaurantId();
                } else {
                    line += "|";
                }
                writer.println(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void saveRestaurants() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(RESTAURANTS_FILE))) {
            for (Restaurant r : restaurants) {
                writer.println(r.getId() + "|" + r.getName() + "|" + r.getAddress() + "|" +
                        r.getCuisineType() + "|" + r.getOpenTime() + "|" + r.getCloseTime());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void saveMenu() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(MENU_FILE))) {
            for (Restaurant r : restaurants) {
                for (MenuItem item : r.getMenu()) {
                    if (item instanceof MainCourse mc) {
                        writer.println(r.getId() + "|MAIN_COURSE|" + item.getId() + "|" + item.getName() + "|" +
                                item.getPrice() + "|" + mc.getPreparationTime() + "|" + mc.getDescription());
                    } else if (item instanceof Appetizer app) {
                        writer.println(r.getId() + "|APPETIZER|" + item.getId() + "|" + item.getName() + "|" +
                                item.getPrice() + "|" + app.isSpicy() + "|" + app.getDescription());
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void saveOrders() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(ORDERS_FILE))) {
            for (Order order : orders) {
                writer.println(order.getId() + "|" +
                        order.getCustomer().getId() + "|" +
                        order.getRestaurant().getId() + "|" +
                        order.getStatus().name() + "|" +
                        order.getTotalAmount() + "|" + // ← ИСПОЛЬЗУЕМ getTotalAmount()
                        order.getCustomer().getAddress());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // =============== ПУБЛИЧНЫЕ МЕТОДЫ ===============

    public List<User> getUsers() {
        return new ArrayList<>(users);
    }

    public boolean loginExists(String login) {
        return users.stream().anyMatch(u -> u.getLogin().equals(login));
    }

    public User authenticate(String login, String password) {
        return users.stream()
                .filter(u -> u.getLogin().equals(login) && u.getPassword().equals(password)) // ← БЕЗ ХЕША
                .findFirst()
                .orElse(null);
    }

    public User registerCustomer(String name, String phone, String email, String login, String password, String address) {
        if (loginExists(login)) {
            throw new IllegalArgumentException("Логин уже занят");
        }
        String id = "C" + (getCustomers().size() + 1);
        Customer customer = new Customer(id, name, phone, email, login, password, address); // ← БЕЗ ХЕША
        users.add(customer);
        saveData();
        return customer;
    }

    public User registerCourier(String name, String phone, String email, String login, String password, String vehicleType) {
        if (loginExists(login)) {
            throw new IllegalArgumentException("Логин уже занят");
        }
        String id = "K" + (getCouriers().size() + 1);
        Courier courier = new Courier(id, name, phone, email, login, password, vehicleType); // ← БЕЗ ХЕША
        users.add(courier);
        saveData();
        return courier;
    }

    // ... остальные методы без изменений ...

    public List<Customer> getCustomers() {
        return users.stream()
                .filter(u -> u.getRole() == UserRole.CUSTOMER)
                .map(u -> (Customer) u)
                .collect(Collectors.toList());
    }

    public List<Courier> getCouriers() {
        return users.stream()
                .filter(u -> u.getRole() == UserRole.COURIER)
                .map(u -> (Courier) u)
                .collect(Collectors.toList());
    }

    public List<Manager> getManagers() {
        return users.stream()
                .filter(u -> u.getRole() == UserRole.MANAGER)
                .map(u -> (Manager) u)
                .collect(Collectors.toList());
    }

    public Customer findCustomerById(String id) {
        return getCustomers().stream().filter(c -> c.getId().equals(id)).findFirst().orElse(null);
    }

    public Courier findCourierById(String id) {
        return getCouriers().stream().filter(k -> k.getId().equals(id)).findFirst().orElse(null);
    }

    public Manager findManagerById(String id) {
        return getManagers().stream().filter(m -> m.getId().equals(id)).findFirst().orElse(null);
    }

    public User findUserById(String id) {
        return users.stream().filter(u -> u.getId().equals(id)).findFirst().orElse(null);
    }

    public List<Restaurant> getRestaurants() {
        return new ArrayList<>(restaurants);
    }

    public Restaurant findRestaurantById(String id) {
        return restaurants.stream().filter(r -> r.getId().equals(id)).findFirst().orElse(null);
    }

    public void addRestaurant(Restaurant restaurant) {
        restaurants.add(restaurant);
        saveRestaurants();
    }

    public List<Order> getOrders() {
        return new ArrayList<>(orders);
    }

    public Order findOrderById(String id) {
        return orders.stream().filter(o -> o.getId().equals(id)).findFirst().orElse(null);
    }

    public void addOrder(Order order) {
        orders.add(order);
        saveData();
    }
}