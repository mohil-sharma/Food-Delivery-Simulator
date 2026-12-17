package models;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class Restaurant {
    private final String id;
    private final String name;
    private final String cuisine;
    private final Map<String, Double> menu;

    public Restaurant(String id, String name, String cuisine, Map<String, Double> menu) {
        this.id = id;
        this.name = name;
        this.cuisine = cuisine;
        this.menu = new LinkedHashMap<String, Double>(menu);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCuisine() {
        return cuisine;
    }

    public Map<String, Double> getMenu() {
        return Collections.unmodifiableMap(menu);
    }

    @Override
    public String toString() {
        return name + " - " + cuisine;
    }
}
