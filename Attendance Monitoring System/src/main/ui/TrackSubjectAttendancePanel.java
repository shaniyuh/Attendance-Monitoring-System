package main.ui;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Date;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import main.dao.StudentDAO;
import main.dao.SubjectAttendanceDAO;
import main.dao.SubjectDAO;
import main.model.Student;
import main.model.Subject;
import main.model.SubjectAttendance;

public class TrackSubjectAttendancePanel extends JPanel {

    private JComboBox<String> cbBlock;
    private JComboBox<Integer> cbYear;
    private JComboBox<Integer> cbMonth;
    private JComboBox<Integer> cbDay;
    private JComboBox<Subject> cbSubject;
    private JButton btnLoadSubjects;
    private JButton btnLoadRecords;

    private JTable table;
    private TrackTableModel tableModel;

    private final StudentDAO studentDAO = new StudentDAO();
    private final SubjectDAO subjectDAO = new SubjectDAO();
    private final SubjectAttendanceDAO saDAO = new SubjectAttendanceDAO();

    private static final Map<DayOfWeek, List<String>> SCHEDULE = new HashMap<>();
    static {
        SCHEDULE.put(DayOfWeek.MONDAY, Arrays.asList(
                "Rizal Life and Works (10:30 AM - 12:00 PM)",
                "Readings in Philippine History (12:00 PM - 1:30 PM)",
                "Object Oriented Programming (5:30 PM - 7:30 PM)"
        ));
        SCHEDULE.put(DayOfWeek.TUESDAY, Arrays.asList(
                "Human Computer Interaction (11:30 AM - 1:30 PM)",
                "Platform Technology (1:30 PM - 3:30 PM)",
                "Data Structure and Algorithms (4:30 PM - 6:30 PM)"
        ));
        SCHEDULE.put(DayOfWeek.WEDNESDAY, Collections.emptyList());
        SCHEDULE.put(DayOfWeek.THURSDAY, Arrays.asList(
                "Rizal Life and Works (10:30 AM - 12:00 PM)",
                "Readings in Philippine History (12:00 PM - 1:30 PM)",
                "PATHFIT (1:30 PM - 3:30 PM)",
                "Object Oriented Programming (5:30 PM - 7:30 PM)"
        ));
        SCHEDULE.put(DayOfWeek.FRIDAY, Arrays.asList(
                "Human Computer Interaction (1:30 PM - 3:00 PM)",
                "Platform Technology (3:00 PM - 4:30 PM)"
        ));
        SCHEDULE.put(DayOfWeek.SATURDAY, Arrays.asList(
                "Data Structure and Algorithms (7:30 AM - 9:30 AM)",
                "Platform Technology (10:30 AM - 1:30 PM)"
        ));
        SCHEDULE.put(DayOfWeek.SUNDAY, Collections.emptyList());
    }

    private static final Color BLUE = new Color(67, 165, 255);
    private static final Color WHITE = Color.WHITE;

    public TrackSubjectAttendancePanel() {
        setLayout(new BorderLayout(8,8));
        setBackground(WHITE);

        // ================================
        // TITLE
        // ================================
        JLabel title = new JLabel("Track Subject Attendance");
        title.setFont(new Font("Nunito", Font.BOLD, 20));
        title.setOpaque(true);
        title.setBackground(Color.decode("#ced4da"));
        title.setForeground(Color.BLACK);
        title.setBorder(BorderFactory.createEmptyBorder(6,6,6,6));

        JPanel headerWrapper = new JPanel(new BorderLayout());
        headerWrapper.setBackground(WHITE);
        headerWrapper.add(title, BorderLayout.NORTH);

        // ================================
        // TOP CONTROLS
        // ================================
        Dimension comboSize = new Dimension(100, 28);
        Dimension btnSize = new Dimension(160, 35);

        // Row 1: block/year/month/day/load subjects
        JPanel firstRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        firstRow.setBackground(WHITE);

        cbBlock = new JComboBox<>(new String[]{"Block-C"});
        cbBlock.setPreferredSize(comboSize);
        firstRow.add(new JLabel("Block:"));
        firstRow.add(cbBlock);

        int currentYear = LocalDate.now().getYear();
        cbYear = new JComboBox<>();
        for (int y = currentYear - 1; y <= currentYear + 1; y++) cbYear.addItem(y);
        cbYear.setSelectedItem(currentYear);
        cbYear.setPreferredSize(comboSize);
        cbYear.addActionListener(e -> adjustDays());
        firstRow.add(new JLabel("Year:"));
        firstRow.add(cbYear);

        cbMonth = new JComboBox<>();
        for (int m = 1; m <= 12; m++) cbMonth.addItem(m);
        cbMonth.setSelectedItem(LocalDate.now().getMonthValue());
        cbMonth.setPreferredSize(comboSize);
        cbMonth.addActionListener(e -> adjustDays());
        firstRow.add(new JLabel("Month:"));
        firstRow.add(cbMonth);

        cbDay = new JComboBox<>();
        adjustDays();
        cbDay.setSelectedItem(LocalDate.now().getDayOfMonth());
        cbDay.setPreferredSize(comboSize);
        firstRow.add(new JLabel("Day:"));
        firstRow.add(cbDay);

        btnLoadSubjects = new JButton("Enumerate Subjects");
        btnLoadSubjects.setPreferredSize(btnSize);
        btnLoadSubjects.setBackground(BLUE);
        btnLoadSubjects.setForeground(WHITE);
        btnLoadSubjects.setFocusPainted(false);
        btnLoadSubjects.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLoadSubjects.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLoadSubjects.addActionListener(this::onEnumerateSubjects);
        firstRow.add(btnLoadSubjects);

        // Row 2: subject selection + load records
        JPanel secondRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        secondRow.setBackground(WHITE);

        cbSubject = new JComboBox<>();
        cbSubject.setPreferredSize(new Dimension(310, 35));
        cbSubject.setEnabled(false);
        cbSubject.setRenderer(new SubjectListCellRenderer());
        secondRow.add(new JLabel("Subject:"));
        secondRow.add(cbSubject);

        btnLoadRecords = new JButton("Load Records");
        btnLoadRecords.setPreferredSize(btnSize);
        btnLoadRecords.setBackground(BLUE);
        btnLoadRecords.setForeground(WHITE);
        btnLoadRecords.setFocusPainted(false);
        btnLoadRecords.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLoadRecords.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLoadRecords.addActionListener(this::onLoadRecords);
        secondRow.add(btnLoadRecords);

        JPanel topStack = new JPanel(new BorderLayout());
        topStack.setBackground(WHITE);
        topStack.add(firstRow, BorderLayout.NORTH);
        topStack.add(secondRow, BorderLayout.SOUTH);

        headerWrapper.add(topStack, BorderLayout.SOUTH);
        add(headerWrapper, BorderLayout.NORTH);

        // ================================
        // TABLE
        // ================================
        tableModel = new TrackTableModel(new ArrayList<>());
        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 15));
        header.setBackground(BLUE);
        header.setForeground(WHITE);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer());

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void adjustDays() {
        int year = (Integer) cbYear.getSelectedItem();
        int month = (Integer) cbMonth.getSelectedItem();
        int max = YearMonth.of(year, month).lengthOfMonth();
        cbDay.removeAllItems();
        for (int d = 1; d <= max; d++) cbDay.addItem(d);
    }

    private LocalDate getValidDate() {
        try {
            return LocalDate.of((Integer) cbYear.getSelectedItem(), (Integer) cbMonth.getSelectedItem(), (Integer) cbDay.getSelectedItem());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid date selected");
            return null;
        }
    }

    private void onEnumerateSubjects(ActionEvent ev) {
        LocalDate date = getValidDate();
        if (date == null) return;

        DayOfWeek dow = date.getDayOfWeek();
        List<String> scheduledNames = SCHEDULE.getOrDefault(dow, Collections.emptyList());

        cbSubject.removeAllItems();

        if (scheduledNames.isEmpty()) {
            cbSubject.addItem(null);
            cbSubject.setEnabled(false);
            JOptionPane.showMessageDialog(this, "No scheduled subjects for " + dow);
            return;
        }

        List<Subject> available = new ArrayList<>();
        for (String name : scheduledNames) {
            try {
                Subject s = subjectDAO.findByName(name);
                if (s != null) available.add(s);
            } catch (SQLException ex) { ex.printStackTrace(); }
        }

        if (available.isEmpty()) {
            cbSubject.addItem(null);
            cbSubject.setEnabled(false);
            JOptionPane.showMessageDialog(this, "No scheduled subjects found in DB for " + dow);
            return;
        }

        cbSubject.setEnabled(true);
        for (Subject s : available) cbSubject.addItem(s);
    }

    private void onLoadRecords(ActionEvent ev) {
        Subject subject = (Subject) cbSubject.getSelectedItem();
        if (subject == null) {
            JOptionPane.showMessageDialog(this, "Please select a subject that exists in the database.");
            return;
        }

        LocalDate date = getValidDate();
        if (date == null) return;

        String block = (String) cbBlock.getSelectedItem();

        try {
            List<Student> students = studentDAO.findAllByBlock(block);
            List<SubjectAttendance> records = saDAO.findBySubjectAndDate(subject.getId(), date);

            Map<Integer, String> statusMap = new HashMap<>();
            if (records != null) {
                for (SubjectAttendance r : records) statusMap.put(r.getStudentId(), r.getStatus());
            }

            List<TrackRow> rows = new ArrayList<>();
            for (Student st : students) {
                String status = statusMap.getOrDefault(st.getId(), "no record");
                rows.add(new TrackRow(st.getStudentNumber(), st.getFullName(), status));
            }

            tableModel.setRows(rows);

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load records: " + ex.getMessage());
        }
    }

    // --- Table model + helper classes ---
    private static class TrackRow {
        final String studentNumber;
        final String fullName;
        final String status;
        TrackRow(String studentNumber, String fullName, String status) {
            this.studentNumber = studentNumber;
            this.fullName = fullName;
            this.status = status;
        }
    }

    private static class TrackTableModel extends AbstractTableModel {
        private final String[] cols = {"Student ID", "Full Name", "Status"};
        private List<TrackRow> rows = new ArrayList<>();

        public TrackTableModel(List<TrackRow> rows) { setRows(rows); }
        public void setRows(List<TrackRow> rows) { this.rows = rows != null ? rows : new ArrayList<>(); fireTableDataChanged(); }

        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int col) { return cols[col]; }
        @Override public Class<?> getColumnClass(int col) { return String.class; }
        @Override public boolean isCellEditable(int row, int col) { return false; }
        @Override public Object getValueAt(int row, int col) {
            TrackRow r = rows.get(row);
            return switch (col) {
                case 0 -> r.studentNumber;
                case 1 -> r.fullName;
                case 2 -> r.status;
                default -> null;
            };
        }
    }

    private static class SubjectListCellRenderer extends DefaultListCellRenderer {
        @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            if (value == null) return super.getListCellRendererComponent(list, "-- no subject --", index, isSelected, cellHasFocus);
            Subject s = (Subject) value;
            return super.getListCellRendererComponent(list, s.getName(), index, isSelected, cellHasFocus);
        }
    }
}
