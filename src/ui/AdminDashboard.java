package ui;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import model.User;
import model.Student;
import model.Skill;
import model.Internship;
import model.Announcement;
import dao.StudentDAO;
import dao.SkillDAO;
import dao.InternshipDAO;
import dao.AnnouncementDAO;
import dao.UserDAO;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.awt.event.KeyEvent;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class AdminDashboard extends JFrame {

    private User loggedInUser;
    private JPanel contentPanel;
    private JLabel welcomeLabel;

    private JTable studentsTable;
    private DefaultTableModel studentsTableModel;
    private TableRowSorter<DefaultTableModel> sorter;
    private JComboBox<String> filterFieldComboBox;
    private JPanel dynamicFilterInputPanel;
    private JTextField filterValueTextField;
    private JComboBox<String> filterOptionComboBox;
    private JLabel studentsViewMessageLabel;

    private JPanel lookupPanel;
    private JTextField studentLookupField;
    private JButton lookupStudentButton;
    private JLabel lookupMessageLabel;
    private JPanel studentDetailsDisplayArea; 

    private Student currentStudentForAdminView;
    
    private JTextField adminNameField, adminRollNoField, adminBranchField, adminCgpaField,
                       adminBacklogsField, adminBatchField, adminEmailField, adminPhoneField;
    private JComboBox<String> adminInternshipStatusCombo, adminPlacementStatusCombo;
    
    private JButton adminEditProfileButton, adminSaveProfileButton, adminDeleteStudentButton;
    private JLabel adminProfileMessageLabel;
    private Map<String, JComponent> adminProfileComponents;

    private JTable adminSkillsTable, adminApplicationsTable;
    private DefaultTableModel adminSkillsTableModel, adminApplicationsTableModel;

    private JTable announcementsTable;
    private DefaultTableModel announcementsTableModel;
    private JTextField annTitleField;
    private JTextArea annMessageArea;
    private JButton annAddButton, annEditButton, annDeleteButton;
    private JLabel annMessageLabel;
    private int selectedAnnouncementId = -1;

    private JTextField newNameField, newUsernameField, newRollNoField, newBranchField, newCgpaField,
                       newBacklogsField, newBatchField, newEmailField, newPhoneField;
    private JPasswordField newPasswordField;
    private JPasswordField newConfirmPasswordField; 
    private JComboBox<String> newInternshipCombo, newPlacementCombo;
    private JButton addNewStudentButton;
    private JLabel newStudentMessageLabel;

    private JComboBox<String> reportTypeComboBox;
    private JButton generateReportButton;
    private JLabel reportMessageLabel;

    public AdminDashboard(User user) {
        this.loggedInUser = user;

        setTitle("GradPath – Admin Dashboard");
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setLayout(new BorderLayout());
        
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(0, 102, 204));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel headerLabel = new JLabel("<html><b style='color:white; font-size:24px;'>VNR VJIET Admin Portal</b></html>", SwingConstants.LEFT);
        welcomeLabel = new JLabel("<html><b style='color:white; font-size:18px;'>Welcome, Admin " + loggedInUser.getUsername() + "!</b></html>", SwingConstants.RIGHT);
        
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

        JButton btnViewStudentsAndFilter = createNavButton("View & Filter Students");
        JButton btnViewStudentDetails = createNavButton("Student Details (S/A)");
        JButton btnAddStudent = createNavButton("Add New Student");
        JButton btnManageAnnouncements = createNavButton("Manage Announcements");
        JButton btnGenerateReports = createNavButton("Generate Reports");
        JButton btnLogout = createNavButton("Logout");

        navPanel.add(btnViewStudentsAndFilter);
        navPanel.add(btnViewStudentDetails);
        navPanel.add(btnAddStudent);
        navPanel.add(btnManageAnnouncements);
        navPanel.add(btnGenerateReports);
        navPanel.add(btnLogout);
        navPanel.add(new JPanel() {{ setOpaque(false); }}); 

        splitPane.setLeftComponent(navPanel);

        contentPanel = new JPanel();
        contentPanel.setLayout(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        splitPane.setRightComponent(contentPanel);

        add(splitPane, BorderLayout.CENTER);

        btnViewStudentsAndFilter.addActionListener(_e -> showAllStudentsWithFilterPanel());
        btnViewStudentDetails.addActionListener(_e -> showStudentDetailsLookupPanel());
        btnAddStudent.addActionListener(_e -> showAddStudentPanel());
        btnManageAnnouncements.addActionListener(_e -> showManageAnnouncementsPanel());
        btnGenerateReports.addActionListener(_e -> showGenerateReportsPanel()); 

        btnLogout.addActionListener(_e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                LoginScreen.launch();
            }
        });
        showPlaceholderPanel("Admin Dashboard", "Select an option from the left to get started.");
    }

    private JButton createNavButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(new Color(178, 34, 34)); 
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 1));
        return button;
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

    private void showAllStudentsWithFilterPanel() {
        contentPanel.removeAll();

        JPanel allStudentsWithFilterPanel = new JPanel(new BorderLayout());
        allStudentsWithFilterPanel.setBackground(Color.WHITE);
        allStudentsWithFilterPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY, 1), "All Students (View & Filter)", TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 16), new Color(0, 102, 204)
        ));

        JPanel controlsPanel = new JPanel(new GridBagLayout());
        controlsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        controlsPanel.setBackground(new Color(248, 248, 255));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        controlsPanel.add(new JLabel("Filter By:"), gbc);
        
        gbc.gridx = 1;
        String[] filterFields = {"(No Filter)", "Name", "Roll No", "Branch", "CGPA", "Active Backlogs", "Batch", "Email", "Phone", "Internship Status", "Placement Status"};
        filterFieldComboBox = new JComboBox<>(filterFields);
        controlsPanel.add(filterFieldComboBox, gbc);

        gbc.gridx = 2; gbc.gridy = 0;
        gbc.gridwidth = 2;
        dynamicFilterInputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dynamicFilterInputPanel.setOpaque(false);
        controlsPanel.add(dynamicFilterInputPanel, gbc);
        
        JButton applyFilterButton = new JButton("Apply Filter");
        applyFilterButton.setBackground(new Color(60, 179, 113));
        applyFilterButton.setForeground(Color.WHITE);
        gbc.gridx = 4; gbc.gridy = 0; gbc.gridwidth = 1;
        controlsPanel.add(applyFilterButton, gbc);

        JButton clearFilterButton = new JButton("Clear Filter");
        clearFilterButton.setBackground(new Color(255, 99, 71));
        clearFilterButton.setForeground(Color.WHITE);
        gbc.gridx = 5; gbc.gridy = 0;
        controlsPanel.add(clearFilterButton, gbc);

        allStudentsWithFilterPanel.add(controlsPanel, BorderLayout.NORTH);

        String[] columnNames = {"Student ID", "User ID", "Name", "Roll No", "Branch", "CGPA",
                                "Backlogs", "Batch", "Email", "Phone", "Internship Status", "Placement Status"};
        studentsTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentsTable = new JTable(studentsTableModel);
        studentsTable.setFont(new Font("Arial", Font.PLAIN, 12));
        studentsTable.setRowHeight(20);
        studentsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        studentsTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        studentsTable.getColumnModel().getColumn(0).setPreferredWidth(70);
        studentsTable.getColumnModel().getColumn(1).setPreferredWidth(60);
        studentsTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        studentsTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        studentsTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        studentsTable.getColumnModel().getColumn(5).setPreferredWidth(60);
        studentsTable.getColumnModel().getColumn(6).setPreferredWidth(70);
        studentsTable.getColumnModel().getColumn(7).setPreferredWidth(60);
        studentsTable.getColumnModel().getColumn(8).setPreferredWidth(150);
        studentsTable.getColumnModel().getColumn(9).setPreferredWidth(90);
        studentsTable.getColumnModel().getColumn(10).setPreferredWidth(120);
        studentsTable.getColumnModel().getColumn(11).setPreferredWidth(120);

        sorter = new TableRowSorter<>(studentsTableModel);
        studentsTable.setRowSorter(sorter);


        JScrollPane scrollPane = new JScrollPane(studentsTable);
        allStudentsWithFilterPanel.add(scrollPane, BorderLayout.CENTER);

        studentsViewMessageLabel = new JLabel("", SwingConstants.CENTER);
        studentsViewMessageLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        allStudentsWithFilterPanel.add(studentsViewMessageLabel, BorderLayout.SOUTH);

        filterFieldComboBox.addActionListener(_e -> setupDynamicFilterInputs());
        applyFilterButton.addActionListener(_e -> applyTableFilter());
        clearFilterButton.addActionListener(_e -> clearTableFilter());

        loadAllStudentsIntoTable();
        setupDynamicFilterInputs();

        contentPanel.add(allStudentsWithFilterPanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void setupDynamicFilterInputs() {
        dynamicFilterInputPanel.removeAll();
        filterValueTextField = null;
        filterOptionComboBox = null;

        String selectedField = (String) filterFieldComboBox.getSelectedItem();

        if (selectedField == null || selectedField.equals("(No Filter)")) {
        } else if (selectedField.equals("Name") || selectedField.equals("Roll No") || selectedField.equals("Branch") ||
                   selectedField.equals("Email") || selectedField.equals("Phone")) {
            filterValueTextField = new JTextField(10);
            dynamicFilterInputPanel.add(new JLabel("Value:"));
            dynamicFilterInputPanel.add(filterValueTextField);
        } else if (selectedField.equals("CGPA") || selectedField.equals("Active Backlogs") || selectedField.equals("Batch")) {
            filterOptionComboBox = new JComboBox<>(new String[]{"Equals", "Greater Than", "Less Than"});
            filterValueTextField = new JTextField(5);
            dynamicFilterInputPanel.add(filterOptionComboBox);
            dynamicFilterInputPanel.add(new JLabel("Value:"));
            dynamicFilterInputPanel.add(filterValueTextField);
        } else if (selectedField.equals("Internship Status")) {
            filterOptionComboBox = new JComboBox<>(new String[]{"All", "NotYet", "Ongoing", "Completed"});
            dynamicFilterInputPanel.add(new JLabel("Status:"));
            dynamicFilterInputPanel.add(filterOptionComboBox);
        } else if (selectedField.equals("Placement Status")) {
            filterOptionComboBox = new JComboBox<>(new String[]{"All", "Placed", "NotPlaced", "InProcess"});
            dynamicFilterInputPanel.add(new JLabel("Status:"));
            dynamicFilterInputPanel.add(filterOptionComboBox);
        }

        dynamicFilterInputPanel.revalidate();
        dynamicFilterInputPanel.repaint();
    }

    private void applyTableFilter() {
        RowFilter<Object, Object> rowFilter = null;
        String selectedField = (String) filterFieldComboBox.getSelectedItem();
        String filterText = (filterValueTextField != null) ? filterValueTextField.getText().trim() : "";
        String filterOption = (filterOptionComboBox != null) ? (String) filterOptionComboBox.getSelectedItem() : "";

        try {
            if (selectedField == null || selectedField.equals("(No Filter)")) {
                rowFilter = null;
            } else if (selectedField.equals("Name")) {
                rowFilter = RowFilter.regexFilter("(?i)" + filterText, 2);
            } else if (selectedField.equals("Roll No")) {
                rowFilter = RowFilter.regexFilter("(?i)" + filterText, 3);
            } else if (selectedField.equals("Branch")) {
                rowFilter = RowFilter.regexFilter("(?i)" + filterText, 4);
            } else if (selectedField.equals("Email")) {
                rowFilter = RowFilter.regexFilter("(?i)" + filterText, 8);
            } else if (selectedField.equals("Phone")) {
                rowFilter = RowFilter.regexFilter("(?i)" + filterText, 9);
            } else if (selectedField.equals("CGPA")) {
                double value = Double.parseDouble(filterText);
                int col = 5;
                if (filterOption.equals("Equals")) {
                    rowFilter = RowFilter.numberFilter(RowFilter.ComparisonType.EQUAL, value, col);
                } else if (filterOption.equals("Greater Than")) {
                    rowFilter = RowFilter.numberFilter(RowFilter.ComparisonType.AFTER, value, col);
                } else if (filterOption.equals("Less Than")) {
                    rowFilter = RowFilter.numberFilter(RowFilter.ComparisonType.BEFORE, value, col);
                }
            } else if (selectedField.equals("Active Backlogs") || selectedField.equals("Batch")) {
                int value = Integer.parseInt(filterText);
                int col = selectedField.equals("Active Backlogs") ? 6 : 7;
                if (filterOption.equals("Equals")) {
                    rowFilter = RowFilter.numberFilter(RowFilter.ComparisonType.EQUAL, value, col);
                } else if (filterOption.equals("Greater Than")) {
                    rowFilter = RowFilter.numberFilter(RowFilter.ComparisonType.AFTER, value, col);
                } else if (filterOption.equals("Less Than")) {
                    rowFilter = RowFilter.numberFilter(RowFilter.ComparisonType.BEFORE, value, col);
                }
            } else if (selectedField.equals("Internship Status")) {
                if (!filterOption.equals("All")) {
                    final String targetOption = filterOption;
                    int col = 10;
                    rowFilter = new RowFilter<Object, Object>() {
                        public boolean include(Entry<? extends Object, ? extends Object> entry) {
                            String cellValue = entry.getStringValue(col);
                            return cellValue != null && cellValue.equalsIgnoreCase(targetOption);
                        }
                    };
                }
            } else if (selectedField.equals("Placement Status")) {
                if (!filterOption.equals("All")) {
                    final String targetOption = filterOption;
                    int col = 11;
                    rowFilter = new RowFilter<Object, Object>() {
                        public boolean include(Entry<? extends Object, ? extends Object> entry) {
                            String cellValue = entry.getStringValue(col);
                            return cellValue != null && cellValue.equalsIgnoreCase(targetOption);
                        }
                    };
                }
            }
            studentsViewMessageLabel.setText("Filter applied successfully.");
            studentsViewMessageLabel.setForeground(new Color(34, 139, 34));
        } catch (NumberFormatException e) {
            studentsViewMessageLabel.setText("Invalid number format for filter value.");
            studentsViewMessageLabel.setForeground(Color.RED);
            rowFilter = null;
        } catch (Exception e) {
            studentsViewMessageLabel.setText("Error applying filter: " + e.getMessage());
            studentsViewMessageLabel.setForeground(Color.RED);
            rowFilter = null;
            e.printStackTrace();
        } finally {
            sorter.setRowFilter(rowFilter);
        }
    }

    private void clearTableFilter() {
        if (sorter != null) {
            sorter.setRowFilter(null);
            studentsViewMessageLabel.setText("Filter cleared.");
            studentsViewMessageLabel.setForeground(Color.BLACK);
            filterFieldComboBox.setSelectedIndex(0);
            setupDynamicFilterInputs();
        }
    }

    private void loadAllStudentsIntoTable() {
        studentsTableModel.setRowCount(0);
        StudentDAO studentDAO = new StudentDAO();
        List<Student> students = studentDAO.getAllStudents();

        if (students.isEmpty()) {
            studentsViewMessageLabel.setText("No student records found.");
            studentsViewMessageLabel.setForeground(Color.BLUE);
        } else {
            for (Student student : students) {
                studentsTableModel.addRow(new Object[]{
                    student.getStudentId(),
                    student.getUserId(),
                    student.getName(),
                    student.getRollNo(),
                    student.getBranch(),
                    student.getCgpa(),
                    student.getActiveBacklogs(),
                    student.getBatch(),
                    student.getEmail(),
                    student.getPhoneNumber(),
                    student.getInternshipStatus(),
                    student.getPlacementStatus()
                });
            }
            studentsViewMessageLabel.setText("Displaying " + students.size() + " student records.");
            studentsViewMessageLabel.setForeground(Color.BLACK);
        }
    }

    private void showStudentDetailsLookupPanel() {
        contentPanel.removeAll();
        if (lookupPanel == null) {
            lookupPanel = new JPanel(new GridBagLayout());
            lookupPanel.setBackground(Color.WHITE);
            lookupPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY, 1), "View Student Details", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 16), new Color(0, 102, 204)
            ));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.anchor = GridBagConstraints.WEST;

            gbc.gridx = 0; gbc.gridy = 0;
            lookupPanel.add(new JLabel("Enter Student Roll No or ID:"), gbc);

            gbc.gridx = 1;
            studentLookupField = new JTextField(15);
            lookupPanel.add(studentLookupField, gbc);

            gbc.gridx = 2;
            lookupStudentButton = new JButton("Lookup Student");
            lookupStudentButton.setBackground(new Color(60, 179, 113));
            lookupStudentButton.setForeground(Color.WHITE);
            lookupPanel.add(lookupStudentButton, gbc);

            gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 3;
            lookupMessageLabel = new JLabel("", SwingConstants.CENTER);
            lookupMessageLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            lookupMessageLabel.setForeground(Color.RED);
            lookupPanel.add(lookupMessageLabel, gbc);

            lookupStudentButton.addActionListener(_e -> performStudentLookup());
        }
        
        lookupMessageLabel.setText(""); 
        studentLookupField.setText(""); 

        contentPanel.setLayout(new BorderLayout());
        contentPanel.add(lookupPanel, BorderLayout.NORTH); 
        
        studentDetailsDisplayArea = new JPanel(new BorderLayout());
        contentPanel.add(studentDetailsDisplayArea, BorderLayout.CENTER);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void performStudentLookup() {
        lookupMessageLabel.setText(""); 
        String input = studentLookupField.getText().trim();
        if (input.isEmpty()) {
            lookupMessageLabel.setText("Please enter a Roll No or Student ID.");
            return;
        }

        StudentDAO studentDAO = new StudentDAO();
        Student foundStudent = null;

        try {
            int studentId = Integer.parseInt(input);
            foundStudent = studentDAO.getStudentById(studentId);
        } catch (NumberFormatException e) {
            foundStudent = studentDAO.getStudentByRollNo(input);
        }

        if (foundStudent != null) {
            currentStudentForAdminView = foundStudent; 
            lookupMessageLabel.setText(""); 
            showStudentDetailsDisplayPanel(foundStudent, false); 
        } else {
            lookupMessageLabel.setText("Student not found. Check Roll No or ID.");
            studentDetailsDisplayArea.removeAll(); 
            studentDetailsDisplayArea.revalidate();
            studentDetailsDisplayArea.repaint();
        }
    }
    
    private void showStudentDetailsDisplayPanel(Student student, boolean editable) {
        studentDetailsDisplayArea.removeAll(); 

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 14));

        JPanel profileTab = new JPanel(new GridBagLayout());
        profileTab.setBackground(Color.WHITE);
        profileTab.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        GridBagConstraints profileGbc = new GridBagConstraints();
        profileGbc.insets = new Insets(6, 15, 6, 15);
        profileGbc.fill = GridBagConstraints.HORIZONTAL;
        profileGbc.anchor = GridBagConstraints.WEST;

        int y = 0;
        adminProfileComponents = new HashMap<>(); 

        y = addAdminProfileRow(profileTab, profileGbc, "Full Name:", student.getName(), adminNameField = new JTextField(student.getName()), editable, 0, y);
        y = addAdminProfileRow(profileTab, profileGbc, "Roll No:", student.getRollNo(), adminRollNoField = new JTextField(student.getRollNo()), editable, 0, y); 
        y = addAdminProfileRow(profileTab, profileGbc, "Branch:", student.getBranch(), adminBranchField = new JTextField(student.getBranch()), editable, 0, y);
        y = addAdminProfileRow(profileTab, profileGbc, "CGPA:", String.valueOf(student.getCgpa()), adminCgpaField = new JTextField(String.valueOf(student.getCgpa())), editable, 0, y);
        y = addAdminProfileRow(profileTab, profileGbc, "Active Backlogs:", String.valueOf(student.getActiveBacklogs()), adminBacklogsField = new JTextField(String.valueOf(student.getActiveBacklogs())), editable, 0, y);
        y = addAdminProfileRow(profileTab, profileGbc, "Batch:", String.valueOf(student.getBatch()), adminBatchField = new JTextField(String.valueOf(student.getBatch())), editable, 0, y);
        y = addAdminProfileRow(profileTab, profileGbc, "Email:", student.getEmail(), adminEmailField = new JTextField(student.getEmail()), editable, 0, y);
        y = addAdminProfileRow(profileTab, profileGbc, "Phone Number:", student.getPhoneNumber(), adminPhoneField = new JTextField(student.getPhoneNumber()), editable, 0, y);
        
        String[] internshipOptions = {"NotYet", "Ongoing", "Completed"};
        adminInternshipStatusCombo = new JComboBox<>(internshipOptions);
        adminInternshipStatusCombo.setSelectedItem(student.getInternshipStatus());
        y = addAdminProfileRow(profileTab, profileGbc, "Internship Status:", student.getInternshipStatus(), adminInternshipStatusCombo, editable, 0, y);

        String[] placementOptions = {"NotPlaced", "InProcess", "Placed"};
        adminPlacementStatusCombo = new JComboBox<>(placementOptions);
        adminPlacementStatusCombo.setSelectedItem(student.getPlacementStatus());
        y = addAdminProfileRow(profileTab, profileGbc, "Placement Status:", student.getPlacementStatus(), adminPlacementStatusCombo, editable, 0, y);

        adminEditProfileButton = new JButton("Edit Profile");
        adminSaveProfileButton = new JButton("Save Changes");
        adminDeleteStudentButton = new JButton("Delete Student");

        adminEditProfileButton.setVisible(!editable);
        adminSaveProfileButton.setVisible(editable);
        adminDeleteStudentButton.setVisible(!editable); 

        adminEditProfileButton.addActionListener(_e -> showStudentDetailsDisplayPanel(currentStudentForAdminView, true));
        adminSaveProfileButton.addActionListener(_e -> saveAdminProfileChanges());
        adminDeleteStudentButton.addActionListener(_e -> deleteStudentAdmin());

        profileGbc.gridx = 0; profileGbc.gridy = y; profileGbc.gridwidth = 1; profileGbc.fill = GridBagConstraints.NONE;
        profileGbc.anchor = GridBagConstraints.CENTER;
        profileTab.add(adminEditProfileButton, profileGbc);
        profileGbc.gridx = 1;
        profileTab.add(adminSaveProfileButton, profileGbc);
        
        profileGbc.gridx = 0; profileGbc.gridy = y + 1; 
        profileGbc.gridwidth = 2; 
        profileGbc.anchor = GridBagConstraints.CENTER; 
        profileTab.add(adminDeleteStudentButton, profileGbc);
        y+=2; 
        
        adminProfileMessageLabel = new JLabel("", SwingConstants.CENTER);
        adminProfileMessageLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        profileGbc.gridx = 0; profileGbc.gridy = y; profileGbc.gridwidth = 2;
        profileTab.add(adminProfileMessageLabel, profileGbc);

        tabbedPane.addTab("Profile", null, profileTab, "View student's personal and academic profile.");
        tabbedPane.setMnemonicAt(0, KeyEvent.VK_P);

        JPanel skillsTab = new JPanel(new BorderLayout());
        skillsTab.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        String[] skillsColumnNames = {"Skill ID", "Skill Name", "Progress (%)"};
        adminSkillsTableModel = new DefaultTableModel(skillsColumnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        adminSkillsTable = new JTable(adminSkillsTableModel);
        adminSkillsTable.setFont(new Font("Arial", Font.PLAIN, 12));
        adminSkillsTable.setRowHeight(20);
        adminSkillsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        JScrollPane skillsScrollPane = new JScrollPane(adminSkillsTable);
        skillsTab.add(skillsScrollPane, BorderLayout.CENTER);
        loadAdminSkills(student.getStudentId());

        tabbedPane.addTab("Skills", null, skillsTab, "View student's skills.");
        tabbedPane.setMnemonicAt(1, KeyEvent.VK_S);

        JPanel applicationsTab = new JPanel(new BorderLayout());
        applicationsTab.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] appsColumnNames = {"App ID", "Company", "Role", "Date", "Result"};
        adminApplicationsTableModel = new DefaultTableModel(appsColumnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        adminApplicationsTable = new JTable(adminApplicationsTableModel);
        adminApplicationsTable.setFont(new Font("Arial", Font.PLAIN, 12));
        adminApplicationsTable.setRowHeight(20);
        adminApplicationsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        JScrollPane appsScrollPane = new JScrollPane(adminApplicationsTable);
        applicationsTab.add(appsScrollPane, BorderLayout.CENTER);
        loadAdminApplications(student.getStudentId());

        tabbedPane.addTab("Applications", null, applicationsTab, "View student's application log.");
        tabbedPane.setMnemonicAt(2, KeyEvent.VK_A);


        studentDetailsDisplayArea.add(tabbedPane, BorderLayout.CENTER);
        studentDetailsDisplayArea.revalidate();
        studentDetailsDisplayArea.repaint();
    }

    private int addAdminProfileRow(JPanel panel, GridBagConstraints gbc, String labelText, String valueText, JComponent component, boolean editable, int gridx, int gridy) {
        JLabel label = new JLabel("<html><b>" + labelText + "</b></html>");
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = gridx;
        gbc.gridy = gridy;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(label, gbc);

        adminProfileComponents.put(labelText, component);

        if (component instanceof JTextField) {
            JTextField textField = (JTextField) component;
            textField.setEditable(editable); 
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

    private void loadAdminSkills(int studentId) {
        adminSkillsTableModel.setRowCount(0);
        SkillDAO skillDAO = new SkillDAO();
        List<Skill> skills = skillDAO.getSkillsByStudentId(studentId);
        for (Skill skill : skills) {
            adminSkillsTableModel.addRow(new Object[]{
                skill.getSkillId(),
                skill.getSkillName(),
                skill.getProgress()
            });
        }
    }

    private void loadAdminApplications(int studentId) {
        adminApplicationsTableModel.setRowCount(0);
        InternshipDAO internshipDAO = new InternshipDAO();
        List<Internship> applications = internshipDAO.getInternshipsByStudentId(studentId);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        for (Internship app : applications) {
            adminApplicationsTableModel.addRow(new Object[]{
                app.getInternshipId(),
                app.getCompany(),
                app.getRole(),
                app.getApplicationDate().format(formatter),
                app.getResult()
            });
        }
    }

    private void saveAdminProfileChanges() {
        adminProfileMessageLabel.setText("");
        adminProfileMessageLabel.setForeground(Color.RED);

        // Get data from fields
        String name = adminNameField.getText().trim();
        String rollNo = adminRollNoField.getText().trim();
        String branch = adminBranchField.getText().trim();
        String cgpaText = adminCgpaField.getText().trim();
        String backlogsText = adminBacklogsField.getText().trim();
        String batchText = adminBatchField.getText().trim();
        String email = adminEmailField.getText().trim();
        String phone = adminPhoneField.getText().trim();
        String internshipStatus = (String) adminInternshipStatusCombo.getSelectedItem();
        String placementStatus = (String) adminPlacementStatusCombo.getSelectedItem();

        if (name.isEmpty() || rollNo.isEmpty() || branch.isEmpty() || cgpaText.isEmpty() ||
            backlogsText.isEmpty() || batchText.isEmpty() || email.isEmpty() || phone.isEmpty() ||
            internshipStatus == null || placementStatus == null) {
            adminProfileMessageLabel.setText("All fields are required!");
            return;
        }

        double cgpa;
        try {
            cgpa = Double.parseDouble(cgpaText);
            if (cgpa < 0 || cgpa > 10) {
                adminProfileMessageLabel.setText("Invalid CGPA (must be between 0 and 10).");
                return;
            }
        } catch (NumberFormatException ex) {
            adminProfileMessageLabel.setText("Invalid CGPA format.");
            return;
        }

        int backlogs, batch;
        try {
            backlogs = Integer.parseInt(backlogsText);
            if (backlogs < 0) {
                adminProfileMessageLabel.setText("Active Backlogs cannot be negative.");
                return;
            }
        } catch (NumberFormatException ex) {
            adminProfileMessageLabel.setText("Invalid number for Active Backlogs.");
            return;
        }
        try {
            batch = Integer.parseInt(batchText);
            if (batch < 2000 || batch > 2200) { 
                adminProfileMessageLabel.setText("Invalid Batch year (e.g., 2026).");
                return;
            }
        } catch (NumberFormatException ex) {
            adminProfileMessageLabel.setText("Invalid Batch format.");
            return;
        }

        if (!phone.matches("\\d{10}")) {
            adminProfileMessageLabel.setText("Phone number must be exactly 10 digits.");
            return;
        }

        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.\\w{2,}$")) {
            adminProfileMessageLabel.setText("Invalid email format (e.g., user@example.com).");
            return;
        }

        if (!rollNo.equals(currentStudentForAdminView.getRollNo())) {
             StudentDAO studentDAO = new StudentDAO();
             if (studentDAO.checkRollNoExists(rollNo, currentStudentForAdminView.getStudentId())) {
                 adminProfileMessageLabel.setText("Error: Roll number already exists for another student.");
                 return;
             }
        }

        Student updatedStudent = new Student(
            currentStudentForAdminView.getStudentId(),
            currentStudentForAdminView.getUserId(),
            name, rollNo, branch, cgpa, backlogs, batch, email, phone,
            internshipStatus, placementStatus
        );

        StudentDAO studentDAO = new StudentDAO();
        boolean success = studentDAO.updateStudent(updatedStudent);

        if (success) {
            currentStudentForAdminView = updatedStudent; 
            adminProfileMessageLabel.setText("Student profile updated successfully!");
            adminProfileMessageLabel.setForeground(new Color(34, 139, 34)); 
            showStudentDetailsDisplayPanel(currentStudentForAdminView, false); 
            loadAllStudentsIntoTable(); 
        } else {
            adminProfileMessageLabel.setText("Failed to update profile. Please try again.");
            adminProfileMessageLabel.setForeground(Color.RED);
        }
    }

    private void deleteStudentAdmin() {
        if (currentStudentForAdminView == null) {
            adminProfileMessageLabel.setText("No student selected to delete.");
            adminProfileMessageLabel.setForeground(Color.RED);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to permanently delete " + currentStudentForAdminView.getName() + "'s record?",
            "Confirm Deletion", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            StudentDAO studentDAO = new StudentDAO();
            boolean success = studentDAO.deleteStudent(currentStudentForAdminView.getStudentId());

            if (success) {
                JOptionPane.showMessageDialog(this, "Student record deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                showStudentDetailsLookupPanel(); 
                loadAllStudentsIntoTable(); 
            } else {
                adminProfileMessageLabel.setText("Failed to delete student. Please try again.");
                adminProfileMessageLabel.setForeground(Color.RED);
            }
        }
    }

    private void showManageAnnouncementsPanel() {
        contentPanel.removeAll();

        JPanel manageAnnouncementsPanel = new JPanel(new BorderLayout());
        manageAnnouncementsPanel.setBackground(Color.WHITE);
        manageAnnouncementsPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY, 1), "Manage Announcements", TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 16), new Color(0, 102, 204)
        ));

        String[] columnNames = {"ID", "Title", "Date", "Message"}; 
        announcementsTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        announcementsTable = new JTable(announcementsTableModel);
        announcementsTable.setFont(new Font("Arial", Font.PLAIN, 12));
        announcementsTable.setRowHeight(20);
        announcementsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        announcementsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        announcementsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && announcementsTable.getSelectedRow() != -1) {
                int selectedRow = announcementsTable.getSelectedRow();
                selectedAnnouncementId = (int) announcementsTableModel.getValueAt(selectedRow, 0); 
                annTitleField.setText((String) announcementsTableModel.getValueAt(selectedRow, 1)); 
                annMessageArea.setText((String) announcementsTableModel.getValueAt(selectedRow, 3)); 
                annEditButton.setEnabled(true);
                annDeleteButton.setEnabled(true);
                annAddButton.setText("Clear Form"); 
            } else {
                selectedAnnouncementId = -1;
                annEditButton.setEnabled(false);
                annDeleteButton.setEnabled(false);
                annTitleField.setText("");
                annMessageArea.setText("");
                annAddButton.setText("Add Announcement"); 
            }
        });


        JScrollPane scrollPane = new JScrollPane(announcementsTable);
        manageAnnouncementsPanel.add(scrollPane, BorderLayout.CENTER);
        
        announcementsTable.getColumnModel().getColumn(0).setPreferredWidth(40); 
        announcementsTable.getColumnModel().getColumn(1).setPreferredWidth(150); 
        announcementsTable.getColumnModel().getColumn(2).setPreferredWidth(120); 
        announcementsTable.getColumnModel().getColumn(3).setPreferredWidth(350); 

        JPanel controlsPanel = new JPanel(new GridBagLayout());
        controlsPanel.setBorder(BorderFactory.createTitledBorder("Add/Edit Announcement"));
        controlsPanel.setBackground(new Color(248, 248, 255));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        controlsPanel.add(new JLabel("Title:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        annTitleField = new JTextField(30);
        controlsPanel.add(annTitleField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        controlsPanel.add(new JLabel("Message:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        annMessageArea = new JTextArea(5, 30);
        annMessageArea.setLineWrap(true);
        annMessageArea.setWrapStyleWord(true);
        JScrollPane messageScrollPane = new JScrollPane(annMessageArea);
        controlsPanel.add(messageScrollPane, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1;
        annAddButton = new JButton("Add Announcement");
        annAddButton.setBackground(new Color(60, 179, 113));
        annAddButton.setForeground(Color.WHITE);
        controlsPanel.add(annAddButton, gbc);

        gbc.gridx = 1;
        annEditButton = new JButton("Save Edited");
        annEditButton.setBackground(new Color(30, 144, 255));
        annEditButton.setForeground(Color.WHITE);
        annEditButton.setEnabled(false); 
        controlsPanel.add(annEditButton, gbc);

        gbc.gridx = 2;
        annDeleteButton = new JButton("Delete Selected");
        annDeleteButton.setBackground(new Color(255, 99, 71));
        annDeleteButton.setForeground(Color.WHITE);
        annDeleteButton.setEnabled(false); 
        controlsPanel.add(annDeleteButton, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 3;
        annMessageLabel = new JLabel("", SwingConstants.CENTER);
        annMessageLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        controlsPanel.add(annMessageLabel, gbc);

        manageAnnouncementsPanel.add(controlsPanel, BorderLayout.SOUTH);

        annAddButton.addActionListener(_e -> addAnnouncement());
        annEditButton.addActionListener(_e -> editAnnouncement());
        annDeleteButton.addActionListener(_e -> deleteAnnouncementAdmin());

        loadAnnouncementsAdmin();

        contentPanel.add(manageAnnouncementsPanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void loadAnnouncementsAdmin() {
        announcementsTableModel.setRowCount(0);
        AnnouncementDAO announcementDAO = new AnnouncementDAO();
        List<Announcement> announcements = announcementDAO.getAllAnnouncements();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        if (announcements.isEmpty()) {
            annMessageLabel.setText("No announcements available yet. Add one above!");
            annMessageLabel.setForeground(Color.BLUE);
        } else {
            for (Announcement ann : announcements) {
                announcementsTableModel.addRow(new Object[]{
                    ann.getAnnouncementId(), 
                    ann.getTitle(),
                    ann.getPublishDate().format(formatter),
                    ann.getMessage()
                });
            }
            annMessageLabel.setText("Select an announcement to edit or delete.");
            annMessageLabel.setForeground(Color.BLACK);
        }
        annTitleField.setText("");
        annMessageArea.setText("");
        selectedAnnouncementId = -1;
        annEditButton.setEnabled(false);
        annDeleteButton.setEnabled(false);
        annAddButton.setText("Add Announcement");
    }
    private void addAnnouncement() {
        if (annAddButton.getText().equals("Clear Form")) {
            loadAnnouncementsAdmin();
            return;
        }

        annMessageLabel.setText("");
        annMessageLabel.setForeground(Color.RED);

        String title = annTitleField.getText().trim();
        String message = annMessageArea.getText().trim();

        if (title.isEmpty() || message.isEmpty()) {
            annMessageLabel.setText("Title and Message cannot be empty!");
            return;
        }

        Announcement newAnn = new Announcement(title, message, LocalDateTime.now(), loggedInUser.getRole());
        AnnouncementDAO announcementDAO = new AnnouncementDAO();

        if (announcementDAO.addAnnouncement(newAnn)) {
            annMessageLabel.setText("Announcement added successfully!");
            annMessageLabel.setForeground(new Color(34, 139, 34));
            loadAnnouncementsAdmin();
        } else {
            annMessageLabel.setText("Failed to add announcement. Please try again.");
        }
    }

    private void editAnnouncement() {
        annMessageLabel.setText("");
        annMessageLabel.setForeground(Color.RED);

        if (selectedAnnouncementId == -1) {
            annMessageLabel.setText("Please select an announcement to edit.");
            return;
        }

        String title = annTitleField.getText().trim();
        String message = annMessageArea.getText().trim();

        if (title.isEmpty() || message.isEmpty()) {
            annMessageLabel.setText("Title and Message cannot be empty!");
            return;
        }

        LocalDateTime currentPublishDate = LocalDateTime.now();

        Announcement updatedAnn = new Announcement(selectedAnnouncementId, title, message, currentPublishDate, loggedInUser.getRole());
        AnnouncementDAO announcementDAO = new AnnouncementDAO();

        if (announcementDAO.updateAnnouncement(updatedAnn)) {
            annMessageLabel.setText("Announcement updated successfully!");
            annMessageLabel.setForeground(new Color(34, 139, 34));
            loadAnnouncementsAdmin();
        } else {
            annMessageLabel.setText("Failed to update announcement. Please try again.");
        }
    }

    private void deleteAnnouncementAdmin() {
        annMessageLabel.setText("");
        annMessageLabel.setForeground(Color.RED);

        if (selectedAnnouncementId == -1) {
            annMessageLabel.setText("Please select an announcement to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to permanently delete this announcement?",
            "Confirm Deletion", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            AnnouncementDAO announcementDAO = new AnnouncementDAO();
            if (announcementDAO.deleteAnnouncement(selectedAnnouncementId)) {
                annMessageLabel.setText("Announcement deleted successfully!");
                annMessageLabel.setForeground(new Color(34, 139, 34));
                loadAnnouncementsAdmin();
            } else {
                annMessageLabel.setText("Failed to delete announcement. Please try again.");
            }
        }
    }

    private void showAddStudentPanel() {
        contentPanel.removeAll();

        JPanel addStudentPanel = new JPanel(new GridBagLayout());
        addStudentPanel.setBackground(Color.WHITE);
        addStudentPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY, 1), "Add New Student", TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 16), new Color(0, 102, 204)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int y = 0; 

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = y++; addStudentPanel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1; newNameField = new JTextField(20); addStudentPanel.add(newNameField, gbc);

        gbc.gridx = 0; gbc.gridy = y++; addStudentPanel.add(new JLabel("Username (for Login):"), gbc);
        gbc.gridx = 1; newUsernameField = new JTextField(20); addStudentPanel.add(newUsernameField, gbc);

        gbc.gridx = 0; gbc.gridy = y++; addStudentPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; newPasswordField = new JPasswordField(20); addStudentPanel.add(newPasswordField, gbc);
        
        gbc.gridx = 0; gbc.gridy = y++; addStudentPanel.add(new JLabel("Confirm Password:"), gbc); 
        gbc.gridx = 1; newConfirmPasswordField = new JPasswordField(20); addStudentPanel.add(newConfirmPasswordField, gbc); 

        gbc.gridx = 0; gbc.gridy = y++; addStudentPanel.add(new JLabel("Roll No:"), gbc);
        gbc.gridx = 1; newRollNoField = new JTextField(20); addStudentPanel.add(newRollNoField, gbc);

        gbc.gridx = 0; gbc.gridy = y++; addStudentPanel.add(new JLabel("Branch:"), gbc);
        gbc.gridx = 1; newBranchField = new JTextField(20); addStudentPanel.add(newBranchField, gbc);

        gbc.gridx = 0; gbc.gridy = y++; addStudentPanel.add(new JLabel("CGPA (0-10):"), gbc);
        gbc.gridx = 1; newCgpaField = new JTextField(20); addStudentPanel.add(newCgpaField, gbc);

        gbc.gridx = 0; gbc.gridy = y++; addStudentPanel.add(new JLabel("Active Backlogs:"), gbc);
        gbc.gridx = 1; newBacklogsField = new JTextField(20); addStudentPanel.add(newBacklogsField, gbc);

        gbc.gridx = 0; gbc.gridy = y++; addStudentPanel.add(new JLabel("Batch (e.g., 2026):"), gbc);
        gbc.gridx = 1; newBatchField = new JTextField(20); addStudentPanel.add(newBatchField, gbc);

        gbc.gridx = 0; gbc.gridy = y++; addStudentPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; newEmailField = new JTextField(20); addStudentPanel.add(newEmailField, gbc);

        gbc.gridx = 0; gbc.gridy = y++; addStudentPanel.add(new JLabel("Phone Number:"), gbc);
        gbc.gridx = 1; newPhoneField = new JTextField(20); addStudentPanel.add(newPhoneField, gbc);

        gbc.gridx = 0; gbc.gridy = y++; addStudentPanel.add(new JLabel("Internship Status:"), gbc);
        String[] internshipOptions = {"NotYet", "Ongoing", "Completed"};
        newInternshipCombo = new JComboBox<>(internshipOptions);
        gbc.gridx = 1; addStudentPanel.add(newInternshipCombo, gbc);

        gbc.gridx = 0; gbc.gridy = y++; addStudentPanel.add(new JLabel("Placement Status:"), gbc);
        String[] placementOptions = {"NotPlaced", "InProcess", "Placed"};
        newPlacementCombo = new JComboBox<>(placementOptions);
        gbc.gridx = 1; addStudentPanel.add(newPlacementCombo, gbc);
        
        gbc.gridx = 0; gbc.gridy = y++; gbc.gridwidth = 2;
        newStudentMessageLabel = new JLabel("", SwingConstants.CENTER);
        newStudentMessageLabel.setForeground(Color.RED);
        addStudentPanel.add(newStudentMessageLabel, gbc);

        gbc.gridx = 0; gbc.gridy = y++; gbc.gridwidth = 2;
        addNewStudentButton = new JButton("Add Student");
        addNewStudentButton.setBackground(new Color(60, 179, 113));
        addNewStudentButton.setForeground(Color.WHITE);
        addStudentPanel.add(addNewStudentButton, gbc);

        addNewStudentButton.addActionListener(_e -> addNewStudentAdmin());

        contentPanel.add(addStudentPanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
        
        clearAddStudentForm();
    }

    private void addNewStudentAdmin() {
        newStudentMessageLabel.setText(" ");
        newStudentMessageLabel.setForeground(Color.RED);

        String name = newNameField.getText().trim();
        String username = newUsernameField.getText().trim();
        String password = new String(newPasswordField.getPassword());
        String confirmPassword = new String(newConfirmPasswordField.getPassword()); 
        String rollNo = newRollNoField.getText().trim();
        String branch = newBranchField.getText().trim();
        String cgpaText = newCgpaField.getText().trim();
        String backlogsText = newBacklogsField.getText().trim();
        String batchText = newBatchField.getText().trim();
        String email = newEmailField.getText().trim();
        String phone = newPhoneField.getText().trim();
        String internship = (String) newInternshipCombo.getSelectedItem();
        String placement = (String) newPlacementCombo.getSelectedItem();

        if (name.isEmpty() || username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() || 
            rollNo.isEmpty() || branch.isEmpty() || cgpaText.isEmpty() || backlogsText.isEmpty() ||
            batchText.isEmpty() || email.isEmpty() || phone.isEmpty() || internship == null || placement == null) {
            newStudentMessageLabel.setText("All fields are required!");
            return;
        }
        if (!password.equals(confirmPassword)) { 
            newStudentMessageLabel.setText("Passwords do not match!");
            return;
        }
        if (password.length() < 6) {
            newStudentMessageLabel.setText("Password must be at least 6 characters long.");
            return;
        }

        double cgpa;
        try {
            cgpa = Double.parseDouble(cgpaText);
            if (cgpa < 0 || cgpa > 10) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            newStudentMessageLabel.setText("Invalid CGPA (must be between 0 and 10).");
            return;
        }

        int backlogs, batch;
        try {
            backlogs = Integer.parseInt(backlogsText);
            if (backlogs < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            newStudentMessageLabel.setText("Invalid number for Active Backlogs.");
            return;
        }
        try {
            batch = Integer.parseInt(batchText);
            if (batch < 2000 || batch > 2200) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            newStudentMessageLabel.setText("Invalid Batch year (e.g., 2026).");
            return;
        }

        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.\\w{2,}$")) {
            newStudentMessageLabel.setText("Invalid email format (e.g., user@example.com).");
            return;
        }
        if (!phone.matches("\\d{10}")) {
            newStudentMessageLabel.setText("Phone number must be 10 digits.");
            return;
        }

        UserDAO userDAO = new UserDAO();
        StudentDAO studentDAO = new StudentDAO();

        try {
            if (userDAO.checkUsernameExists(username)) {
                newStudentMessageLabel.setText("Error: Username already exists. Choose a different one.");
                return;
            }

            if (studentDAO.checkRollNoExists(rollNo, 0)) {
                newStudentMessageLabel.setText("Error: Roll Number already exists. Cannot add student.");
                return;
            }

            User newUser = new User(username, password, "student");
            int userId = userDAO.addUser(newUser);

            if (userId == -1) {
                newStudentMessageLabel.setText("Add Student Failed: Could not create user account.");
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
                newStudentMessageLabel.setText("🎉 Student Added Successfully!");
                newStudentMessageLabel.setForeground(new Color(34, 139, 34));
                JOptionPane.showMessageDialog(this, "Student Added Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearAddStudentForm();
                loadAllStudentsIntoTable(); 
            } else {
                newStudentMessageLabel.setText("Add Student Failed: Could not save student profile.");
            }
        } catch (Exception ex) {
            newStudentMessageLabel.setText("An unexpected error occurred: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void clearAddStudentForm() {
        newNameField.setText("");
        newUsernameField.setText("");
        newPasswordField.setText("");
        newConfirmPasswordField.setText(""); 
        newRollNoField.setText("");
        newBranchField.setText("");
        newCgpaField.setText("");
        newBacklogsField.setText("");
        newBatchField.setText("");
        newEmailField.setText("");
        newPhoneField.setText("");
        newInternshipCombo.setSelectedItem("NotYet");
        newPlacementCombo.setSelectedItem("NotPlaced");
        newStudentMessageLabel.setText(" ");
    }

private void showGenerateReportsPanel() {
    contentPanel.removeAll(); 

    JPanel generateReportsPanel = new JPanel(new GridBagLayout());
    generateReportsPanel.setBackground(Color.WHITE);
    generateReportsPanel.setBorder(BorderFactory.createTitledBorder(
        BorderFactory.createLineBorder(Color.GRAY, 1), "Generate Reports", TitledBorder.LEFT, TitledBorder.TOP,
        new Font("Arial", Font.BOLD, 16), new Color(0, 102, 204)
    ));

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(10, 15, 10, 15);
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.anchor = GridBagConstraints.WEST;

    int y = 0;

    gbc.gridx = 0; gbc.gridy = y++;
    generateReportsPanel.add(new JLabel("Select Report Type:"), gbc);

    gbc.gridx = 1;
    String[] reportTypes = {"All Students Report", "Placed Students Report", "Students By Branch Report", "Students With Active Backlogs Report"};
    reportTypeComboBox = new JComboBox<>(reportTypes);
    generateReportsPanel.add(reportTypeComboBox, gbc);

    gbc.gridx = 0; gbc.gridy = y++; gbc.gridwidth = 2;
    generateReportButton = new JButton("Generate CSV Report");
    generateReportButton.setFont(new Font("Arial", Font.BOLD, 14));
    generateReportButton.setBackground(new Color(60, 179, 113)); 
    generateReportButton.setForeground(Color.WHITE);
    generateReportsPanel.add(generateReportButton, gbc);

    gbc.gridx = 0; gbc.gridy = y++; gbc.gridwidth = 2;
    reportMessageLabel = new JLabel("", SwingConstants.CENTER);
    reportMessageLabel.setFont(new Font("Arial", Font.PLAIN, 12));
    reportMessageLabel.setForeground(Color.RED);
    generateReportsPanel.add(reportMessageLabel, gbc);

    generateReportButton.addActionListener(_e -> generateSelectedReport());

    contentPanel.add(generateReportsPanel, BorderLayout.CENTER);
    contentPanel.revalidate();
    contentPanel.repaint();
}

private void generateSelectedReport() {
    reportMessageLabel.setText("");
    reportMessageLabel.setForeground(Color.RED);

    String selectedReportType = (String) reportTypeComboBox.getSelectedItem();
    List<Student> studentsToReport = new ArrayList<>();
    StudentDAO studentDAO = new StudentDAO();
    String reportFileName = "";

    if (selectedReportType.equals("All Students Report")) {
        studentsToReport = studentDAO.getAllStudents();
        reportFileName = "all_students_report.csv";
    } else if (selectedReportType.equals("Placed Students Report")) {
        List<Student> allStudents = studentDAO.getAllStudents();
        for (Student s : allStudents) {
            if ("Placed".equalsIgnoreCase(s.getPlacementStatus())) {
                studentsToReport.add(s);
            }
        }
        reportFileName = "placed_students_report.csv";
    } else if (selectedReportType.equals("Students By Branch Report")) {
        String branch = JOptionPane.showInputDialog(this, "Enter Branch to filter by (e.g., CSE, ECE):", "Filter by Branch", JOptionPane.QUESTION_MESSAGE);
        if (branch == null || branch.trim().isEmpty()) {
            reportMessageLabel.setText("Branch is required for 'Students By Branch Report'.");
            return;
        }
        List<Student> allStudents = studentDAO.getAllStudents();
        for (Student s : allStudents) {
            if (s.getBranch() != null && s.getBranch().equalsIgnoreCase(branch.trim())) {
                studentsToReport.add(s);
            }
        }
        reportFileName = branch.trim().toLowerCase() + "_students_report.csv";
    } else if (selectedReportType.equals("Students With Active Backlogs Report")) {
        List<Student> allStudents = studentDAO.getAllStudents();
        for (Student s : allStudents) {
            if (s.getActiveBacklogs() > 0) {
                studentsToReport.add(s);
            }
        }
        reportFileName = "students_with_backlogs_report.csv";
    }

    if (studentsToReport.isEmpty()) {
        reportMessageLabel.setText("No data found for the selected report type.");
        reportMessageLabel.setForeground(Color.BLUE);
        return;
    }
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setDialogTitle("Save Report As");
    fileChooser.setSelectedFile(new File(reportFileName)); 

    int userSelection = fileChooser.showSaveDialog(this);
    if (userSelection == JFileChooser.APPROVE_OPTION) {
        File fileToSave = fileChooser.getSelectedFile();
        if (!fileToSave.getName().toLowerCase().endsWith(".csv")) { 
            fileToSave = new File(fileToSave.getAbsolutePath() + ".csv");
        }

        try (FileWriter writer = new FileWriter(fileToSave)) {
            writer.append("Student ID,User ID,Name,Roll No,Branch,CGPA,Active Backlogs,Batch,Email,Phone,Internship Status,Placement Status\n");
            for (Student student : studentsToReport) {
                writer.append(String.valueOf(student.getStudentId())).append(",");
                writer.append(String.valueOf(student.getUserId())).append(",");
                writer.append("\"").append(escapeCsv(student.getName())).append("\","); 
                writer.append("\"").append(escapeCsv(student.getRollNo())).append("\",");
                writer.append("\"").append(escapeCsv(student.getBranch())).append("\",");
                writer.append(String.valueOf(student.getCgpa())).append(",");
                writer.append(String.valueOf(student.getActiveBacklogs())).append(",");
                writer.append(String.valueOf(student.getBatch())).append(",");
                writer.append("\"").append(escapeCsv(student.getEmail())).append("\",");
                writer.append("\"").append(escapeCsv(student.getPhoneNumber())).append("\",");
                writer.append("\"").append(escapeCsv(student.getInternshipStatus())).append("\",");
                writer.append("\"").append(escapeCsv(student.getPlacementStatus())).append("\"\n");
            }
            writer.flush();
            reportMessageLabel.setText("Report generated successfully: " + fileToSave.getName());
            reportMessageLabel.setForeground(new Color(34, 139, 34)); 
        } catch (IOException ex) {
            reportMessageLabel.setText("Error saving report: " + ex.getMessage());
            reportMessageLabel.setForeground(Color.RED);
            ex.printStackTrace();
        }
    } else {
        reportMessageLabel.setText("Report generation cancelled.");
        reportMessageLabel.setForeground(Color.BLACK);
    }
}

private String escapeCsv(String value) {
    if (value == null) {
        return "";
    }
    String escaped = value.replace("\"", "\"\"");
    if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n")) {
        return "\"" + escaped + "\"";
    }
    return escaped;
}

    public static void launch(User user) {
        SwingUtilities.invokeLater(() -> {
            AdminDashboard dashboard = new AdminDashboard(user);
            dashboard.setVisible(true);
        });
    }
}