package petcare;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class MainUI extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;

    // Login Components
    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton, signUpButton;

    // Dashboard Components
    private JLabel welcomeLabel;
    private JTable petTable;
    private DefaultTableModel tableModel;
    private JButton addPetButton, logoutButton;
    private JPanel petGridPanel;

    // Theme colors
    // Theme colors for PetCare Management System
    private final Color PRIMARY_COLOR = new Color(255, 183, 3); // Golden Yellow - Friendly and cheerful
    private final Color SECONDARY_COLOR = new Color(255, 234, 167); // Soft Cream - Warm and calm
    private final Color ACCENT_COLOR = new Color(119, 67, 59); // Deep Brown - Earthy, trustworthy
    private final Color BACKGROUND_COLOR = new Color(255, 250, 240); // Floral White - Soft and cozy
    private final Color TEXT_COLOR = new Color(51, 51, 51); // Dark Gray - Clear and readable

    private int loggedInOwnerId;
    private final SimpleDateFormat dbDateFormat = new SimpleDateFormat("yyyy-MM-dd");
    private final SimpleDateFormat displayDateFormat = new SimpleDateFormat("MMM dd, yyyy");

    public MainUI() {
        setTitle("PetCare Management System");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Set application icon
        ImageIcon icon = new ImageIcon(getClass().getResource("/petcare/paws.png"));
        setIconImage(icon.getImage());

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        createLoginPage();
        createSignUpPage();
        createDashboardPage();

        add(mainPanel);
        cardLayout.show(mainPanel, "Login");

        setVisible(true);
    }

    class BackgroundPanel extends JPanel {
        private Image backgroundImage;

        public BackgroundPanel(String imagePath) {
            try {
                backgroundImage = new ImageIcon(getClass().getResource(imagePath)).getImage();
            } catch (Exception e) {
                backgroundImage = null;
            }
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            } else {
                // Fallback background if image fails to load
                g.setColor(BACKGROUND_COLOR);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        }
    }

    private void createLoginPage() {
        BackgroundPanel loginPanel = new BackgroundPanel("/petcare/login_background.jpg");
        loginPanel.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Create a semi-transparent panel for the form
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        formPanel.setOpaque(false);
        formPanel.setBackground(new Color(255, 255, 255, 200)); // Semi-transparent white

        JLabel titleLabel = new JLabel("PetCare Management System", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 24));
        titleLabel.setForeground(PRIMARY_COLOR);

        JLabel emailLabel = createStyledLabel("Email:");
        emailField = createStyledTextField(20);

        JLabel passwordLabel = createStyledLabel("Password:");
        passwordField = createStyledPasswordField(20);

        loginButton = createStyledButton("Login", PRIMARY_COLOR);
        signUpButton = createStyledButton("Sign Up", SECONDARY_COLOR);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        formPanel.add(titleLabel, gbc);

        gbc.gridy++;
        gbc.gridwidth = 1;
        formPanel.add(emailLabel, gbc);

        gbc.gridx = 1;
        formPanel.add(emailField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(passwordLabel, gbc);

        gbc.gridx = 1;
        formPanel.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(loginButton, gbc);

        gbc.gridx = 1;
        formPanel.add(signUpButton, gbc);

        loginButton.addActionListener(e -> authenticateOwner());
        signUpButton.addActionListener(e -> cardLayout.show(mainPanel, "SignUp"));

        // Add the form panel to the background panel
        loginPanel.add(formPanel);
        mainPanel.add(loginPanel, "Login");
    }

    private void createSignUpPage() {
        BackgroundPanel signUpPanel = new BackgroundPanel("/petcare/login_background.jpg");
        signUpPanel.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Create a semi-transparent panel for the form
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SECONDARY_COLOR, 2),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        formPanel.setOpaque(false);
        formPanel.setBackground(new Color(255, 255, 255, 200)); // Semi-transparent white

        JLabel titleLabel = new JLabel("Create Owner Account", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 24));
        titleLabel.setForeground(SECONDARY_COLOR);

        JLabel nameLabel = createStyledLabel("Full Name:");
        JTextField nameField = createStyledTextField(15);

        JLabel emailLabel = createStyledLabel("Email:");
        JTextField emailField = createStyledTextField(15);

        JLabel phoneLabel = createStyledLabel("Phone:");
        JTextField phoneField = createStyledTextField(15);

        JLabel addressLabel = createStyledLabel("Address:");
        JTextField addressField = createStyledTextField(15);

        JLabel passwordLabel = createStyledLabel("Password:");
        JPasswordField passwordField = createStyledPasswordField(15);

        JButton registerButton = createStyledButton("Register", SECONDARY_COLOR);
        JButton backButton = createStyledButton("Back to Login", PRIMARY_COLOR);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        formPanel.add(titleLabel, gbc);

        gbc.gridy++;
        gbc.gridwidth = 1;
        formPanel.add(nameLabel, gbc);

        gbc.gridx = 1;
        formPanel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(emailLabel, gbc);

        gbc.gridx = 1;
        formPanel.add(emailField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(phoneLabel, gbc);

        gbc.gridx = 1;
        formPanel.add(phoneField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(addressLabel, gbc);

        gbc.gridx = 1;
        formPanel.add(addressField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(passwordLabel, gbc);

        gbc.gridx = 1;
        formPanel.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(registerButton, gbc);

        gbc.gridx = 1;
        formPanel.add(backButton, gbc);

        registerButton.addActionListener(e -> registerOwner(
                nameField.getText(),
                emailField.getText(),
                phoneField.getText(),
                addressField.getText(),
                new String(passwordField.getPassword())));

        backButton.addActionListener(e -> cardLayout.show(mainPanel, "Login"));

        // Add the form panel to the background panel
        signUpPanel.add(formPanel);
        mainPanel.add(signUpPanel, "SignUp");
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("San Francisco", Font.BOLD, 14));
        label.setForeground(TEXT_COLOR);
        return label;
    }

    private JTextField createStyledTextField(int columns) {
        JTextField textField = new JTextField(columns);
        textField.setFont(new Font("San Francisco", Font.PLAIN, 14));
        textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        return textField;
    }

    private JPasswordField createStyledPasswordField(int columns) {
        JPasswordField passwordField = new JPasswordField(columns);
        passwordField.setFont(new Font("San Francisco", Font.PLAIN, 14));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        return passwordField;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                // First paint the background with the button color
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();

                // Then paint the rest of the button
                super.paintComponent(g);
            }
        };

        // Basic styling
        button.setFont(new Font("San Francisco", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false); // Important for custom backgrounds
        button.setOpaque(false); // Important for transparency
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker(), 2),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)));

        // Improved hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            private Color originalColor = bgColor;

            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(originalColor.brighter());
                button.setForeground(Color.WHITE);
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(originalColor);
                button.setForeground(Color.WHITE);
            }

            public void mousePressed(java.awt.event.MouseEvent evt) {
                button.setBackground(originalColor.darker().darker());
            }

            public void mouseReleased(java.awt.event.MouseEvent evt) {
                button.setBackground(originalColor);
            }
        });

        return button;
    }

    private void registerOwner(String name, String email, String phone, String address, String password) {
        String sql = "INSERT INTO owners (name, email, phone, address, password) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.connect();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.setString(3, phone);
            pstmt.setString(4, address);
            pstmt.setString(5, password);

            int rowsInserted = pstmt.executeUpdate();
            if (rowsInserted > 0) {
                JOptionPane.showMessageDialog(this, "Registration successful! You can now log in.");
                cardLayout.show(mainPanel, "Login");
            } else {
                JOptionPane.showMessageDialog(this, "Registration failed. Please try again.");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void createDashboardPage() {
        JPanel dashboardPanel = new JPanel(new BorderLayout(10, 10));
        dashboardPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        dashboardPanel.setBackground(new Color(240, 248, 255)); // Alice blue background

        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        welcomeLabel = new JLabel("Welcome, Owner!", SwingConstants.LEFT);
        welcomeLabel.setFont(new Font("San Francisco", Font.BOLD, 24));
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 20, 10));
        headerPanel.add(welcomeLabel, BorderLayout.WEST);

        // Add pet button
        addPetButton = createStyledButton("+ Add New Pet", new Color(143, 188, 143)); // Dark sea green
        headerPanel.add(addPetButton, BorderLayout.EAST);

        dashboardPanel.add(headerPanel, BorderLayout.NORTH);

        // Main content panel with scroll
        petGridPanel = new JPanel();
        petGridPanel.setLayout(new BoxLayout(petGridPanel, BoxLayout.Y_AXIS));
        petGridPanel.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(petGridPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(new Color(240, 248, 255));
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        dashboardPanel.add(scrollPane, BorderLayout.CENTER);

        // Footer panel
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footerPanel.setOpaque(false);
        logoutButton = createStyledButton("Logout", new Color(220, 20, 60)); // Crimson
        footerPanel.add(logoutButton);
        dashboardPanel.add(footerPanel, BorderLayout.SOUTH);

        addPetButton.addActionListener(e -> addPet());
        logoutButton.addActionListener(e -> cardLayout.show(mainPanel, "Login"));

        mainPanel.add(dashboardPanel, "Dashboard");
    }

    private void authenticateOwner() {
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields");
            return;
        }

        String sql = "SELECT owner_id, name FROM owners WHERE email = ? AND password = ?";
        try (Connection conn = DatabaseConnection.connect();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                loggedInOwnerId = rs.getInt("owner_id");
                welcomeLabel.setText("Welcome, " + rs.getString("name") + "!");

                loadPets(); // Load pets for the logged-in user
                cardLayout.show(mainPanel, "Dashboard");
            } else {
                JOptionPane.showMessageDialog(this, "Invalid email or password");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
        }
    }

    private void loadPets() {
        petGridPanel.removeAll();
        petGridPanel.setLayout(new BoxLayout(petGridPanel, BoxLayout.Y_AXIS));
        petGridPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String sql = "SELECT pet_id, name, species, breed, age FROM pets WHERE owner_id = ?";
        try (Connection conn = DatabaseConnection.connect();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, loggedInOwnerId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                int petId = rs.getInt("pet_id");
                String name = rs.getString("name");
                String species = rs.getString("species");
                String breed = rs.getString("breed");
                int age = rs.getInt("age");

                // Create pet card
                JPanel petCard = createPetCard(petId, name, species, breed, age);
                petGridPanel.add(petCard);
                petGridPanel.add(Box.createRigidArea(new Dimension(0, 10))); // Spacing between cards
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading pets: " + e.getMessage());
        }

        petGridPanel.revalidate();
        petGridPanel.repaint();
    }

    private JPanel createPetCard(int petId, String name, String species, String breed, int age) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        card.setBackground(Color.WHITE);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100)); // Fixed height

        // Left side - Pet icon and basic info
        JPanel leftPanel = new JPanel(new BorderLayout(10, 5));
        leftPanel.setOpaque(false);

        // Pet icon (using emoji for simplicity, or you can use ImageIcon)
        JLabel iconLabel = new JLabel(getSpeciesIcon(species));
        iconLabel.setFont(new Font("San Francisco Emoji", Font.PLAIN, 24));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        iconLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));

        JPanel infoPanel = new JPanel(new GridLayout(0, 1, 0, 5));
        infoPanel.setOpaque(false);

        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(new Font("San Francisco", Font.BOLD, 16));

        JLabel detailsLabel = new JLabel(species + " • " + breed + " • " + age + " years");
        detailsLabel.setFont(new Font("San Francisco", Font.PLAIN, 12));
        detailsLabel.setForeground(Color.GRAY);

        infoPanel.add(nameLabel);
        infoPanel.add(detailsLabel);

        leftPanel.add(iconLabel, BorderLayout.WEST);
        leftPanel.add(infoPanel, BorderLayout.CENTER);

        // Right side - View button
        JButton viewButton = new JButton("View Details");
        viewButton.setFont(new Font("San Francisco", Font.PLAIN, 12));
        viewButton.setBackground(new Color(70, 130, 180)); // Steel blue
        viewButton.setFocusPainted(false);
        viewButton.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        viewButton.addActionListener(e -> showPetDetails(petId));

        // Hover effect
        viewButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                viewButton.setBackground(new Color(100, 150, 200));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                viewButton.setBackground(new Color(70, 130, 180));
            }
        });

        // Add components to card
        card.add(leftPanel, BorderLayout.CENTER);
        card.add(viewButton, BorderLayout.EAST);

        // Make entire card clickable
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                showPetDetails(petId);
            }

            public void mouseEntered(java.awt.event.MouseEvent evt) {
                card.setBackground(new Color(245, 245, 245));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                card.setBackground(Color.WHITE);
            }
        });

        return card;
    }

    private String getSpeciesIcon(String species) {
        return switch (species.toLowerCase()) {
            case "dog" -> "🐕";
            case "cat" -> "🐈";
            case "bird" -> "🦜";
            case "fish" -> "🐠";
            case "rabbit" -> "🐇";
            default -> "🐾";
        };
    }

    private void loadPets(JPanel petGridPanel) {
        petGridPanel.removeAll(); // Clear previous pets
        String sql = "SELECT pet_id, name, species, breed, age, weight FROM pets WHERE owner_id = ?";

        try (Connection conn = DatabaseConnection.connect();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, loggedInOwnerId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                int petId = rs.getInt("pet_id");
                String name = rs.getString("name");
                String species = rs.getString("species");

                // Create pet tile button
                JButton petTile = new JButton("<html><b>" + name + "</b><br/>" + species + "</html>");
                petTile.setPreferredSize(new Dimension(100, 60)); // Smaller size
                petTile.setFont(new Font("San Francisco", Font.PLAIN, 12)); // Adjust font size
                petTile.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1)); // Border for separation
                petTile.setBackground(new Color(230, 230, 250)); // Light Lavender background
                petTile.setFocusPainted(false);

                // Hover effect
                petTile.addMouseListener(new java.awt.event.MouseAdapter() {
                    public void mouseEntered(java.awt.event.MouseEvent evt) {
                        petTile.setBackground(new Color(200, 200, 250)); // Slightly darker on hover
                    }

                    public void mouseExited(java.awt.event.MouseEvent evt) {
                        petTile.setBackground(new Color(230, 230, 250)); // Restore original color
                    }
                });

                petTile.addActionListener(e -> showPetDetails(petId));
                petTile.setPreferredSize(new Dimension(120, 80)); // Adjust tile size
                petTile.setFont(new Font("San Francisco", Font.BOLD, 14)); // Improve text readability
                petTile.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2)); // Darker border
                petTile.setBackground(new Color(240, 248, 255)); // Light blue background
                petTile.setOpaque(true);
                petTile.setFocusPainted(false);

                // Hover effect
                petTile.addMouseListener(new java.awt.event.MouseAdapter() {
                    public void mouseEntered(java.awt.event.MouseEvent evt) {
                        petTile.setBackground(new Color(200, 220, 255)); // Slightly darker blue on hover
                    }

                    public void mouseExited(java.awt.event.MouseEvent evt) {
                        petTile.setBackground(new Color(240, 248, 255)); // Restore original color
                    }
                });

                petGridPanel.add(petTile);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading pets: " + e.getMessage());
        }

        petGridPanel.revalidate();
        petGridPanel.repaint();
    }

    private void showPetDetails(int petId) {
        String sql = "SELECT * FROM pets WHERE pet_id = ?";
        JFrame detailsFrame = new JFrame("Pet Profile");
        detailsFrame.setSize(600, 700);
        detailsFrame.setLayout(new BorderLayout());

        try (Connection conn = DatabaseConnection.connect();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, petId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                // Store pet data for editing
                String[] petData = {
                        rs.getString("name"),
                        rs.getString("species"),
                        rs.getString("breed"),
                        String.valueOf(rs.getInt("age")),
                        String.valueOf(rs.getDouble("weight")),
                        rs.getString("medical_history"),
                        rs.getString("feeding_time_1"),
                        rs.getString("feeding_time_2"),
                        rs.getString("feeding_time_3"),
                        rs.getString("play_time")
                };

                // Main content panel with layered design
                JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
                mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
                mainPanel.setBackground(new Color(245, 245, 245));

                // Header panel with pet name and basic info
                JPanel headerPanel = new JPanel(new BorderLayout(10, 10));
                headerPanel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, PRIMARY_COLOR),
                        BorderFactory.createEmptyBorder(0, 0, 15, 0)));
                headerPanel.setOpaque(false);

                // Pet avatar
                JLabel avatarLabel = new JLabel(getSpeciesIcon(rs.getString("species")), SwingConstants.CENTER);
                avatarLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
                avatarLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 15));

                // Basic info panel
                JPanel infoPanel = new JPanel();
                infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
                infoPanel.setOpaque(false);

                JLabel nameLabel = new JLabel(rs.getString("name"));
                nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
                nameLabel.setForeground(PRIMARY_COLOR);

                JLabel detailsLabel = new JLabel(
                        rs.getString("breed") + " • " +
                                rs.getString("species") + " • " +
                                rs.getInt("age") + " years • " +
                                rs.getDouble("weight") + " kg");
                detailsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                detailsLabel.setForeground(new Color(100, 100, 100));

                infoPanel.add(nameLabel);
                infoPanel.add(Box.createRigidArea(new Dimension(0, 5)));
                infoPanel.add(detailsLabel);

                headerPanel.add(avatarLabel, BorderLayout.WEST);
                headerPanel.add(infoPanel, BorderLayout.CENTER);
                mainPanel.add(headerPanel, BorderLayout.NORTH);

                // Tabbed pane for different sections
                JTabbedPane tabbedPane = new JTabbedPane();
                tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));

                // 1. Basic Info Tab
                JPanel basicInfoTab = new JPanel();
                basicInfoTab.setLayout(new BoxLayout(basicInfoTab, BoxLayout.Y_AXIS));
                basicInfoTab.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
                basicInfoTab.setOpaque(false);

                JPanel medicalPanel = createExpandablePanel(
                        "Medical History",
                        rs.getString("medical_history"),
                        new Color(255, 240, 240));

                JPanel feedingPanel = createExpandablePanel(
                        "Feeding Schedule",
                        getFeedingTimes(rs),
                        new Color(240, 248, 255));

                JPanel playPanel = createExpandablePanel(
                        "Play Time",
                        rs.getString("play_time"),
                        new Color(240, 255, 240));

                basicInfoTab.add(medicalPanel);
                basicInfoTab.add(Box.createRigidArea(new Dimension(0, 10)));
                basicInfoTab.add(feedingPanel);
                basicInfoTab.add(Box.createRigidArea(new Dimension(0, 10)));
                basicInfoTab.add(playPanel);

                tabbedPane.addTab("Basic Info", basicInfoTab);

                // 2. Vaccinations Tab
                DefaultTableModel vaccinesModel = new DefaultTableModel(
                        new Object[] { "Vaccine", "Date", "Notes" }, 0) {
                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return false;
                    }
                };

                JPanel vaccinesTab = createVaccinesTab(petId, vaccinesModel);
                tabbedPane.addTab("Vaccinations", vaccinesTab);

                // 3. Health Records Tab
                DefaultTableModel healthModel = new DefaultTableModel(
                        new Object[] { "Date", "Type", "Description", "Vet" }, 0);

                JPanel healthTab = createHealthTab(petId, healthModel);
                tabbedPane.addTab("Health Records", healthTab);

                mainPanel.add(tabbedPane, BorderLayout.CENTER);

                // Footer with action buttons
                JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
                footerPanel.setOpaque(false);

                JButton editBtn = createStyledButton("✏️ Edit", PRIMARY_COLOR);
                JButton closeBtn = createStyledButton("Close", ACCENT_COLOR);

                editBtn.addActionListener(e -> {
                    editPetDetails(petId, petData, detailsFrame);
                });

                closeBtn.addActionListener(e -> detailsFrame.dispose());

                footerPanel.add(editBtn);
                footerPanel.add(closeBtn);

                mainPanel.add(footerPanel, BorderLayout.SOUTH);

                detailsFrame.add(mainPanel, BorderLayout.CENTER);
                detailsFrame.setLocationRelativeTo(null);
                detailsFrame.setVisible(true);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Error fetching pet details: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createVaccinesTab(int petId, DefaultTableModel model) {
        JPanel vaccinesTab = new JPanel(new BorderLayout());
        vaccinesTab.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        vaccinesTab.setOpaque(false);

        // Load existing vaccinations
        loadVaccinationsData(petId, model);

        JTable vaccinesTable = new JTable(model);
        vaccinesTable.setRowHeight(25);

        // Add Vaccine button
        JButton addBtn = createStyledButton("+ Add Vaccine", SECONDARY_COLOR);
        addBtn.addActionListener(e -> {
            addNewVaccination(petId, model, vaccinesTable);
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(addBtn);

        vaccinesTab.add(new JScrollPane(vaccinesTable), BorderLayout.CENTER);
        vaccinesTab.add(buttonPanel, BorderLayout.SOUTH);

        return vaccinesTab;
    }

    private void loadVaccinationsData(int petId, DefaultTableModel model) {
        model.setRowCount(0); // Clear existing data

        String sql = "SELECT vaccine_name, vaccination_date, notes FROM vaccinations WHERE pet_id = ? ORDER BY vaccination_date DESC";
        try (Connection conn = DatabaseConnection.connect();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, petId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                try {
                    String displayDate = displayDateFormat.format(
                            dbDateFormat.parse(rs.getString("vaccination_date")));
                    model.addRow(new Object[] {
                            rs.getString("vaccine_name"),
                            displayDate,
                            rs.getString("notes")
                    });
                } catch (Exception e) {
                    model.addRow(new Object[] {
                            rs.getString("vaccine_name"),
                            rs.getString("vaccination_date"),
                            rs.getString("notes")
                    });
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Error loading vaccinations: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addNewVaccination(int petId, DefaultTableModel model, JTable table) {
        JDialog dialog = new JDialog();
        dialog.setTitle("Add New Vaccination");
        dialog.setSize(400, 300);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JTextField nameField = new JTextField();
        JTextField dateField = new JTextField(dbDateFormat.format(new Date()));
        JTextArea notesArea = new JTextArea(3, 20);

        formPanel.add(new JLabel("Vaccine Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Date (YYYY-MM-DD):"));
        formPanel.add(dateField);
        formPanel.add(new JLabel("Notes:"));
        formPanel.add(new JScrollPane(notesArea));

        JButton addBtn = createStyledButton("Add", PRIMARY_COLOR);
        JButton cancelBtn = createStyledButton("Cancel", ACCENT_COLOR);

        addBtn.addActionListener(e -> {
            try {
                // Validate date
                Date date = dbDateFormat.parse(dateField.getText());

                // Insert into database
                try (Connection conn = DatabaseConnection.connect();
                        PreparedStatement pstmt = conn.prepareStatement(
                                "INSERT INTO vaccinations (pet_id, vaccine_name, vaccination_date, notes) VALUES (?, ?, ?, ?)")) {

                    pstmt.setInt(1, petId);
                    pstmt.setString(2, nameField.getText());
                    pstmt.setString(3, dbDateFormat.format(date));
                    pstmt.setString(4, notesArea.getText());

                    pstmt.executeUpdate();

                    // Refresh the table
                    loadVaccinationsData(petId, model);

                    dialog.dispose();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Invalid date format. Please use YYYY-MM-DD",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addBtn);
        buttonPanel.add(cancelBtn);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setLocationRelativeTo(null);
        dialog.setVisible(true);
    }

    private JPanel createHealthTab(int petId, DefaultTableModel model) {
        JPanel healthTab = new JPanel(new BorderLayout());
        healthTab.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        healthTab.setOpaque(false);

        // Load existing health records
        loadHealthRecordsData(petId, model);

        JTable healthTable = new JTable(model);
        healthTable.setRowHeight(25);

        // Add Record button
        JButton addBtn = createStyledButton("+ Add Record", SECONDARY_COLOR);
        addBtn.addActionListener(e -> {
            addNewHealthRecord(petId, model, healthTable);
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(addBtn);

        healthTab.add(new JScrollPane(healthTable), BorderLayout.CENTER);
        healthTab.add(buttonPanel, BorderLayout.SOUTH);

        return healthTab;
    }

    private void loadHealthRecordsData(int petId, DefaultTableModel model) {
        model.setRowCount(0); // Clear existing data

        String sql = "SELECT record_date, record_type, description, vet_name FROM health_records WHERE pet_id = ? ORDER BY record_date DESC";
        try (Connection conn = DatabaseConnection.connect();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, petId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                try {
                    String displayDate = displayDateFormat.format(
                            dbDateFormat.parse(rs.getString("record_date")));
                    model.addRow(new Object[] {
                            displayDate,
                            rs.getString("record_type"),
                            rs.getString("description"),
                            rs.getString("vet_name")
                    });
                } catch (Exception e) {
                    model.addRow(new Object[] {
                            rs.getString("record_date"),
                            rs.getString("record_type"),
                            rs.getString("description"),
                            rs.getString("vet_name")
                    });
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Error loading health records: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addNewHealthRecord(int petId, DefaultTableModel model, JTable table) {
        JDialog dialog = new JDialog();
        dialog.setTitle("Add Health Record");
        dialog.setSize(500, 400);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JComboBox<String> typeCombo = new JComboBox<>(
                new String[] { "Checkup", "Vaccination", "Illness", "Injury", "Other" });
        JTextField dateField = new JTextField(dbDateFormat.format(new Date()));
        JTextField vetField = new JTextField();
        JTextArea descriptionArea = new JTextArea(5, 20);

        formPanel.add(new JLabel("Record Type:"));
        formPanel.add(typeCombo);
        formPanel.add(new JLabel("Date (YYYY-MM-DD):"));
        formPanel.add(dateField);
        formPanel.add(new JLabel("Vet Name:"));
        formPanel.add(vetField);
        formPanel.add(new JLabel("Description:"));
        formPanel.add(new JScrollPane(descriptionArea));

        JButton addBtn = createStyledButton("Add", PRIMARY_COLOR);
        JButton cancelBtn = createStyledButton("Cancel", ACCENT_COLOR);

        addBtn.addActionListener(e -> {
            try {
                // Validate date
                Date date = dbDateFormat.parse(dateField.getText());

                // Insert into database
                try (Connection conn = DatabaseConnection.connect();
                        PreparedStatement pstmt = conn.prepareStatement(
                                "INSERT INTO health_records (pet_id, record_type, record_date, description, vet_name) VALUES (?, ?, ?, ?, ?)")) {

                    pstmt.setInt(1, petId);
                    pstmt.setString(2, (String) typeCombo.getSelectedItem());
                    pstmt.setString(3, dbDateFormat.format(date));
                    pstmt.setString(4, descriptionArea.getText());
                    pstmt.setString(5, vetField.getText());

                    pstmt.executeUpdate();

                    // Refresh the table
                    loadHealthRecordsData(petId, model);

                    dialog.dispose();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Invalid date format. Please use YYYY-MM-DD",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addBtn);
        buttonPanel.add(cancelBtn);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setLocationRelativeTo(null);
        dialog.setVisible(true);
    }

    private void editPetDetails(int petId, String[] petData, JFrame parentFrame) {
        JDialog editDialog = new JDialog(parentFrame, "Edit Pet Details", true);
        editDialog.setSize(500, 600);
        editDialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Form fields
        JTextField nameField = new JTextField(petData[0]);
        JTextField speciesField = new JTextField(petData[1]);
        JTextField breedField = new JTextField(petData[2]);
        JTextField ageField = new JTextField(petData[3]);
        JTextField weightField = new JTextField(petData[4]);
        JTextArea medicalArea = new JTextArea(petData[5], 5, 20);
        JTextField feed1Field = new JTextField(petData[6]);
        JTextField feed2Field = new JTextField(petData[7]);
        JTextField feed3Field = new JTextField(petData[8]);
        JTextField playField = new JTextField(petData[9]);

        // Add fields to form
        formPanel.add(createFormField("Name:", nameField));
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        formPanel.add(createFormField("Species:", speciesField));
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        formPanel.add(createFormField("Breed:", breedField));
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        formPanel.add(createFormField("Age:", ageField));
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        formPanel.add(createFormField("Weight (kg):", weightField));
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        formPanel.add(createFormField("Medical History:", new JScrollPane(medicalArea)));
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        formPanel.add(createFormField("Feeding Time 1:", feed1Field));
        formPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        formPanel.add(createFormField("Feeding Time 2:", feed2Field));
        formPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        formPanel.add(createFormField("Feeding Time 3:", feed3Field));
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        formPanel.add(createFormField("Play Time:", playField));

        // Action buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = createStyledButton("Save Changes", PRIMARY_COLOR);
        JButton cancelBtn = createStyledButton("Cancel", ACCENT_COLOR);

        saveBtn.addActionListener(e -> {
            try {
                // Update pet in database
                String updateSql = "UPDATE pets SET name=?, species=?, breed=?, age=?, weight=?, " +
                        "medical_history=?, feeding_time_1=?, feeding_time_2=?, feeding_time_3=?, play_time=? " +
                        "WHERE pet_id=?";

                try (Connection conn = DatabaseConnection.connect();
                        PreparedStatement pstmt = conn.prepareStatement(updateSql)) {

                    pstmt.setString(1, nameField.getText());
                    pstmt.setString(2, speciesField.getText());
                    pstmt.setString(3, breedField.getText());
                    pstmt.setInt(4, Integer.parseInt(ageField.getText()));
                    pstmt.setDouble(5, Double.parseDouble(weightField.getText()));
                    pstmt.setString(6, medicalArea.getText());
                    pstmt.setString(7, feed1Field.getText());
                    pstmt.setString(8, feed2Field.getText());
                    pstmt.setString(9, feed3Field.getText());
                    pstmt.setString(10, playField.getText());
                    pstmt.setInt(11, petId);

                    int rowsUpdated = pstmt.executeUpdate();
                    if (rowsUpdated > 0) {
                        JOptionPane.showMessageDialog(editDialog,
                                "Pet details updated successfully!",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE);
                        editDialog.dispose();
                        parentFrame.dispose(); // Close the details window
                        showPetDetails(petId); // Reopen with updated data
                    }
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(editDialog,
                        "Please enter valid numbers for age and weight",
                        "Input Error",
                        JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(editDialog,
                        "Error updating pet: " + ex.getMessage(),
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> editDialog.dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        editDialog.add(new JScrollPane(formPanel), BorderLayout.CENTER);
        editDialog.add(buttonPanel, BorderLayout.SOUTH);
        editDialog.setLocationRelativeTo(parentFrame);
        editDialog.setVisible(true);
    }

    private JPanel createFormField(String label, JComponent field) {
        JPanel panel = new JPanel(new BorderLayout(10, 5));
        panel.setOpaque(false);

        JLabel jLabel = new JLabel(label);
        jLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        panel.add(jLabel, BorderLayout.WEST);
        panel.add(field, BorderLayout.CENTER);

        return panel;
    }

    // Helper method to create expandable panels
    private JPanel createExpandablePanel(String title, String content, Color bgColor) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker(), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        panel.setBackground(bgColor);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("San Francisco", Font.BOLD, 16));
        panel.add(titleLabel, BorderLayout.NORTH);

        if (content == null || content.trim().isEmpty()) {
            content = "No information available";
        }

        JTextArea contentArea = new JTextArea(content.replaceAll("<[^>]*>", ""));
        contentArea.setEditable(false);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setFont(new Font("San Francisco", Font.PLAIN, 14));
        contentArea.setBackground(bgColor);
        contentArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        panel.add(new JScrollPane(contentArea), BorderLayout.CENTER);

        return panel;
    }

    // ... [Rest of your existing methods remain unchanged] ...
    private String getFeedingTimes(ResultSet rs) throws SQLException {
        StringBuilder feedingTimes = new StringBuilder("<html>");

        String[] feedColumns = { "feeding_time_1", "feeding_time_2", "feeding_time_3" };
        for (String column : feedColumns) {
            String time = rs.getString(column);
            if (time != null && !time.isEmpty()) {
                feedingTimes.append("• ").append(time).append("<br>");
            }
        }

        feedingTimes.append("</html>");
        return feedingTimes.toString();
    }

    private String getVaccinations(int petId) {
        String sql = "SELECT vaccine_name, vaccination_date FROM vaccinations WHERE pet_id = ?";
        StringBuilder vaccinations = new StringBuilder("<html>");

        try (Connection conn = DatabaseConnection.connect();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, petId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                vaccinations.append("• ").append(rs.getString("vaccine_name"))
                        .append(" (").append(rs.getString("vaccination_date")).append(")<br>");
            }
        } catch (SQLException e) {
            return "Error fetching vaccination data";
        }

        vaccinations.append("</html>");
        return vaccinations.length() > 7 ? vaccinations.toString() : "No vaccinations recorded.";
    }

    private JPanel createInfoPanel(String title, String data) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        JLabel label = new JLabel(data);
        label.setFont(new Font("San Francisco", Font.PLAIN, 14));
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    private void addPet() {
        JTextField nameField = new JTextField();
        JTextField speciesField = new JTextField();
        JTextField breedField = new JTextField();
        JTextField ageField = new JTextField();
        JTextField weightField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setFont(new Font("San Francisco", Font.PLAIN, 14));

        JLabel speciesLabel = new JLabel("Species:");
        speciesLabel.setFont(new Font("San Francisco", Font.PLAIN, 14));

        JLabel breedLabel = new JLabel("Breed:");
        breedLabel.setFont(new Font("San Francisco", Font.PLAIN, 14));

        JLabel ageLabel = new JLabel("Age:");
        ageLabel.setFont(new Font("San Francisco", Font.PLAIN, 14));

        JLabel weightLabel = new JLabel("Weight:");
        weightLabel.setFont(new Font("San Francisco", Font.PLAIN, 14));

        panel.add(nameLabel);
        panel.add(nameField);
        panel.add(speciesLabel);
        panel.add(speciesField);
        panel.add(breedLabel);
        panel.add(breedField);
        panel.add(ageLabel);
        panel.add(ageField);
        panel.add(weightLabel);
        panel.add(weightField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add Pet", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION)
            return;

        try {
            String name = nameField.getText();
            String species = speciesField.getText();
            String breed = breedField.getText();
            int age = Integer.parseInt(ageField.getText());
            double weight = Double.parseDouble(weightField.getText());

            if (name.isEmpty() || species.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name and Species are required!", "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            String sql = "INSERT INTO pets (name, species, breed, age, weight, owner_id) VALUES (?, ?, ?, ?, ?, ?)";

            try (Connection conn = DatabaseConnection.connect();
                    PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, name);
                pstmt.setString(2, species);
                pstmt.setString(3, breed);
                pstmt.setInt(4, age);
                pstmt.setDouble(5, weight);
                pstmt.setInt(6, loggedInOwnerId);
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Pet added successfully!", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                loadPets();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Age and Weight must be numbers!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // Set look and feel for better UI
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Run the application
        SwingUtilities.invokeLater(() -> {
            new MainUI();
        });
    }
}