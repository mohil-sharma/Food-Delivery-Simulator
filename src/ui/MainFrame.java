package ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import models.Order;
import models.Restaurant;
import models.User;
import services.DeliveryService;
import services.NotificationService;
import services.OrderService;
import services.PaymentService;
import services.RestaurantService;
import services.UserService;

public class MainFrame extends JFrame {
    private final NotificationService notificationService = new NotificationService();
    private final UserService userService = new UserService(notificationService);
    private final RestaurantService restaurantService = new RestaurantService(notificationService);
    private final PaymentService paymentService = new PaymentService(notificationService);
    private final DeliveryService deliveryService = new DeliveryService(notificationService);
    private final OrderService orderService =
            new OrderService(restaurantService, paymentService, deliveryService, notificationService);

    private final UserPanel userPanel;
    private final RestaurantPanel restaurantPanel;
    private final OrderPanel orderPanel;
    private final AdminPanel adminPanel = new AdminPanel();
    private volatile User loggedInUser;

    public MainFrame() {
        super("Distributed Food Delivery System Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        userPanel = new UserPanel(new UserPanel.UserActionListener() {
            @Override
            public void onRegister(String fullName, String username, String password) {
                handleRegister(fullName, username, password);
            }

            @Override
            public void onLogin(String username, String password) {
                handleLogin(username, password);
            }
        });

        restaurantPanel = new RestaurantPanel(new RestaurantPanel.RestaurantSelectionListener() {
            @Override
            public void onRestaurantSelected(Restaurant restaurant) {
                orderPanel.setSelectedRestaurant(restaurant);
            }
        });

        orderPanel = new OrderPanel(new OrderPanel.OrderActionListener() {
            @Override
            public void onPlaceOrder(String itemName, int quantity) {
                handlePlaceOrder(itemName, quantity);
            }
        });

        JPanel topRow = new JPanel(new GridLayout(1, 2, 8, 8));
        topRow.add(userPanel);
        topRow.add(restaurantPanel);

        add(topRow, BorderLayout.NORTH);
        add(orderPanel, BorderLayout.CENTER);
        add(adminPanel, BorderLayout.EAST);

        restaurantPanel.setRestaurants(restaurantService.getAllRestaurants());
        notificationService.addListener(message -> {
            orderPanel.appendLog(message);
            refreshOrderViews();
        });

        userService.start();
    }

    private void handleRegister(String fullName, String username, String password) {
        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
            showMessage("Please fill all fields for registration.");
            return;
        }
        boolean registered = userService.register(username, password, fullName);
        showMessage(registered ? "Registration successful. You can now login." : "Username already exists.");
    }

    private void handleLogin(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
            showMessage("Please enter username and password.");
            return;
        }
        loggedInUser = userService.login(username, password);
        showMessage(loggedInUser != null
                ? "Welcome, " + loggedInUser.getFullName() + ". Start placing orders."
                : "Invalid credentials. Try demo/demo.");
        refreshOrderViews();
    }

    private void handlePlaceOrder(String itemName, int quantity) {
        if (loggedInUser == null) {
            showMessage("Please login first.");
            return;
        }
        Restaurant restaurant = orderPanel.getSelectedRestaurant();
        if (restaurant == null || itemName == null) {
            showMessage("Please select a restaurant and food item.");
            return;
        }
        try {
            Order order = orderService.placeOrder(loggedInUser.getUsername(), restaurant.getId(), itemName, quantity);
            showMessage("Order placed: " + order.getId() + ". Live tracking started.");
            refreshOrderViews();
        } catch (IllegalArgumentException exception) {
            showMessage(exception.getMessage());
        }
    }

    private void refreshOrderViews() {
        if (loggedInUser != null) {
            orderPanel.refreshOrders(orderService.getOrdersForUser(loggedInUser.getUsername()));
        }
        adminPanel.refreshOrders(orderService.getAllOrders());
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new MainFrame().setVisible(true);
            }
        });
    }
}
