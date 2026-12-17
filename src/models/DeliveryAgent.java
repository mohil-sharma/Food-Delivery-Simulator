package models;

public class DeliveryAgent {
    private final String id;
    private final String name;
    private volatile boolean available = true;

    public DeliveryAgent(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String toString() {
        return name + (available ? " (Available)" : " (Busy)");
    }
}
