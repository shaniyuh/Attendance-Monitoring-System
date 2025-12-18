package main.ui;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.*;
import main.dao.DailyAttendanceDAO;
import main.dao.StudentDAO;
import main.model.DailyAttendance;
import main.model.Student;

public class TakeDailyAttendancePanel extends JPanel {

    private JComboBox<String> cbBlock;
    private JComboBox<Integer> cbYear;
    private JComboBox<Integer> cbMonth;
    private JComboBox<Integer> cbDay;
    private JButton btnLoad;
    private JButton btnSave;

    private JTable table;
    private StudentTableModel tableModel;

    private StudentDAO studentDAO = new StudentDAO();
    private DailyAttendanceDAO dailyDAO = new DailyAttendanceDAO();

    public TakeDailyAttendancePanel() {

        setLayout(new BorderLayout(8, 8));
        setBackground(Color.WHITE);

        // ================================
        // TITLE
        // ================================
        JLabel title = new JLabel("Take Daily Attendance");
        title.setFont(new Font("Nunito", Font.BOLD, 20));
        title.setOpaque(true);
        title.setBackground(Color.decode("#ced4da"));
        title.setForeground(Color.BLACK);
        title.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        JPanel headerWrapper = new JPanel(new BorderLayout());
        headerWrapper.setBackground(Color.WHITE);
        headerWrapper.add(title, BorderLayout.NORTH);

        // ================================
        // TOP FILTER BAR (fixed sizes)
        // ================================
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(Color.WHITE);

        Dimension comboSize = new Dimension(100, 28);
        Dimension btnSize = new Dimension(130, 32);
        // Block
        cbBlock = new JComboBox<>(new String[]{"Block-C"});
        cbBlock.setPreferredSize(comboSize);
        top.add(new JLabel("Block:"));
        top.add(cbBlock);

        // Year
        int currentYear = LocalDate.now().getYear();
        cbYear = new JComboBox<>();
        for (int y = currentYear - 1; y <= currentYear + 1; y++) cbYear.addItem(y);
        cbYear.setSelectedItem(currentYear);
        cbYear.setPreferredSize(comboSize);
        top.add(new JLabel("Year:"));
        top.add(cbYear);

        // Month
        cbMonth = new JComboBox<>();
        for (int m = 1; m <= 12; m++) cbMonth.addItem(m);
        cbMonth.setSelectedItem(LocalDate.now().getMonthValue());
        cbMonth.setPreferredSize(comboSize);
        top.add(new JLabel("Month:"));
        top.add(cbMonth);

        // Day
        cbDay = new JComboBox<>();
        for (int d = 1; d <= 31; d++) cbDay.addItem(d);
        cbDay.setSelectedItem(LocalDate.now().getDayOfMonth());
        cbDay.setPreferredSize(comboSize);
        top.add(new JLabel("Day:"));
        top.add(cbDay);

        // Load button (copied style)
        btnLoad = new JButton("Load Students");
        btnLoad.setPreferredSize(btnSize);
        btnLoad.setBackground(new Color(67, 165, 255));
        btnLoad.setForeground(Color.WHITE);
        btnLoad.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLoad.setFocusPainted(false);
        btnLoad.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLoad.addActionListener(this::onLoad);
        btnLoad.addActionListener(this::onLoad);
        top.add(btnLoad);

        headerWrapper.add(top, BorderLayout.SOUTH);
        add(headerWrapper, BorderLayout.NORTH);

        // ================================
        // TABLE SETUP
        // ================================
        tableModel = new StudentTableModel(new ArrayList<>());
        table = new JTable(tableModel);

        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setGridColor(Color.LIGHT_GRAY);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 15));
        header.setBackground(new Color(67, 165, 255));
        header.setForeground(Color.WHITE);

        // Remove alternating row colors
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer());
        table.setDefaultRenderer(Boolean.class, new DefaultTableCellRenderer());

        table.getColumnModel().getColumn(2).setCellRenderer(new CenteredBooleanRenderer());

        add(new JScrollPane(table), BorderLayout.CENTER);

        // ================================
        // SAVE BUTTON
        // ================================
        btnSave = new JButton("Save Attendance");
        styleBlueButton(btnSave);
        btnSave.addActionListener(this::onSave);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(Color.WHITE);
        bottom.add(btnSave);

        add(bottom, BorderLayout.SOUTH);
    }

    // ================================
    // BLUE BUTTON STYLE
    // ================================
    private void styleBlueButton(JButton btn) {
        btn.setBackground(new Color(67, 165, 255));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setPreferredSize(new Dimension(160, 35));
        btn.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // ================================
    // LOAD STUDENTS
    // ================================
    private void onLoad(ActionEvent e) {

        String block = (String) cbBlock.getSelectedItem();

        LocalDate date;
        try {
            date = LocalDate.of(
                    (Integer) cbYear.getSelectedItem(),
                    (Integer) cbMonth.getSelectedItem(),
                    (Integer) cbDay.getSelectedItem()
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid date selected");
            return;
        }

        try {
            if (dailyDAO.recordExists(block, date)) {
                JOptionPane.showMessageDialog(this,
                        "Attendance already recorded for " + date + " (" + block + ")",
                        "Duplicate",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            List<Student> students = studentDAO.findAllByBlock(block);
            tableModel.setStudents(students);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load students: " + ex.getMessage());
        }
    }

    // ================================
    // SAVE ATTENDANCE
    // ================================
    private void onSave(ActionEvent e) {

        LocalDate date = LocalDate.of(
                (Integer) cbYear.getSelectedItem(),
                (Integer) cbMonth.getSelectedItem(),
                (Integer) cbDay.getSelectedItem()
        );

        List<DailyAttendance> entries = new ArrayList<>();

        for (int i = 0; i < tableModel.getRowCount(); i++) {

            Student student = tableModel.getStudentAt(i);
            boolean absent = (boolean) tableModel.getValueAt(i, 2);

            DailyAttendance da = new DailyAttendance();
            da.setStudentId(student.getId());
            da.setAttendanceDate(Date.valueOf(date));
            da.setStatus(absent ? "absent" : "present");

            entries.add(da);
        }

        try {
            dailyDAO.saveAll(entries);
            JOptionPane.showMessageDialog(this, "Attendance saved successfully!");
            tableModel.setStudents(new ArrayList<>());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to save attendance: " + ex.getMessage());
        }
    }

    // ================================
    // TABLE MODEL
    // ================================
    private static class StudentTableModel extends AbstractTableModel {

        private final String[] cols = {"Student ID", "Full Name", "Absent"};
        private List<Student> students = new ArrayList<>();
        private List<Boolean> absent = new ArrayList<>();

        public StudentTableModel(List<Student> students) {
            setStudents(students);
        }

        public void setStudents(List<Student> students) {
            this.students = students;
            this.absent = new ArrayList<>();

            for (int i = 0; i < students.size(); i++)
                absent.add(false);

            fireTableDataChanged();
        }

        public Student getStudentAt(int row) {
            return students.get(row);
        }

        @Override public int getRowCount() { return students.size(); }

        @Override public int getColumnCount() { return cols.length; }

        @Override public String getColumnName(int col) { return cols[col]; }

        @Override public Class<?> getColumnClass(int col) { return col == 2 ? Boolean.class : String.class; }

        @Override public boolean isCellEditable(int row, int col) { return col == 2; }

        @Override
        public Object getValueAt(int row, int col) {
            Student s = students.get(row);
            switch (col) {
                case 0: return s.getStudentNumber();
                case 1: return s.getFullName();
                case 2: return absent.get(row);
            }
            return null;
        }

        @Override
        public void setValueAt(Object value, int row, int col) {
            if (col == 2) {
                absent.set(row, (Boolean) value);
                fireTableCellUpdated(row, col);
            }
        }
    }

    // ================================
    // CHECKBOX CENTER RENDERER
    // ================================
    private static class CenteredBooleanRenderer extends JCheckBox implements TableCellRenderer {
        public CenteredBooleanRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {

            setSelected(value != null && (Boolean) value);
            setBackground(Color.WHITE);
            return this;
        }
    }
}
