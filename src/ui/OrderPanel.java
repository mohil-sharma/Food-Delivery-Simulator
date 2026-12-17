package ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import models.Order;
import models.Restaurant;

public class OrderPanel extends JPanel {
    public interface OrderActionListener {
        void onPlaceOrder(String itemName, int quantity);
    }

    private final JLabel currentRestaurantLabel = new JLabel("Selected restaurant: None");
    private final JComboBox<String> itemDropdown = new JComboBox<String>();
    private final JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
    private final DefaultListModel<String> orderListModel = new DefaultListModel<String>();
    private final JList<String> orderList = new JList<String>(orderListModel);
    private final JTextArea logArea = new JTextArea();
    private Restaurant selectedRestaurant;

    public OrderPanel(final OrderActionListener listener) {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createTitledBorder("Order Panel"));

        JPanel top = new JPanel(new GridLayout(2, 4, 6, 6));
        JButton placeOrderButton = new JButton("Place Order");
        placeOrderButton.addActionListener(e -> listener.onPlaceOrder(
                (String) itemDropdown.getSelectedItem(),
                ((Integer) quantitySpinner.getValue()).intValue()));

        top.add(currentRestaurantLabel);
        top.add(new JLabel(""));
        top.add(new JLabel("Food Item"));
        top.add(itemDropdown);
        top.add(new JLabel("Quantity"));
        top.add(quantitySpinner);
        top.add(new JLabel(""));
        top.add(placeOrderButton);

        logArea.setEditable(false);

        JPanel center = new JPanel(new GridLayout(1, 2, 8, 8));
        center.add(new JScrollPane(orderList));
        center.add(new JScrollPane(logArea));

        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    public void setSelectedRestaurant(Restaurant restaurant) {
        this.selectedRestaurant = restaurant;
        currentRestaurantLabel.setText("Selected restaurant: " + restaurant.getName());
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<String>();
        for (String item : restaurant.getMenu().keySet()) {
            model.addElement(item);
        }
        itemDropdown.setModel(model);
    }

    public Restaurant getSelectedRestaurant() {
        return selectedRestaurant;
    }

    public void refreshOrders(List<Order> orders) {
        orderListModel.clear();
        for (Order order : orders) {
            orderListModel.addElement(order.toString());
        }
    }

    public void appendLog(String message) {
        logArea.append(message + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }
}
