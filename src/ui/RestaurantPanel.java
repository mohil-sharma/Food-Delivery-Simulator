package ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import models.Restaurant;

public class RestaurantPanel extends JPanel {
    public interface RestaurantSelectionListener {
        void onRestaurantSelected(Restaurant restaurant);
    }

    private final DefaultListModel<Restaurant> restaurantModel = new DefaultListModel<Restaurant>();
    private final JList<Restaurant> restaurantList = new JList<Restaurant>(restaurantModel);
    private final JTextArea menuArea = new JTextArea();

    public RestaurantPanel(final RestaurantSelectionListener listener) {
        setLayout(new GridLayout(1, 2, 8, 8));
        setBorder(BorderFactory.createTitledBorder("Restaurant Panel"));

        restaurantList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        restaurantList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Restaurant restaurant = restaurantList.getSelectedValue();
                if (restaurant != null) {
                    showMenu(restaurant);
                    listener.onRestaurantSelected(restaurant);
                }
            }
        });

        menuArea.setEditable(false);
        add(new JScrollPane(restaurantList), BorderLayout.WEST);
        add(new JScrollPane(menuArea), BorderLayout.CENTER);
    }

    public void setRestaurants(List<Restaurant> restaurants) {
        restaurantModel.clear();
        for (Restaurant restaurant : restaurants) {
            restaurantModel.addElement(restaurant);
        }
        if (!restaurantModel.isEmpty()) {
            restaurantList.setSelectedIndex(0);
        }
    }

    private void showMenu(Restaurant restaurant) {
        StringBuilder builder = new StringBuilder();
        builder.append(restaurant.getName()).append("\n");
        builder.append(restaurant.getCuisine()).append("\n\n");
        for (String item : restaurant.getMenu().keySet()) {
            builder.append(item)
                    .append(" - Rs.")
                    .append(restaurant.getMenu().get(item))
                    .append("\n");
        }
        menuArea.setText(builder.toString());
    }
}
