package main.ui;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;

public class LoginUI extends JFrame {

    private JTextField txtUser;
    private JPasswordField txtPass;
    private JButton btnLogin;
    private JLabel lblStatus;
    private LoginController controller;

    public LoginUI() {
        setTitle("Attendance Management System");
        setSize(900, 550);
        setResizable(false);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        int leftMargin = 80;  
        int fieldWidth = 300; 
        int labelHeight = 20;
        int fieldHeight = 35;

        // ------------------------
        // LEFT IMAGE PANEL
        // ------------------------
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setPreferredSize(new Dimension(450, 550));

        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/images/login.png"));
            Image scaled = icon.getImage().getScaledInstance(450, 550, Image.SCALE_DEFAULT);
            JLabel imgLabel = new JLabel(new ImageIcon(scaled));
            leftPanel.add(imgLabel, BorderLayout.CENTER);
        } catch (Exception e) {
            leftPanel.setBackground(Color.GRAY);
            leftPanel.add(new JLabel("Image Not Found", SwingConstants.CENTER), BorderLayout.CENTER);
        }

        // ------------------------
        // RIGHT FORM PANEL
        // ------------------------
        JPanel rightPanel = new JPanel();
        rightPanel.setPreferredSize(new Dimension(450, 550));
        rightPanel.setBackground(new Color(217, 217, 217));
        rightPanel.setLayout(null);

        JLabel lblTitle = new JLabel("ADMIN LOGIN");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblTitle.setForeground(new Color(0, 120, 255));
        lblTitle.setBounds(115, 50, 300, 40);    
        rightPanel.add(lblTitle);

        // Username
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblUser.setBounds(leftMargin, 130, 100, labelHeight);
        rightPanel.add(lblUser);

        txtUser = new JTextField();
        txtUser.setBounds(leftMargin, 155, fieldWidth, fieldHeight);
        txtUser.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        rightPanel.add(txtUser);

        // Password
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblPass.setBounds(leftMargin, 215, 100, labelHeight);
        rightPanel.add(lblPass);

        txtPass = new JPasswordField();
        txtPass.setBounds(leftMargin, 240, fieldWidth, fieldHeight);
        txtPass.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        rightPanel.add(txtPass);

        // Login Button
        btnLogin = new JButton("Login");
        btnLogin.setBounds(leftMargin, 310, 100, 35);
        btnLogin.setFocusPainted(false);
        btnLogin.setBackground(new Color(0, 120, 255));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 16));
        rightPanel.add(btnLogin);

        // Status Label
        lblStatus = new JLabel("", SwingConstants.LEFT);
        lblStatus.setBounds(leftMargin, 360, fieldWidth, 30);
        lblStatus.setForeground(Color.RED);
        rightPanel.add(lblStatus);

        // ------------------------
        // Add panels to frame
        // ------------------------
        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);

        // ------------------------
        // Initialize controller
        // ------------------------
        controller = new LoginController(this);

        btnLogin.addActionListener(e -> {
            btnLogin.setEnabled(false);
            lblStatus.setText("Checking credentials...");
            controller.handleLogin(txtUser.getText().trim(), new String(txtPass.getPassword()));
        });

        getRootPane().setDefaultButton(btnLogin);

        // Window closing
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                dispose();
                System.exit(0);
            }
        });
    }

    // Called by controller on login success
    public void onLoginSuccess(String username) {
        SwingUtilities.invokeLater(() -> {
            lblStatus.setText("");
            dispose();
            // Open the updated AdminDashboard with proper Logout button
            AdminDashboard dashboard = new AdminDashboard(username);
            dashboard.setLocationRelativeTo(null); // center on screen
            dashboard.setVisible(true);
        });
    }

    // Called by controller on login failure
    public void onLoginFailed(String message) {
        SwingUtilities.invokeLater(() -> {
            lblStatus.setText(message);
            btnLogin.setEnabled(true);
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginUI().setVisible(true));
    }
}
