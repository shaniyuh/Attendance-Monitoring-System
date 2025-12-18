package main.ui;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Date;
import java.sql.SQLException;
import java.time.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import main.dao.StudentDAO;
import main.dao.SubjectAttendanceDAO;
import main.dao.SubjectDAO;
import main.model.Student;
import main.model.Subject;
import main.model.SubjectAttendance;

public class TakeSubjectAttendancePanel extends JPanel {

    private JComboBox<String> cbBlock;
    private JComboBox<Integer> cbYear;
    private JComboBox<Integer> cbMonth;
    private JComboBox<Integer> cbDay;
    private JComboBox<String> cbSubject;
    private JButton btnLoadSubjects;
    private JButton btnLoadStudents;
    private JButton btnSave;

    private JTable table;
    private SubjectStudentTableModel tableModel;

    private final StudentDAO studentDAO = new StudentDAO();
    private final SubjectDAO subjectDAO = new SubjectDAO();
    private final SubjectAttendanceDAO saDAO = new SubjectAttendanceDAO();

    // Hard-coded schedule for Block-C (converted to standard time)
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

    public TakeSubjectAttendancePanel() {
        setLayout(new BorderLayout(8, 8));
        setBackground(Color.WHITE);

        // ================================
        // TITLE (styled like your other panel)
        // ================================
        JLabel title = new JLabel("Take Subject Attendance");
        title.setFont(new Font("Nunito", Font.BOLD, 20));
        title.setOpaque(true);
        title.setBackground(Color.decode("#ced4da"));
        title.setForeground(Color.BLACK);
        title.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        // header wrapper will contain title and the top controls (stacked)
        JPanel headerWrapper = new JPanel(new BorderLayout());
        headerWrapper.setBackground(Color.WHITE);
        headerWrapper.add(title, BorderLayout.NORTH);

        // ================================
        // TOP CONTROLS - First row: Block Year Month Day Load Subjects
        // ================================
        JPanel firstRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        firstRow.setBackground(Color.WHITE);

        Dimension comboSize = new Dimension(100, 28);
        Dimension btnSize = new Dimension(160, 35);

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

        btnLoadSubjects = new JButton("Load Subjects");
        btnLoadSubjects.setPreferredSize(btnSize);
        btnLoadSubjects.setBackground(BLUE);
        btnLoadSubjects.setForeground(WHITE);
        btnLoadSubjects.setFocusPainted(false);
        btnLoadSubjects.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLoadSubjects.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLoadSubjects.addActionListener(this::onLoadSubjects);
        firstRow.add(btnLoadSubjects);

        // ================================
        // Second row: Subject (combo) + Load Students button (separate row)
        // ================================
        JPanel secondRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        secondRow.setBackground(Color.WHITE);

        cbSubject = new JComboBox<>();
        cbSubject.setPreferredSize(new Dimension(310, 35)); // option B: same size as other combos
        cbSubject.setEnabled(false);
        secondRow.add(new JLabel("Subject:"));
        secondRow.add(cbSubject);

        btnLoadStudents = new JButton("Load Students");
        btnLoadStudents.setPreferredSize(btnSize);
        btnLoadStudents.setBackground(BLUE);
        btnLoadStudents.setForeground(WHITE);
        btnLoadStudents.setFocusPainted(false);
        btnLoadStudents.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLoadStudents.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLoadStudents.addActionListener(this::onLoadStudents);
        secondRow.add(btnLoadStudents);

        // combine rows into a single top panel stacked vertically
        JPanel topStack = new JPanel(new BorderLayout());
        topStack.setBackground(Color.WHITE);
        topStack.add(firstRow, BorderLayout.NORTH);
        topStack.add(secondRow, BorderLayout.SOUTH);

        headerWrapper.add(topStack, BorderLayout.SOUTH);

        add(headerWrapper, BorderLayout.NORTH);

        // ================================
        // TABLE
        // ================================
        tableModel = new SubjectStudentTableModel(new ArrayList<>());
        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // center checkbox renderer for absent column
        table.getColumnModel().getColumn(2).setCellRenderer(new CenteredBooleanRenderer());

        // table header styling
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 15));
        header.setBackground(BLUE);
        header.setForeground(WHITE);

        // plain rows (no alternating colors)
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer());
        table.setDefaultRenderer(Boolean.class, new DefaultTableCellRenderer());

        add(new JScrollPane(table), BorderLayout.CENTER);

        // ================================
        // SAVE BUTTON (bottom)
        // ================================
        btnSave = new JButton("Save Subject Attendance");
        btnSave.setPreferredSize(new Dimension(180, 35));
        btnSave.setBackground(BLUE);
        btnSave.setForeground(WHITE);
        btnSave.setFocusPainted(false);
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSave.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSave.addActionListener(this::onSave);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(Color.WHITE);
        bottom.add(btnSave);
        add(bottom, BorderLayout.SOUTH);
    }

    // Adjust days when month/year changes
    private void adjustDays() {
        int year = (Integer) cbYear.getSelectedItem();
        int month = (Integer) cbMonth.getSelectedItem();

        int max = YearMonth.of(year, month).lengthOfMonth();

        cbDay.removeAllItems();
        for (int d = 1; d <= max; d++) cbDay.addItem(d);
    }

    // Load subjects for chosen date
    private void onLoadSubjects(ActionEvent ev) {
        LocalDate date = getValidDate();
        if (date == null) return;

        DayOfWeek dow = date.getDayOfWeek();
        List<String> subjects = SCHEDULE.getOrDefault(dow, Collections.emptyList());

        cbSubject.removeAllItems();

        if (subjects.isEmpty()) {
            cbSubject.addItem("-- no scheduled subjects --");
            cbSubject.setEnabled(false);
            return;
        }

        cbSubject.setEnabled(true);
        for (String s : subjects) cbSubject.addItem(s);
    }

    private LocalDate getValidDate() {
        try {
            return LocalDate.of(
                    (Integer) cbYear.getSelectedItem(),
                    (Integer) cbMonth.getSelectedItem(),
                    (Integer) cbDay.getSelectedItem()
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid date selected");
            return null;
        }
    }

    // Load students
    private void onLoadStudents(ActionEvent ev) {
        String block = (String) cbBlock.getSelectedItem();
        String selectedSubject = (String) cbSubject.getSelectedItem();

        if (selectedSubject == null || selectedSubject.startsWith("--")) {
            JOptionPane.showMessageDialog(this, "Please select a valid subject.");
            return;
        }

        LocalDate date = getValidDate();
        if (date == null) return;

        try {
            Subject subject = subjectDAO.getOrCreateByName(selectedSubject);

            if (saDAO.recordExists(block, subject.getId(), date)) {
                JOptionPane.showMessageDialog(this,
                        "Subject attendance already recorded for " + selectedSubject +
                                " on " + date + " (" + block + ")",
                        "Duplicate", JOptionPane.WARNING_MESSAGE);
                return;
            }

            List<Student> students = studentDAO.findAllByBlock(block);

            tableModel.setStudents(students);
            tableModel.setSubjectId(subject.getId());

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading students: " + ex.getMessage());
        }
    }

    private void onSave(ActionEvent ev) {
        int subjectId = tableModel.getSubjectId();
        if (subjectId <= 0) {
            JOptionPane.showMessageDialog(this, "Load a subject first.");
            return;
        }

        LocalDate date = getValidDate();
        if (date == null) return;

        List<SubjectAttendance> entries = new ArrayList<>();

        for (int i = 0; i < tableModel.getRowCount(); i++) {
            Student s = tableModel.getStudentAt(i);
            boolean absent = (boolean) tableModel.getValueAt(i, 2);

            SubjectAttendance sa = new SubjectAttendance();
            sa.setStudentId(s.getId());
            sa.setSubjectId(subjectId);
            sa.setAttendanceDate(Date.valueOf(date));
            sa.setStatus(absent ? "Absent" : "Present");

            entries.add(sa);
        }

        try {
            saDAO.saveAll(entries);
            JOptionPane.showMessageDialog(this, "Attendance saved!");
            tableModel.setStudents(new ArrayList<>());

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Save failed: " + ex.getMessage());
        }
    }

    // --- Table Model ---
    private static class SubjectStudentTableModel extends AbstractTableModel {
        private final String[] cols = {"Student ID", "Full Name", "Absent"};
        private List<Student> students = new ArrayList<>();
        private List<Boolean> absent = new ArrayList<>();
        private int subjectId = -1;

        public SubjectStudentTableModel(List<Student> students) {
            setStudents(students);
        }

        public void setStudents(List<Student> students) {
            this.students = students != null ? students : new ArrayList<>();
            absent = new ArrayList<>();
            for (int i = 0; i < this.students.size(); i++) absent.add(false);
            fireTableDataChanged();
        }

        public void setSubjectId(int subjectId) { this.subjectId = subjectId; }
        public int getSubjectId() { return subjectId; }

        public Student getStudentAt(int row) { return students.get(row); }

        @Override public int getRowCount() { return students.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int col) { return cols[col]; }
        @Override public Class<?> getColumnClass(int col) { return col == 2 ? Boolean.class : String.class; }
        @Override public boolean isCellEditable(int row, int col) { return col == 2; }
        @Override public Object getValueAt(int row, int col) {
            Student s = students.get(row);
            return switch (col) {
                case 0 -> s.getStudentNumber();
                case 1 -> s.getFullName();
                case 2 -> absent.get(row);
                default -> null;
            };
        }
        @Override public void setValueAt(Object value, int row, int col) {
            if (col == 2) {
                absent.set(row, (Boolean) value);
                fireTableCellUpdated(row, col);
            }
        }
    }

    // Centered checkbox renderer
    private static class CenteredBooleanRenderer extends JCheckBox implements TableCellRenderer {
        public CenteredBooleanRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                      boolean isSelected, boolean hasFocus,
                                                      int row, int column) {
            setSelected(value != null && (Boolean) value);
            setBackground(Color.WHITE);
            return this;
        }
    }
}
