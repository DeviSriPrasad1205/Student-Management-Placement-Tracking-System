package ui;

import dao.UserDAO;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginScreen extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JLabel statusLabel;
    private JButton registerButton;

    public LoginScreen() {
        setTitle("GradPath – Login");
        setSize(350, 250);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(5, 5, 5, 5);

        gc.gridx = 0; gc.gridy = 0;
        add(new JLabel("Username:"), gc);
        usernameField = new JTextField(15);
        gc.gridx = 1;
        add(usernameField, gc);

        gc.gridx = 0; gc.gridy = 1;
        add(new JLabel("Password:"), gc);
        passwordField = new JPasswordField(15);
        gc.gridx = 1;
        add(passwordField, gc);

        statusLabel = new JLabel(" ");
        statusLabel.setForeground(Color.RED);
        gc.gridx = 0; gc.gridy = 2; gc.gridwidth = 2;
        add(statusLabel, gc);

        loginButton = new JButton("Login");
        gc.gridy = 3; gc.anchor = GridBagConstraints.CENTER;
        gc.gridwidth = 2;
        add(loginButton, gc);

        registerButton = new JButton("New Student? Register Here");
        gc.gridy = 4;
        add(registerButton, gc);

        loginButton.addActionListener(_e -> performLogin());
        passwordField.addActionListener(_e -> performLogin());
        registerButton.addActionListener(_e -> {
            dispose();
            new StudentRegistration();
        });
    }

    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter both fields.");
            return;
        }

        UserDAO userDAO = new UserDAO();
        User loggedInUser = userDAO.login(username, password);

        if (loggedInUser == null) {
            statusLabel.setText("Invalid credentials.");
        } else {
            dispose(); 
            if ("admin".equalsIgnoreCase(loggedInUser.getRole())) {
            AdminDashboard.launch(loggedInUser);
            } else if ("student".equalsIgnoreCase(loggedInUser.getRole())) {
                StudentDashboard.launch(loggedInUser); 
            } else {
                statusLabel.setText("Unknown user role.");
            }
        }
    }

    public static void launch() {
        SwingUtilities.invokeLater(() -> {
            LoginScreen login = new LoginScreen();
            login.setVisible(true);
        });
    }

    public static void main(String[] args) {
        launch();
    }
}