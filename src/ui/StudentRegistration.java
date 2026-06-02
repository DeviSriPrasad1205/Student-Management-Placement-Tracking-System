package ui;

import dao.StudentDAO;
import dao.UserDAO;
import model.Student;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.FocusEvent; 
import java.awt.event.FocusListener; 

public class StudentRegistration extends JFrame {
    private JTextField nameField, usernameField, rollNoField, branchField, cgpaField,
            backlogsField, batchField, emailField, phoneField;
    private JPasswordField passwordField, confirmPasswordField;
    private JComboBox<String> internshipCombo, placementCombo;
    private JLabel statusMessageLabel;

    private static final int CURRENT_FINAL_YEAR_BATCH = 2026; 

    public StudentRegistration() {
        setTitle("Student Registration");
        setSize(600, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(18, 2, 10, 10));

        add(new JLabel("Full Name:"));
        nameField = new JTextField(); add(nameField);

        add(new JLabel("Username (for Login):"));
        usernameField = new JTextField(); add(usernameField);

        add(new JLabel("Password:"));
        passwordField = new JPasswordField(); add(passwordField);

        add(new JLabel("Confirm Password:"));
        confirmPasswordField = new JPasswordField(); add(confirmPasswordField);

        add(new JLabel("Roll No:"));
        rollNoField = new JTextField(); add(rollNoField);

        add(new JLabel("Branch:"));
        branchField = new JTextField(); add(branchField);

        add(new JLabel("CGPA (0-10):"));
        cgpaField = new JTextField(); add(cgpaField);

        add(new JLabel("Active Backlogs:"));
        backlogsField = new JTextField(); add(backlogsField);

        add(new JLabel("Batch (e.g., 2026):"));
        batchField = new JTextField(); add(batchField);

        add(new JLabel("Email:"));
        emailField = new JTextField(); add(emailField);

        add(new JLabel("Phone Number:"));
        phoneField = new JTextField(); add(phoneField);

        add(new JLabel("Internship Status:"));
        internshipCombo = new JComboBox<>(new String[]{"NotYet", "Ongoing", "Completed"});
        add(internshipCombo);

        add(new JLabel("Placement Status:"));
        placementCombo = new JComboBox<>(new String[]{"NotPlaced", "In Process", "Placed"});
        placementCombo.setSelectedItem("NotPlaced");
        placementCombo.setEnabled(false); 
        add(placementCombo);
        
        statusMessageLabel = new JLabel(" ");
        statusMessageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusMessageLabel.setForeground(Color.BLUE);
        add(statusMessageLabel);

        JButton registerButton = new JButton("Register");
        registerButton.addActionListener(this::registerStudent);
        add(registerButton);

        JButton backButton = new JButton("Back to Login");
        backButton.addActionListener(_e -> {
            dispose();
            LoginScreen.launch();
        });
        add(backButton);

        batchField.addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
            }

            @Override
            public void focusLost(FocusEvent e) {
                updatePlacementStatusEnablement(); 
            }
        });

        setVisible(true);
    }

    private void updatePlacementStatusEnablement() {
        try {
            int batch = Integer.parseInt(batchField.getText().trim());
            if (batch == CURRENT_FINAL_YEAR_BATCH) {
                placementCombo.setEnabled(true);
            } else {
                placementCombo.setEnabled(false);
                placementCombo.setSelectedItem("NotPlaced"); 
            }
        } catch (NumberFormatException ex) {
            placementCombo.setEnabled(false);
            placementCombo.setSelectedItem("NotPlaced");
        }
    }

    private void registerStudent(ActionEvent e) {
        statusMessageLabel.setText(" ");
        statusMessageLabel.setForeground(Color.RED);

        String name = nameField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        String rollNo = rollNoField.getText().trim();
        String branch = branchField.getText().trim();
        String cgpaText = cgpaField.getText().trim();
        String backlogsText = backlogsField.getText().trim();
        String batchText = batchField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String internship = (String) internshipCombo.getSelectedItem();
        String placement = (String) placementCombo.getSelectedItem();

        updatePlacementStatusEnablement(); 
        placement = (String) placementCombo.getSelectedItem(); 

        if (name.isEmpty() || username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() ||
            rollNo.isEmpty() || branch.isEmpty() || cgpaText.isEmpty() || backlogsText.isEmpty() ||
            batchText.isEmpty() || email.isEmpty() || phone.isEmpty() || internship == null || placement == null) {
            statusMessageLabel.setText("All fields are required!");
            return;
        }
        if (!password.equals(confirmPassword)) {
            statusMessageLabel.setText("Passwords do not match!");
            return;
        }
        if (password.length() < 6) {
            statusMessageLabel.setText("Password must be at least 6 characters long.");
            return;
        }

        double cgpa;
        try {
            cgpa = Double.parseDouble(cgpaText);
            if (cgpa < 0 || cgpa > 10) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            statusMessageLabel.setText("Invalid CGPA (must be between 0 and 10).");
            return;
        }

        int backlogs, batch;
        try {
            backlogs = Integer.parseInt(backlogsText);
            if (backlogs < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            statusMessageLabel.setText("Invalid number for Active Backlogs.");
            return;
        }
        try {
            batch = Integer.parseInt(batchText);
            if (batch < 2000 || batch > 2200) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            statusMessageLabel.setText("Invalid Batch year (e.g., 2026).");
            return;
        }

        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.\\w{2,}$")) {
            statusMessageLabel.setText("Invalid email format (e.g., user@example.com).");
            return;
        }
        if (!phone.matches("\\d{10}")) {
            statusMessageLabel.setText("Phone number must be 10 digits.");
            return;
        }
        
        if (batch != CURRENT_FINAL_YEAR_BATCH && !placement.equals("NotPlaced")) {
            placement = "NotPlaced"; 
        }

        UserDAO userDAO = new UserDAO();
        StudentDAO studentDAO = new StudentDAO();

        try {
            if (userDAO.checkUsernameExists(username)) {
                statusMessageLabel.setText("Error: Username already exists. Choose a different one.");
                return;
            }

            if (studentDAO.checkRollNoExists(rollNo, 0)) {
                statusMessageLabel.setText("Error: Roll Number already exists. Cannot register.");
                return;
            }

            User newUser = new User(username, password, "student");
            int userId = userDAO.addUser(newUser);

            if (userId == -1) {
                statusMessageLabel.setText("Registration Failed: Could not create user account.");
                return;
            }
            
            Student newStudent = new Student(
                0, 
                userId, 
                name, rollNo, branch, cgpa, backlogs, batch, email, phone,
                internship, placement
            );

            boolean studentAdded = studentDAO.addStudent(newStudent);

            if (studentAdded) {
                statusMessageLabel.setText("Student Registered Successfully!");
                statusMessageLabel.setForeground(new Color(34, 139, 34));
                JOptionPane.showMessageDialog(this, "Registration Successful! You can now log in.", "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
                LoginScreen.launch();
            } else {
                statusMessageLabel.setText("Registration Failed: Could not save student profile.");
            }
        } catch (Exception ex) {
            statusMessageLabel.setText("An unexpected error occurred during registration: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(StudentRegistration::new);
    }
}