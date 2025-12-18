package main.ui;

import java.awt.*;
import java.awt.event.ActionListener;
import javax.swing.*;

public class AdminDashboard extends JFrame {

    private final Color BG_GRAY = new Color(217, 217, 217);
    private final Color BUTTON_BLUE = new Color(67, 165, 255);
    private final Color TEXT_WHITE = Color.WHITE;

    private String username;
    private JPanel navPanel;
    private JPanel contentPanel;

    public AdminDashboard(String username) {
        this.username = username;

        setTitle("Block-C Attendance - Admin");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_GRAY);

        // === SIDEBAR FIRST (WITH LOGO) ===
        navPanel = new JPanel();
        navPanel.setBackground(new Color(173, 181, 189));
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setPreferredSize(new Dimension(230, getHeight()));
        navPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- LOGO INSIDE SIDEBAR ---
        ImageIcon icon = new ImageIcon(getClass().getResource("/images/sti-logo.png"));
        Image img = icon.getImage().getScaledInstance(190, 115, Image.SCALE_SMOOTH);
        JLabel logoLabel = new JLabel(new ImageIcon(img));
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        navPanel.add(logoLabel);

        // --- NAV BUTTONS ---
        addNavButton("Manage Students", e -> showStudentsPanel());
        addNavButton("Take Daily Attedance", e -> showTakeDailyPanel());
        addNavButton("Track Daily Attendance", e -> showTrackDailyPanel());
        addNavButton("Take Subject Attendance", e -> showTakeSubjectPanel());
        addNavButton("Track Subject Attendance", e -> showTrackSubjectPanel());

        navPanel.add(Box.createVerticalGlue()); // push the logout button to the bottom

        // --- LOGOUT BUTTON ---
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        logoutBtn.setForeground(TEXT_WHITE);
        logoutBtn.setBackground(BUTTON_BLUE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        logoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        logoutBtn.addActionListener(e -> {
            this.setVisible(false);       // hide dashboard
            new LoginUI().setVisible(true); // show login
        });

        navPanel.add(logoutBtn);

        add(navPanel, BorderLayout.WEST);

        // === RIGHT SIDE (HEADER + CONTENT) ===
        JPanel rightPanel = new JPanel(new BorderLayout());

        // --- HEADER ---
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_GRAY);
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        header.setPreferredSize(new Dimension(getWidth(), 70));

        JLabel welcome = new JLabel("Welcome, " + username + "!");
        welcome.setFont(new Font("Nunito", Font.PLAIN, 28));
        welcome.setForeground(Color.BLACK);
        header.add(welcome, BorderLayout.EAST);

        rightPanel.add(header, BorderLayout.NORTH);

        // --- CONTENT PANEL ---
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(BG_GRAY);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        rightPanel.add(contentPanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.CENTER);

        // DEFAULT PANEL
        showStudentsPanel();
    }

    private void addNavButton(String title, ActionListener al) {
        JButton b = new JButton(title);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setForeground(TEXT_WHITE);
        b.setBackground(BUTTON_BLUE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        b.addActionListener(al);

        navPanel.add(Box.createVerticalStrut(15));
        navPanel.add(b);
    }

    private void showTakeDailyPanel() {
        contentPanel.removeAll();
        contentPanel.add(new TakeDailyAttendancePanel(), BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showTrackDailyPanel() {
        contentPanel.removeAll();
        contentPanel.add(new TrackDailyAttendancePanel(), BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showTakeSubjectPanel() {
        contentPanel.removeAll();
        contentPanel.add(new TakeSubjectAttendancePanel(), BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showTrackSubjectPanel() {
        contentPanel.removeAll();
        contentPanel.add(new TrackSubjectAttendancePanel(), BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showStudentsPanel() {
        contentPanel.removeAll();
        contentPanel.add(new StudentsPanel(), BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
}
