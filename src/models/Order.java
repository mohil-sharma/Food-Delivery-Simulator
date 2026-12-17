package models;

public class Order {
    private final String id;
    private final String username;
    private final String restaurantId;
    private final String restaurantName;
    private final String itemName;
    private final int quantity;
    private final double totalAmount;
    private volatile OrderStatus status;
    private volatile PaymentStatus paymentStatus;
    private volatile String deliveryAgentName;
    private volatile String lastUpdatedMessage;

    public Order(String id, String username, String restaurantId, String restaurantName,
            String itemName, int quantity, double totalAmount) {
        this.id = id;
        this.username = username;
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.itemName = itemName;
        this.quantity = quantity;
        this.totalAmount = totalAmount;
        this.status = OrderStatus.PAYMENT_PENDING;
        this.paymentStatus = PaymentStatus.PENDING;
        this.lastUpdatedMessage = "Awaiting payment";
    }

    public String getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getRestaurantId() {
        return restaurantId;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public String getItemName() {
        return itemName;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public synchronized void updateStatus(OrderStatus status, String message) {
        this.status = status;
        this.lastUpdatedMessage = message;
    }

    public synchronized void updatePayment(PaymentStatus paymentStatus, String message) {
        this.paymentStatus = paymentStatus;
        this.lastUpdatedMessage = message;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public String getDeliveryAgentName() {
        return deliveryAgentName;
    }

    public void setDeliveryAgentName(String deliveryAgentName) {
        this.deliveryAgentName = deliveryAgentName;
    }

    public String getLastUpdatedMessage() {
        return lastUpdatedMessage;
    }

    @Override
    public String toString() {
        return id + " | " + itemName + " x" + quantity + " | " + status
                + " | Payment: " + paymentStatus
                + (deliveryAgentName == null ? "" : " | Rider: " + deliveryAgentName);
    }
}
