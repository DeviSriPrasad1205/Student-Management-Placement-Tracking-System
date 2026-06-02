package ui;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import dao.StudentDAO;
import dao.SkillDAO;
import dao.InternshipDAO;
import dao.AnnouncementDAO;
import dao.UserDAO;
import model.Student;
import model.Skill;
import model.Internship;
import model.Announcement;
import model.User;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class StudentDashboard extends JFrame {

    private User loggedInUser;
    private Student loggedInStudent;
    private JPanel contentPanel;
    private JLabel welcomeLabel;

    private JTextField nameField, rollNoField, branchField, cgpaField,
                       backlogsField, batchField, emailField, phoneField;
    private JComboBox<String> internshipStatusCombo, placementCombo;
    private JButton editProfileButton, saveProfileButton;
    private JLabel profileMessageLabel;

    private Map<String, JComponent> profileComponents;

   
    private JTable skillsTable;
    private DefaultTableModel skillsTableModel;
    private JButton addSkillButton, deleteSkillButton;
    private JTextField skillNameField, skillProgressField;
    private JLabel skillsMessageLabel;


    private JTable applicationsTable;
    private DefaultTableModel applicationsTableModel;
    private JButton addApplicationButton, deleteApplicationButton;
    private JTextField companyField, roleField, applicationDateField;
    private JComboBox<String> applicationResultCombo;
    private JLabel applicationsMessageLabel;

    
    private JTable announcementsTable;
    private DefaultTableModel announcementsTableModel;
    private JLabel announcementsMessageLabel;

    
    private JPasswordField currentPasswordField, newPasswordField, confirmNewPasswordField;
    private JButton changePasswordButton;
    private JLabel passwordMessageLabel;

    private static final int CURRENT_FINAL_YEAR_BATCH = 2026;


    public StudentDashboard(User user) {
        this.loggedInUser = user;
        
        setTitle("GradPath – Student Dashboard");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        
        setLayout(new BorderLayout());
        
        fetchStudentProfileData(); 
        if (loggedInStudent == null) {
            JOptionPane.showMessageDialog(this, "Error: Student profile not found for " + loggedInUser.getUsername() + ". Please register or contact admin.", "Data Error", JOptionPane.ERROR_MESSAGE);
            new LoginScreen().setVisible(true);
            dispose();
            return;
        }

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(0, 102, 204));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel headerLabel = new JLabel("<html><b style='color:white; font-size:24px;'>VNR VJIET Student Portal</b></html>", SwingConstants.LEFT);
        welcomeLabel = new JLabel("<html><b style='color:white; font-size:18px;'>Welcome, " + loggedInStudent.getName() + "!</b></html>", SwingConstants.RIGHT);
        
        headerPanel.add(headerLabel, BorderLayout.WEST);
        headerPanel.add(welcomeLabel, BorderLayout.EAST);
        headerPanel.setMinimumSize(new Dimension(0, 70));
        add(headerPanel, BorderLayout.NORTH);

        
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(200);
        splitPane.setOneTouchExpandable(true);
        splitPane.setResizeWeight(0.0);

        
        JPanel navPanel = new JPanel();
        navPanel.setLayout(new GridLayout(7, 1, 10, 10));
        navPanel.setBackground(new Color(240, 248, 255));
        navPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

       
        JButton btnProfile = createNavButton("👤 Your Profile");
        JButton btnSkills = createNavButton("💡 My Skills");
        JButton btnApplications = createNavButton("📜 My Applications Log");
        JButton btnNotifications = createNavButton("📢 Announcements");
        JButton btnChangePassword = createNavButton("🔑 Change Password");
        JButton btnLogout = createNavButton("🚪 Logout");
        navPanel.add(btnProfile);
        navPanel.add(btnSkills);
        navPanel.add(btnApplications);
        navPanel.add(btnNotifications);
        navPanel.add(btnChangePassword);
        navPanel.add(btnLogout);
        navPanel.add(new JPanel() {{ setOpaque(false); }}); 

        splitPane.setLeftComponent(navPanel);

       
        contentPanel = new JPanel();
        contentPanel.setLayout(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        splitPane.setRightComponent(contentPanel);

        add(splitPane, BorderLayout.CENTER);

        
        btnProfile.addActionListener(_e -> showProfilePanel(false));
        btnSkills.addActionListener(_e -> showSkillsPanel());
        btnApplications.addActionListener(_e -> showApplicationsPanel());
        btnNotifications.addActionListener(_e -> showAnnouncementsPanel());
        btnChangePassword.addActionListener(_e -> showChangePasswordPanel());
        
        btnLogout.addActionListener(_e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                LoginScreen.launch();
            }
        });

      
        showProfilePanel(false);
    }

   
    private JButton createNavButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(new Color(95, 158, 160));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 1));
        return button;
    }

   
    private void fetchStudentProfileData() {
        StudentDAO studentDAO = new StudentDAO();
        loggedInStudent = studentDAO.getStudentByUsername(this.loggedInUser.getUsername());
    }

    
    private void showProfilePanel(boolean editable) {
        contentPanel.removeAll();

        JPanel profileDetailsPanel = new JPanel(new GridBagLayout());
        profileDetailsPanel.setBackground(Color.WHITE);
        profileDetailsPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY, 1), "Your Profile", TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 16), new Color(0, 102, 204)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 15, 6, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int y = 0;
        profileComponents = new HashMap<>();

        
        y = addProfileRow(profileDetailsPanel, gbc, "Full Name:", loggedInStudent.getName(), nameField = new JTextField(loggedInStudent.getName()), editable, 0, y);
        y = addProfileRow(profileDetailsPanel, gbc, "Email:", loggedInStudent.getEmail(), emailField = new JTextField(loggedInStudent.getEmail()), editable, 0, y);
        y = addProfileRow(profileDetailsPanel, gbc, "Phone Number:", loggedInStudent.getPhoneNumber(), phoneField = new JTextField(loggedInStudent.getPhoneNumber()), editable, 0, y);
        y = addProfileRow(profileDetailsPanel, gbc, "CGPA:", String.valueOf(loggedInStudent.getCgpa()), cgpaField = new JTextField(String.valueOf(loggedInStudent.getCgpa())), editable, 0, y); 
        y = addProfileRow(profileDetailsPanel, gbc, "Active Backlogs:", String.valueOf(loggedInStudent.getActiveBacklogs()), backlogsField = new JTextField(String.valueOf(loggedInStudent.getActiveBacklogs())), editable, 0, y); 
        
        y = addProfileRow(profileDetailsPanel, gbc, "Roll No:", loggedInStudent.getRollNo(), rollNoField = new JTextField(loggedInStudent.getRollNo()), false, 0, y);
        y = addProfileRow(profileDetailsPanel, gbc, "Branch:", loggedInStudent.getBranch(), branchField = new JTextField(loggedInStudent.getBranch()), false, 0, y);
        y = addProfileRow(profileDetailsPanel, gbc, "Batch:", String.valueOf(loggedInStudent.getBatch()), batchField = new JTextField(String.valueOf(loggedInStudent.getBatch())), false, 0, y);
        
        String[] internshipOptions = {"NotYet", "Ongoing", "Completed"};
        internshipStatusCombo = new JComboBox<>(internshipOptions);
        internshipStatusCombo.setSelectedItem(loggedInStudent.getInternshipStatus());
        y = addProfileRow(profileDetailsPanel, gbc, "Internship Status:", loggedInStudent.getInternshipStatus(), internshipStatusCombo, editable, 0, y);

        String[] placementOptions = {"NotPlaced", "InProcess", "Placed"};
        placementCombo = new JComboBox<>(placementOptions);
        placementCombo.setSelectedItem(loggedInStudent.getPlacementStatus());
        
        boolean isFinalYear = (loggedInStudent.getBatch() == CURRENT_FINAL_YEAR_BATCH);

        JLabel placementLabel = new JLabel("Placement Status:");
        profileDetailsPanel.add(placementLabel, getGBC(0, y, GridBagConstraints.WEST));
        
        gbc.gridx = 1; gbc.gridy = y;
        if (isFinalYear) {
            profileDetailsPanel.add(placementCombo, gbc);
            placementCombo.setEnabled(editable);
        } else {
            JLabel nonFinalYearPlacementLabel = new JLabel("N/A (Visible to Final Years Only)");
            nonFinalYearPlacementLabel.setForeground(Color.GRAY);
            profileDetailsPanel.add(nonFinalYearPlacementLabel, gbc);
            placementCombo.setEnabled(false);
        }
        y++;

        editProfileButton = new JButton("Edit Profile");
        saveProfileButton = new JButton("Save Changes");

        editProfileButton.setVisible(!editable);
        saveProfileButton.setVisible(editable);

        editProfileButton.addActionListener(_e -> showProfilePanel(true));
        saveProfileButton.addActionListener(_e -> saveProfileChanges());

        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 1; gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        profileDetailsPanel.add(editProfileButton, gbc);
        gbc.gridx = 1;
        profileDetailsPanel.add(saveProfileButton, gbc);
        y++;

        profileMessageLabel = new JLabel("", SwingConstants.CENTER);
        profileMessageLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 2;
        profileDetailsPanel.add(profileMessageLabel, gbc);

        contentPanel.add(profileDetailsPanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

   
    private int addProfileRow(JPanel panel, GridBagConstraints gbc, String labelText, String valueText, JComponent component, boolean editable, int gridx, int gridy) {
        JLabel label = new JLabel("<html><b>" + labelText + "</b></html>");
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = gridx;
        gbc.gridy = gridy;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(label, gbc);

        profileComponents.put(labelText, component);

        if (component instanceof JTextField) {
            JTextField textField = (JTextField) component;
            if (labelText.equals("Full Name:") || labelText.equals("Email:") || labelText.equals("Phone Number:") ||
                labelText.equals("CGPA:") || labelText.equals("Active Backlogs:")) { 
                textField.setEditable(editable);
            } else {
                textField.setEditable(false);
            }
            textField.setFont(new Font("Arial", Font.PLAIN, 14));
            gbc.gridx = gridx + 1;
            gbc.anchor = GridBagConstraints.EAST;
            panel.add(textField, gbc);
        } else if (component instanceof JComboBox) {
            JComboBox<?> comboBox = (JComboBox<?>) component;
            comboBox.setEnabled(editable);
            comboBox.setFont(new Font("Arial", Font.PLAIN, 14));
            gbc.gridx = gridx + 1;
            gbc.anchor = GridBagConstraints.EAST;
            panel.add(comboBox, gbc);
        }
        return gridy + 1;
    }

    private GridBagConstraints getGBC(int gridx, int gridy, int anchor) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 15, 6, 15);
        gbc.gridx = gridx;
        gbc.gridy = gridy;
        gbc.anchor = anchor;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    private void saveProfileChanges() {
        profileMessageLabel.setText("");
        profileMessageLabel.setForeground(Color.RED);

        String name = nameField.getText().trim();
        String rollNo = loggedInStudent.getRollNo();
        String branch = loggedInStudent.getBranch();
        String batchText = String.valueOf(loggedInStudent.getBatch());
        String cgpaText = cgpaField.getText().trim();
        String backlogsText = backlogsField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim(); 
        String internshipStatus = (String) internshipStatusCombo.getSelectedItem();
        String placementStatus = (String) placementCombo.getSelectedItem();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || cgpaText.isEmpty() || backlogsText.isEmpty() || internshipStatus == null) {
            profileMessageLabel.setText("Please fill all required fields!");
            return;
        }

        double cgpa;
        try {
            cgpa = Double.parseDouble(cgpaText);
            if (cgpa < 0 || cgpa > 10) {
                profileMessageLabel.setText("Invalid CGPA (must be between 0 and 10).");
                return;
            }
        } catch (NumberFormatException ex) {
            profileMessageLabel.setText("Invalid CGPA format.");
            return;
        }

        int backlogs, batch;
        try {
            backlogs = Integer.parseInt(backlogsText);
            if (backlogs < 0) {
                profileMessageLabel.setText("Active Backlogs cannot be negative.");
                return;
            }
        } catch (NumberFormatException ex) {
            profileMessageLabel.setText("Invalid number for Active Backlogs.");
            return;
        }
        
        try {
            batch = Integer.parseInt(batchText); 
            if (batch < 2000 || batch > 2200) {
                profileMessageLabel.setText("Invalid Batch year.");
                return;
            }
        } catch (NumberFormatException ex) {
             profileMessageLabel.setText("Invalid Batch format.");
             return;
        }


        if (!phone.matches("\\d{10}")) {
            profileMessageLabel.setText("Phone number must be exactly 10 digits.");
            return;
        }

        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.\\w{2,}$")) {
            profileMessageLabel.setText("Invalid email format (e.g., user@example.com).");
            return;
        }

        Student updatedStudent = new Student(
            loggedInStudent.getStudentId(),
            loggedInStudent.getUserId(),
            name, rollNo, branch, cgpa, backlogs, batch, email, phone,
            internshipStatus, placementStatus
        );

        StudentDAO studentDAO = new StudentDAO();
        boolean success = studentDAO.updateStudent(updatedStudent);

        if (success) {
            this.loggedInStudent = updatedStudent;
            welcomeLabel.setText("<html><b style='color:white; font-size:18px;'>Welcome, " + loggedInStudent.getName() + "!</b></html>");
            profileMessageLabel.setText("Profile updated successfully!");
            profileMessageLabel.setForeground(new Color(34, 139, 34));
            showProfilePanel(false);
        } else {
            profileMessageLabel.setText("Failed to update profile. Please try again.");
            profileMessageLabel.setForeground(Color.RED);
        }
    }

    private void showPlaceholderPanel(String title, String message) {
        contentPanel.removeAll();
        JPanel placeholder = new JPanel(new GridBagLayout());
        placeholder.setBackground(new Color(255, 250, 240));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;
        gbc.gridy = 0;

        JLabel titleLabel = new JLabel("<html><b style='font-size:18px; color:#5D6D7E;'>" + title + "</b></html>", SwingConstants.CENTER);
        placeholder.add(titleLabel, gbc);

        gbc.gridy++;
        JLabel messageLabel = new JLabel("<html><i>" + message + "</i></html>", SwingConstants.CENTER);
        placeholder.add(messageLabel, gbc);

        contentPanel.add(placeholder, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showSkillsPanel() {
        contentPanel.removeAll();

        JPanel skillsPanel = new JPanel(new BorderLayout());
        skillsPanel.setBackground(Color.WHITE);
        skillsPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY, 1), "My Skills", TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 16), new Color(0, 102, 204)
        ));

        String[] columnNames = {"Skill ID", "Skill Name", "Progress (%)"};
        skillsTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        skillsTable = new JTable(skillsTableModel);
        skillsTable.setFont(new Font("Arial", Font.PLAIN, 14));
        skillsTable.setRowHeight(25);
        skillsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        skillsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(skillsTable);
        skillsPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel addSkillInputPanel = new JPanel(new GridBagLayout());
        addSkillInputPanel.setBorder(BorderFactory.createTitledBorder("Add New Skill"));
        addSkillInputPanel.setBackground(new Color(248, 248, 255));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        addSkillInputPanel.add(new JLabel("Skill Name:"), gbc);
        gbc.gridx = 1;
        skillNameField = new JTextField(15);
        addSkillInputPanel.add(skillNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        addSkillInputPanel.add(new JLabel("Progress (%):"), gbc);
        gbc.gridx = 1;
        skillProgressField = new JTextField("0");
        addSkillInputPanel.add(skillProgressField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        addSkillButton = new JButton("Add Skill");
        addSkillButton.setBackground(new Color(60, 179, 113));
        addSkillButton.setForeground(Color.WHITE);
        addSkillInputPanel.add(addSkillButton, gbc);

        skillsMessageLabel = new JLabel("", SwingConstants.CENTER);
        skillsMessageLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        gbc.gridy = 3;
        addSkillInputPanel.add(skillsMessageLabel, gbc);

        skillsPanel.add(addSkillInputPanel, BorderLayout.SOUTH);

        JPanel actionButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        deleteSkillButton = new JButton("Delete Selected Skill");
        deleteSkillButton.setBackground(new Color(255, 99, 71));
        deleteSkillButton.setForeground(Color.WHITE);
        actionButtonPanel.add(deleteSkillButton);
        skillsPanel.add(actionButtonPanel, BorderLayout.NORTH);

        addSkillButton.addActionListener(_e -> addSkill());
        deleteSkillButton.addActionListener(_e -> deleteSelectedSkill());

        loadSkills();

        contentPanel.add(skillsPanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void loadSkills() {
        skillsTableModel.setRowCount(0);
        SkillDAO skillDAO = new SkillDAO();
        List<Skill> skills = skillDAO.getSkillsByStudentId(loggedInStudent.getStudentId());

        for (Skill skill : skills) {
            skillsTableModel.addRow(new Object[]{
                skill.getSkillId(),
                skill.getSkillName(),
                skill.getProgress()
            });
        }
        if (skills.isEmpty()) {
            skillsMessageLabel.setText("No skills added yet. Add one below!");
            skillsMessageLabel.setForeground(Color.BLUE);
        } else {
            skillsMessageLabel.setText("");
        }
    }

    private void addSkill() {
        skillsMessageLabel.setText("");
        skillsMessageLabel.setForeground(Color.RED);

        String skillName = skillNameField.getText().trim();
        String progressText = skillProgressField.getText().trim();

        if (skillName.isEmpty()) {
            skillsMessageLabel.setText("Skill Name cannot be empty.");
            return;
        }

        double progress;
        try {
            progress = Double.parseDouble(progressText);
            if (progress < 0 || progress > 100) {
                skillsMessageLabel.setText("Progress must be between 0 and 100.");
                return;
            }
        } catch (NumberFormatException ex) {
            skillsMessageLabel.setText("Invalid progress format (e.g., 75.5).");
            return;
        }

        Skill newSkill = new Skill(loggedInStudent.getStudentId(), skillName, progress);
        SkillDAO skillDAO = new SkillDAO();

        if (skillDAO.addSkill(newSkill)) {
            skillsMessageLabel.setText("Skill added successfully!");
            skillsMessageLabel.setForeground(new Color(34, 139, 34));
            skillNameField.setText("");
            skillProgressField.setText("0");
            loadSkills();
        } else {
            skillsMessageLabel.setText("Failed to add skill. Please try again.");
        }
    }

    private void deleteSelectedSkill() {
        int selectedRow = skillsTable.getSelectedRow();
        if (selectedRow == -1) {
            skillsMessageLabel.setText("Please select a skill to delete.");
            skillsMessageLabel.setForeground(Color.RED);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this skill?", "Confirm Deletion",
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            int skillId = (int) skillsTableModel.getValueAt(selectedRow, 0);
            SkillDAO skillDAO = new SkillDAO();
            if (skillDAO.deleteSkill(skillId)) {
                skillsMessageLabel.setText("Skill deleted successfully!");
                skillsMessageLabel.setForeground(new Color(34, 139, 34));
                loadSkills();
            } else {
                skillsMessageLabel.setText("Failed to delete skill. Please try again.");
            }
        }
    }

    private void showApplicationsPanel() {
        contentPanel.removeAll();

        JPanel applicationsPanel = new JPanel(new BorderLayout());
        applicationsPanel.setBackground(Color.WHITE);
        applicationsPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY, 1), "My Applications Log", TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 16), new Color(0, 102, 204)
        ));

        String[] columnNames = {"App ID", "Company", "Role", "Date", "Result"};
        applicationsTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        applicationsTable = new JTable(applicationsTableModel);
        applicationsTable.setFont(new Font("Arial", Font.PLAIN, 14));
        applicationsTable.setRowHeight(25);
        applicationsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        applicationsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(applicationsTable);
        applicationsPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel addApplicationInputPanel = new JPanel(new GridBagLayout());
        addApplicationInputPanel.setBorder(BorderFactory.createTitledBorder("Add New Application"));
        addApplicationInputPanel.setBackground(new Color(248, 248, 255));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        addApplicationInputPanel.add(new JLabel("Company:"), gbc);
        gbc.gridx = 1;
        companyField = new JTextField(15);
        addApplicationInputPanel.add(companyField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        addApplicationInputPanel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        roleField = new JTextField(15);
        addApplicationInputPanel.add(roleField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        addApplicationInputPanel.add(new JLabel("Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        applicationDateField = new JTextField(LocalDate.now().toString(), 15);
        addApplicationInputPanel.add(applicationDateField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        addApplicationInputPanel.add(new JLabel("Result:"), gbc);
        gbc.gridx = 1;
        String[] resultOptions = {"Applied", "Interviewed", "Selected", "Rejected", "Offer Accepted", "Offer Declined"};
        applicationResultCombo = new JComboBox<>(resultOptions);
        addApplicationInputPanel.add(applicationResultCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        addApplicationButton = new JButton("Add Application");
        addApplicationButton.setBackground(new Color(60, 179, 113));
        addApplicationButton.setForeground(Color.WHITE);
        addApplicationInputPanel.add(addApplicationButton, gbc);

        applicationsMessageLabel = new JLabel("", SwingConstants.CENTER);
        applicationsMessageLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        gbc.gridy = 5;
        addApplicationInputPanel.add(applicationsMessageLabel, gbc);

        applicationsPanel.add(addApplicationInputPanel, BorderLayout.SOUTH);

        JPanel appActionButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        deleteApplicationButton = new JButton("Delete Selected Application");
        deleteApplicationButton.setBackground(new Color(255, 99, 71));
        deleteApplicationButton.setForeground(Color.WHITE);
        appActionButtonPanel.add(deleteApplicationButton);
        applicationsPanel.add(appActionButtonPanel, BorderLayout.NORTH);

        addApplicationButton.addActionListener(_e -> addApplication());
        deleteApplicationButton.addActionListener(_e -> deleteSelectedApplication());

        loadApplications();

        contentPanel.add(applicationsPanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void loadApplications() {
        applicationsTableModel.setRowCount(0);
        InternshipDAO internshipDAO = new InternshipDAO();
        List<Internship> applications = internshipDAO.getInternshipsByStudentId(loggedInStudent.getStudentId());

        for (Internship app : applications) {
            applicationsTableModel.addRow(new Object[]{
                app.getInternshipId(),
                app.getCompany(),
                app.getRole(),
                app.getApplicationDate(),
                app.getResult()
            });
        }
        if (applications.isEmpty()) {
            applicationsMessageLabel.setText("No applications logged yet. Add one below!");
            applicationsMessageLabel.setForeground(Color.BLUE);
        } else {
            applicationsMessageLabel.setText("");
        }
    }

    private void addApplication() {
        applicationsMessageLabel.setText("");
        applicationsMessageLabel.setForeground(Color.RED);

        String company = companyField.getText().trim();
        String role = roleField.getText().trim();
        String dateText = applicationDateField.getText().trim();
        String result = (String) applicationResultCombo.getSelectedItem();

        if (company.isEmpty() || role.isEmpty() || dateText.isEmpty() || result == null) {
            applicationsMessageLabel.setText("Company, Role, Date, and Result are required.");
            return;
        }

        LocalDate applicationDate;
        try {
            applicationDate = LocalDate.parse(dateText);
        } catch (DateTimeParseException ex) {
            applicationsMessageLabel.setText("Invalid date format. Use YYYY-MM-DD.");
            return;
        }

        Internship newApp = new Internship(loggedInStudent.getStudentId(), company, role, applicationDate, result);
        InternshipDAO internshipDAO = new InternshipDAO();

        if (internshipDAO.addInternship(newApp)) {
            applicationsMessageLabel.setText("Application added successfully!");
            applicationsMessageLabel.setForeground(new Color(34, 139, 34));
            companyField.setText("");
            roleField.setText("");
            applicationDateField.setText(LocalDate.now().toString());
            loadApplications();
        } else {
            applicationsMessageLabel.setText("Failed to add application. Please try again.");
        }
    }

    private void deleteSelectedApplication() {
        int selectedRow = applicationsTable.getSelectedRow();
        if (selectedRow == -1) {
            applicationsMessageLabel.setText("Please select an application to delete.");
            applicationsMessageLabel.setForeground(Color.RED);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this application log entry?", "Confirm Deletion",
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            int appId = (int) applicationsTableModel.getValueAt(selectedRow, 0);
            InternshipDAO internshipDAO = new InternshipDAO();
            if (internshipDAO.deleteInternship(appId)) {
                applicationsMessageLabel.setText("Application deleted successfully!");
                applicationsMessageLabel.setForeground(new Color(34, 139, 34));
                loadApplications();
            } else {
                applicationsMessageLabel.setText("Failed to delete application. Please try again.");
            }
        }
    }

    private void showAnnouncementsPanel() {
        contentPanel.removeAll();

        JPanel announcementsPanel = new JPanel(new BorderLayout());
        announcementsPanel.setBackground(Color.WHITE);
        announcementsPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY, 1), "Announcements", TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 16), new Color(0, 102, 204)
        ));

        String[] columnNames = {"Title", "Date", "Message"}; 
        announcementsTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        announcementsTable = new JTable(announcementsTableModel);
        announcementsTable.setFont(new Font("Arial", Font.PLAIN, 14));
        announcementsTable.setRowHeight(25);
        announcementsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        announcementsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        announcementsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                int row = announcementsTable.rowAtPoint(evt.getPoint());
                if (row >= 0) {
                    String title = (String) announcementsTableModel.getValueAt(row, 0); 
                    String fullMessage = (String) announcementsTableModel.getValueAt(row, 2); 
                    JOptionPane.showMessageDialog(announcementsPanel,
                        "<html><b>" + title + "</b><br><br>" + fullMessage + "</html>",
                        "Announcement Details",
                        JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(announcementsTable);
        announcementsPanel.add(scrollPane, BorderLayout.CENTER);
        
        announcementsTable.getColumnModel().getColumn(0).setPreferredWidth(150); 
        announcementsTable.getColumnModel().getColumn(1).setPreferredWidth(120); 
        announcementsTable.getColumnModel().getColumn(2).setPreferredWidth(400); 


        announcementsMessageLabel = new JLabel("", SwingConstants.CENTER);
        announcementsMessageLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        announcementsPanel.add(announcementsMessageLabel, BorderLayout.SOUTH);

        loadAnnouncements();

        contentPanel.add(announcementsPanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void loadAnnouncements() {
        announcementsTableModel.setRowCount(0);
        AnnouncementDAO announcementDAO = new AnnouncementDAO();
        List<Announcement> announcements = announcementDAO.getAllAnnouncements();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        if (announcements.isEmpty()) {
            announcementsMessageLabel.setText("No announcements available yet.");
            announcementsMessageLabel.setForeground(Color.BLUE);
        } else {
            for (Announcement ann : announcements) {
                announcementsTableModel.addRow(new Object[]{
                    ann.getTitle(), 
                    ann.getPublishDate().format(formatter),
                    ann.getMessage()
                });
            }
            announcementsMessageLabel.setText("Click on an announcement to view full details.");
            announcementsMessageLabel.setForeground(Color.BLACK);
        }
    }

    private void showChangePasswordPanel() {
        contentPanel.removeAll();

        JPanel changePasswordPanel = new JPanel(new GridBagLayout());
        changePasswordPanel.setBackground(Color.WHITE);
        changePasswordPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY, 1), "Change Password", TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 16), new Color(0, 102, 204)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int y = 0;

        gbc.gridx = 0; gbc.gridy = y++;
        changePasswordPanel.add(new JLabel("Current Password:"), gbc);
        gbc.gridx = 1;
        currentPasswordField = new JPasswordField(20);
        changePasswordPanel.add(currentPasswordField, gbc);

        gbc.gridx = 0; gbc.gridy = y++;
        changePasswordPanel.add(new JLabel("New Password:"), gbc);
        gbc.gridx = 1;
        newPasswordField = new JPasswordField(20);
        changePasswordPanel.add(newPasswordField, gbc);

        gbc.gridx = 0; gbc.gridy = y++;
        changePasswordPanel.add(new JLabel("Confirm New Password:"), gbc);
        gbc.gridx = 1;
        confirmNewPasswordField = new JPasswordField(20);
        changePasswordPanel.add(confirmNewPasswordField, gbc);

        passwordMessageLabel = new JLabel("", SwingConstants.CENTER);
        passwordMessageLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        gbc.gridx = 0; gbc.gridy = y++; gbc.gridwidth = 2;
        changePasswordPanel.add(passwordMessageLabel, gbc);

        changePasswordButton = new JButton("Change Password");
        changePasswordButton.setFont(new Font("Arial", Font.BOLD, 14));
        changePasswordButton.setBackground(new Color(60, 179, 113));
        changePasswordButton.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = y++; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        changePasswordPanel.add(changePasswordButton, gbc);

        changePasswordButton.addActionListener(_e -> performPasswordChange());

        contentPanel.add(changePasswordPanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void performPasswordChange() {
        passwordMessageLabel.setText("");
        passwordMessageLabel.setForeground(Color.RED);

        String currentPass = new String(currentPasswordField.getPassword());
        String newPass = new String(newPasswordField.getPassword());
        String confirmNewPass = new String(confirmNewPasswordField.getPassword());

        if (currentPass.isEmpty() || newPass.isEmpty() || confirmNewPass.isEmpty()) {
            passwordMessageLabel.setText("All password fields are required!");
            return;
        }
        if (!newPass.equals(confirmNewPass)) {
            passwordMessageLabel.setText("New passwords do not match!");
            return;
        }
        if (newPass.length() < 6) {
            passwordMessageLabel.setText("New password must be at least 6 characters long!");
            return;
        }

        
        if (!currentPass.equals(loggedInUser.getPassword())) {
            passwordMessageLabel.setText("Incorrect current password.");
            return;
        }

        UserDAO userDAO = new UserDAO();
        boolean success = userDAO.updatePassword(loggedInUser.getUserId(), newPass);

        if (success) {
            loggedInUser.setPassword(newPass); 
            passwordMessageLabel.setText("Password changed successfully!");
            passwordMessageLabel.setForeground(new Color(34, 139, 34));
            currentPasswordField.setText("");
            newPasswordField.setText("");
            confirmNewPasswordField.setText("");
        } else {
            passwordMessageLabel.setText("Failed to change password. Please try again.");
        }
    }
    public static void launch(User user) {
        SwingUtilities.invokeLater(() -> {
            StudentDashboard dashboard = new StudentDashboard(user);
            dashboard.setVisible(true);
        });
    }
}