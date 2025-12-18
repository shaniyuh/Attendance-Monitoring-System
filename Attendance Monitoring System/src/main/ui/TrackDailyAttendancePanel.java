package main.ui;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import main.dao.DailyAttendanceDAO;

public class TrackDailyAttendancePanel extends JPanel {

    private JComboBox<String> cbBlock;
    private JComboBox<Integer> cbYear;
    private JComboBox<Integer> cbMonth;
    private JComboBox<Integer> cbDay;
    private JButton btnLoad;

    private JTable table;
    private DefaultTableModel tableModel;

    private DailyAttendanceDAO dailyDAO = new DailyAttendanceDAO();

    private static final Color BLUE = new Color(67, 165, 255);
    private static final Color WHITE = Color.WHITE;

    public TrackDailyAttendancePanel() {
        setLayout(new BorderLayout(8, 8));
        setBackground(Color.WHITE);
        

        // ======================
        // TITLE LABEL
        // ======================
        JLabel title = new JLabel("Track Daily Attendance");
        title.setFont(new Font("Nunito", Font.BOLD, 20));
        title.setOpaque(true);
        title.setBackground(Color.decode("#ced4da")); // same background as Students panel
        title.setForeground(Color.BLACK);            // font color black
        title.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        // ======================
// TOP FILTER BAR
// ======================
JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));

// Set preferred size for combo boxes
Dimension comboSize = new Dimension(100, 28); // adjust width and height
Dimension loadBtnSize = new Dimension(140, 32); // bigger button

cbBlock = new JComboBox<>(new String[]{"Block-C"});
cbBlock.setPreferredSize(comboSize);
top.add(new JLabel("Block:"));
top.add(cbBlock);

int currentYear = LocalDate.now().getYear();
cbYear = new JComboBox<>();
for (int y = currentYear - 1; y <= currentYear + 1; y++) cbYear.addItem(y);
cbYear.setSelectedItem(currentYear);
cbYear.setPreferredSize(comboSize);
top.add(new JLabel("Year:"));
top.add(cbYear);

cbMonth = new JComboBox<>();
for (int m = 1; m <= 12; m++) cbMonth.addItem(m);
cbMonth.setSelectedItem(LocalDate.now().getMonthValue());
cbMonth.setPreferredSize(comboSize);
top.add(new JLabel("Month:"));
top.add(cbMonth);

cbDay = new JComboBox<>();
for (int d = 1; d <= 31; d++) cbDay.addItem(d);
cbDay.setSelectedItem(LocalDate.now().getDayOfMonth());
cbDay.setPreferredSize(comboSize);
top.add(new JLabel("Day:"));
top.add(cbDay);

// Resize Load button
btnLoad = new JButton("Load Records");
btnLoad.setPreferredSize(loadBtnSize);
btnLoad.setBackground(new Color(67, 165, 255));
btnLoad.setForeground(Color.WHITE);
btnLoad.setFocusPainted(false);
btnLoad.setFont(new Font("Segoe UI", Font.BOLD, 14));
btnLoad.setCursor(new Cursor(Cursor.HAND_CURSOR));
btnLoad.addActionListener(this::onLoad);
top.add(btnLoad);


        // ======================
        // WRAPPER PANEL for TITLE + TOP FILTER
        // ======================
        JPanel headerWrapper = new JPanel(new BorderLayout());
        headerWrapper.setBackground(Color.WHITE);
        headerWrapper.add(title, BorderLayout.NORTH);
        headerWrapper.add(top, BorderLayout.SOUTH);

        add(headerWrapper, BorderLayout.NORTH); // add wrapper to NORTH

        // ======================
        // TABLE SETUP
        // ======================
        String[] cols = {"Student ID", "Full Name", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setGridColor(Color.LIGHT_GRAY);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 15));
        header.setBackground(BLUE);
        header.setForeground(WHITE);


        add(new JScrollPane(table), BorderLayout.CENTER); // table must be in CENTER

        // ======================
        // LOAD BUTTON ACTION
        // ======================
        btnLoad.addActionListener(this::onLoad);
    }

    private void onLoad(ActionEvent e) {
        // ======================
        // DATABASE LOGIC - UNTOUCHED
        // ======================
        String block = (String) cbBlock.getSelectedItem();

        int y = (Integer) cbYear.getSelectedItem();
        int m = (Integer) cbMonth.getSelectedItem();
        int d = (Integer) cbDay.getSelectedItem();

        LocalDate date;
        try {
            date = LocalDate.of(y, m, d);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid date.");
            return;
        }

        try {
            List<Object[]> rows = dailyDAO.findAttendanceByDate(block, date);

            tableModel.setRowCount(0); // clear table

            for (Object[] row : rows) {
                tableModel.addRow(row);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load records: " + ex.getMessage());
        }
    }

    // ======================
    // ALTERNATING ROW COLORS + HOVER
    // ======================
    private static class AlternatingRowRenderer extends DefaultTableCellRenderer {
        private final Color lightBlue = new Color(227, 242, 253);
        private final Color hoverBlue = new Color(187, 222, 251);

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                      boolean isSelected, boolean hasFocus,
                                                      int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (isSelected) {
                c.setBackground(hoverBlue);
            } else {
                c.setBackground(row % 2 == 0 ? Color.WHITE : lightBlue);
            }
            return c;
        }
    }
}
