package ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class UserPanel extends JPanel {
    public interface UserActionListener {
        void onRegister(String fullName, String username, String password);
        void onLogin(String username, String password);
    }

    private final JTextField fullNameField = new JTextField();
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();

    public UserPanel(final UserActionListener listener) {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createTitledBorder("User Panel"));

        JPanel form = new JPanel(new GridLayout(3, 2, 6, 6));
        form.add(new JLabel("Full Name"));
        form.add(fullNameField);
        form.add(new JLabel("Username"));
        form.add(usernameField);
        form.add(new JLabel("Password"));
        form.add(passwordField);

        JPanel buttons = new JPanel(new GridLayout(1, 2, 6, 6));
        JButton registerButton = new JButton("Register");
        JButton loginButton = new JButton("Login");

        registerButton.addActionListener(e -> listener.onRegister(
                fullNameField.getText().trim(),
                usernameField.getText().trim(),
                new String(passwordField.getPassword())));
        loginButton.addActionListener(e -> listener.onLogin(
                usernameField.getText().trim(),
                new String(passwordField.getPassword())));

        buttons.add(registerButton);
        buttons.add(loginButton);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }
}
