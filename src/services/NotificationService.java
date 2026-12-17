package services;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.swing.SwingUtilities;

public class NotificationService {
    public interface NotificationListener {
        void onNotification(String message);
    }

    private final List<NotificationListener> listeners = new CopyOnWriteArrayList<NotificationListener>();
    private final SimpleDateFormat formatter = new SimpleDateFormat("HH:mm:ss");

    public void addListener(NotificationListener listener) {
        listeners.add(listener);
    }

    public void removeListener(NotificationListener listener) {
        listeners.remove(listener);
    }

    public void notifyAsync(String source, String message) {
        final String formatted = "[" + formatter.format(new Date()) + "] [" + source + "] " + message;
        System.out.println(formatted);
        for (NotificationListener listener : listeners) {
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    listener.onNotification(formatted);
                }
            });
        }
    }
}
