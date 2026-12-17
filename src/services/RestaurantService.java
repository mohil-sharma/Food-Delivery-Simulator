package services;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import models.Restaurant;

public class RestaurantService {
    private final ConcurrentHashMap<String, Restaurant> restaurants = new ConcurrentHashMap<String, Restaurant>();
    private final NotificationService notificationService;

    public RestaurantService(NotificationService notificationService) {
        this.notificationService = notificationService;
        seedRestaurants();
    }

    private void seedRestaurants() {
        addRestaurant("R1", "Bombay Bites", "Indian", createMenu(
                "Paneer Tikka Roll", 149.0,
                "Butter Chicken Bowl", 259.0,
                "Masala Fries", 99.0));
        addRestaurant("R2", "Dragon Wok", "Chinese", createMenu(
                "Veg Hakka Noodles", 179.0,
                "Chilli Paneer", 199.0,
                "Schezwan Rice", 189.0));
        addRestaurant("R3", "Urban Crust", "Italian", createMenu(
                "Margherita Pizza", 249.0,
                "Pesto Pasta", 229.0,
                "Garlic Bread", 109.0));
    }

    private Map<String, Double> createMenu(Object... entries) {
        Map<String, Double> menu = new LinkedHashMap<String, Double>();
        for (int index = 0; index < entries.length; index += 2) {
            menu.put((String) entries[index], (Double) entries[index + 1]);
        }
        return menu;
    }

    public void addRestaurant(String id, String name, String cuisine, Map<String, Double> menu) {
        restaurants.put(id, new Restaurant(id, name, cuisine, menu));
        notificationService.notifyAsync("RestaurantService", "Restaurant available: " + name);
    }

    public List<Restaurant> getAllRestaurants() {
        return new ArrayList<Restaurant>(restaurants.values());
    }

    public Restaurant getRestaurant(String restaurantId) {
        return restaurants.get(restaurantId);
    }

    public ConcurrentHashMap<String, Restaurant> getRestaurants() {
        return restaurants;
    }
}
