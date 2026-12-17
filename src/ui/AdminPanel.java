package ui;

import java.awt.BorderLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import models.Order;

public class AdminPanel extends JPanel {
    private final DefaultListModel<String> model = new DefaultListModel<String>();
    private final JList<String> list = new JList<String>(model);

    public AdminPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Admin Monitor"));
        add(new JScrollPane(list), BorderLayout.CENTER);
    }

    public void refreshOrders(List<Order> orders) {
        model.clear();
        for (Order order : orders) {
            model.addElement(order.toString() + " | " + order.getLastUpdatedMessage());
        }
    }
}
