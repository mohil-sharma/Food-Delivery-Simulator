package services;

import java.util.concurrent.ConcurrentHashMap;
import models.User;

public class UserService extends Thread {
    private final ConcurrentHashMap<String, User> users = new ConcurrentHashMap<String, User>();
    private final NotificationService notificationService;
    private volatile boolean running = true;

    public UserService(NotificationService notificationService) {
        super("UserService-Thread");
        this.notificationService = notificationService;
        setDaemon(true);
        seedDefaultUsers();
    }

    private void seedDefaultUsers() {
        users.put("demo", new User("demo", "demo", "Demo User"));
    }

    public boolean register(String username, String password, String fullName) {
        User user = new User(username, password, fullName);
        boolean inserted = users.putIfAbsent(username, user) == null;
        if (inserted) {
            notificationService.notifyAsync("UserService", "Registered user: " + username);
        }
        return inserted;
    }

    public User login(String username, String password) {
        User user = users.get(username);
        if (user != null && user.getPassword().equals(password)) {
            notificationService.notifyAsync("UserService", "Login successful for user: " + username);
            return user;
        }
        notificationService.notifyAsync("UserService", "Login failed for user: " + username);
        return null;
    }

    public ConcurrentHashMap<String, User> getUsers() {
        return users;
    }

    public void shutdown() {
        running = false;
        interrupt();
    }

    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(10000L);
            } catch (InterruptedException interruptedException) {
                interrupt();
            }
        }
    }
}
