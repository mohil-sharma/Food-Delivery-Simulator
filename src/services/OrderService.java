package services;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import models.DeliveryAgent;
import models.Order;
import models.OrderStatus;
import models.PaymentStatus;
import models.Restaurant;
import util.Constants;
import util.ThreadManager;

public class OrderService {
    private final ConcurrentHashMap<String, Order> orders = new ConcurrentHashMap<String, Order>();
    private final RestaurantService restaurantService;
    private final PaymentService paymentService;
    private final DeliveryService deliveryService;
    private final NotificationService notificationService;

    public OrderService(RestaurantService restaurantService, PaymentService paymentService,
            DeliveryService deliveryService, NotificationService notificationService) {
        this.restaurantService = restaurantService;
        this.paymentService = paymentService;
        this.deliveryService = deliveryService;
        this.notificationService = notificationService;
    }

    public Order placeOrder(String username, String restaurantId, String itemName, int quantity) {
        Restaurant restaurant = restaurantService.getRestaurant(restaurantId);
        if (restaurant == null) {
            throw new IllegalArgumentException("Restaurant not found");
        }

        Double price = restaurant.getMenu().get(itemName);
        if (price == null) {
            throw new IllegalArgumentException("Menu item not found");
        }

        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Order order = new Order(orderId, username, restaurantId, restaurant.getName(), itemName,
                quantity, price.doubleValue() * quantity);
        orders.put(orderId, order);
        notificationService.notifyAsync("OrderService",
                "Order created: " + orderId + " for " + username + " at " + restaurant.getName());

        ThreadManager.startWorker("OrderLifecycle-" + orderId, new Runnable() {
            @Override
            public void run() {
                runOrderLifecycle(order);
            }
        });

        return order;
    }

    private void runOrderLifecycle(final Order order) {
        final CountDownLatch paymentLatch = new CountDownLatch(1);
        final AtomicBoolean paymentSuccessful = new AtomicBoolean(false);

        paymentService.processPayment(order, new PaymentService.PaymentCallback() {
            @Override
            public void onResult(boolean success) {
                paymentSuccessful.set(success);
                paymentLatch.countDown();
            }
        });

        try {
            paymentLatch.await();
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            notificationService.notifyAsync("OrderService",
                    "Order lifecycle interrupted for " + order.getId());
            return;
        }

        if (!paymentSuccessful.get()) {
            order.updatePayment(PaymentStatus.FAILED, "Payment failed");
            order.updateStatus(OrderStatus.PAYMENT_FAILED, "Payment failed");
            notificationService.notifyAsync("OrderService",
                    "Order " + order.getId() + " stopped because payment failed");
            return;
        }

        order.updatePayment(PaymentStatus.SUCCESS, "Payment successful");
        transition(order, OrderStatus.PLACED, "Order confirmed and sent to restaurant");
        ThreadManager.sleepRandom(Constants.PREPARATION_DELAY_MS_MIN, Constants.PREPARATION_DELAY_MS_MAX);
        transition(order, OrderStatus.PREPARING, "Kitchen is preparing your food");
        ThreadManager.sleepRandom(Constants.PREPARATION_DELAY_MS_MIN, Constants.PREPARATION_DELAY_MS_MAX);
        DeliveryAgent agent = deliveryService.assignAgent(order);
        transition(order, OrderStatus.OUT_FOR_DELIVERY,
                "Order picked up by " + agent.getName() + " and is out for delivery");
        deliveryService.simulateDelivery(order, agent);
        transition(order, OrderStatus.DELIVERED, "Order delivered successfully");
    }

    private void transition(Order order, OrderStatus status, String message) {
        order.updateStatus(status, message);
        notificationService.notifyAsync("OrderService",
                "Order " + order.getId() + " -> " + status + " | " + message);
    }

    public List<Order> getOrdersForUser(String username) {
        List<Order> result = new ArrayList<Order>();
        for (Map.Entry<String, Order> entry : orders.entrySet()) {
            if (entry.getValue().getUsername().equals(username)) {
                result.add(entry.getValue());
            }
        }
        return result;
    }

    public List<Order> getAllOrders() {
        return new ArrayList<Order>(orders.values());
    }

    public ConcurrentHashMap<String, Order> getOrders() {
        return orders;
    }
}
