package services;

import java.util.concurrent.ConcurrentHashMap;
import models.DeliveryAgent;
import models.Order;
import util.Constants;
import util.ThreadManager;

public class DeliveryService {
    private final ConcurrentHashMap<String, DeliveryAgent> deliveryAgents =
            new ConcurrentHashMap<String, DeliveryAgent>();
    private final NotificationService notificationService;

    public DeliveryService(NotificationService notificationService) {
        this.notificationService = notificationService;
        seedAgents();
    }

    private void seedAgents() {
        deliveryAgents.put("D1", new DeliveryAgent("D1", "Rahul"));
        deliveryAgents.put("D2", new DeliveryAgent("D2", "Aisha"));
        deliveryAgents.put("D3", new DeliveryAgent("D3", "Karan"));
    }

    public DeliveryAgent assignAgent(Order order) {
        while (true) {
            for (DeliveryAgent agent : deliveryAgents.values()) {
                synchronized (agent) {
                    if (agent.isAvailable()) {
                        agent.setAvailable(false);
                        order.setDeliveryAgentName(agent.getName());
                        notificationService.notifyAsync("DeliveryService",
                                "Assigned agent " + agent.getName() + " to order " + order.getId());
                        return agent;
                    }
                }
            }
            notificationService.notifyAsync("DeliveryService",
                    "No agent available for order " + order.getId() + ", retrying...");
            ThreadManager.sleepRandom(1000, 1800);
        }
    }

    public void simulateDelivery(Order order, DeliveryAgent agent) {
        notificationService.notifyAsync("DeliveryService",
                "Agent " + agent.getName() + " picked up order " + order.getId());
        ThreadManager.sleepRandom(Constants.DELIVERY_DELAY_MS_MIN, Constants.DELIVERY_DELAY_MS_MAX);
        synchronized (agent) {
            agent.setAvailable(true);
        }
        notificationService.notifyAsync("DeliveryService",
                "Order " + order.getId() + " delivered by " + agent.getName());
    }

    public ConcurrentHashMap<String, DeliveryAgent> getDeliveryAgents() {
        return deliveryAgents;
    }
}
