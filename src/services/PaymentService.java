package services;

import java.util.concurrent.ThreadLocalRandom;
import models.Order;
import util.Constants;
import util.ThreadManager;

public class PaymentService {
    public interface PaymentCallback {
        void onResult(boolean success);
    }

    private final NotificationService notificationService;

    public PaymentService(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    public void processPayment(final Order order, final PaymentCallback callback) {
        ThreadManager.startWorker("Payment-" + order.getId(), new Runnable() {
            @Override
            public void run() {
                notificationService.notifyAsync("PaymentService",
                        "Processing payment for order " + order.getId() + " (Rs." + order.getTotalAmount() + ")");
                ThreadManager.sleepRandom(Constants.PAYMENT_DELAY_MS_MIN, Constants.PAYMENT_DELAY_MS_MAX);
                boolean success = ThreadLocalRandom.current().nextInt(100) >= 20;
                notificationService.notifyAsync("PaymentService",
                        "Payment " + (success ? "approved" : "failed") + " for order " + order.getId());
                callback.onResult(success);
            }
        });
    }
}
