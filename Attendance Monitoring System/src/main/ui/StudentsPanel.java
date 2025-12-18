package main.ui;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import main.dao.StudentDAO;
import main.model.Student;

public class StudentsPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;

    private JTextField tfStudentId;
    private JTextField tfFirstName;
    private JTextField tfMiddleName;
    private JTextField tfLastName;
    private JTextField tfEmail;
    private JTextField tfContactNo;
    private JTextField tfCourse;
    private JTextField tfYearLevel;
    private JComboBox<String> cbBlock;

    private final Color BLUE = new Color(67, 165, 255);
    private final Color WHITE = Color.WHITE;

    private StudentDAO dao = new StudentDAO();

    public StudentsPanel() {
        setLayout(new BorderLayout(8, 8));
        setBackground(Color.decode("#ced4da"));

        // ---------------------------
        // TITLE LABEL
        // ---------------------------
        JLabel title = new JLabel("Manage Students");
        title.setFont(new Font("Nunito", Font.BOLD, 20));
        title.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        add(title, BorderLayout.NORTH);

        // ---------------------------
        // TABLE
        // ---------------------------
        String[] cols = { "ID", "Student ID", "First Name", "Middle Name", "Last Name",
                "Email", "Contact No.", "Course", "Year Level", "Block" };

        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JTableHeader header = table.getTableHeader();
        header.setBackground(BLUE);
        header.setForeground(WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));

        table.setSelectionBackground(BLUE);
        table.setSelectionForeground(WHITE);

        JScrollPane sp = new JScrollPane(table);
        sp.setPreferredSize(new Dimension(800, 220));
        sp.setBorder(BorderFactory.createEmptyBorder());
        add(sp, BorderLayout.CENTER);

        // ---------------------------
        // FORM PANEL
        // ---------------------------
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.decode("#ced4da"));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        // Student ID
        gbc.gridx = 0; gbc.gridy = row;
        form.add(new JLabel("Student ID:"), gbc);
        tfStudentId = createInputField(new JTextField(12));
        tfStudentId.setEditable(false);
        gbc.gridx = 1;
        form.add(tfStudentId, gbc);

        gbc.gridx = 2;
        form.add(new JLabel("Course:"), gbc);
        tfCourse = createInputField(new JTextField(12));
        gbc.gridx = 3;
        form.add(tfCourse, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        form.add(new JLabel("First Name:"), gbc);
        tfFirstName = createInputField(new JTextField(12));
        gbc.gridx = 1;
        form.add(tfFirstName, gbc);

        gbc.gridx = 2;
        form.add(new JLabel("Email:"), gbc);
        tfEmail = createInputField(new JTextField(12));
        gbc.gridx = 3;
        form.add(tfEmail, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        form.add(new JLabel("Middle Name:"), gbc);
        tfMiddleName = createInputField(new JTextField(12));
        gbc.gridx = 1;
        form.add(tfMiddleName, gbc);

        gbc.gridx = 2;
        form.add(new JLabel("Contact No.:"), gbc);
        tfContactNo = createInputField(new JTextField(12));
        gbc.gridx = 3;
        form.add(tfContactNo, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        form.add(new JLabel("Last Name:"), gbc);
        tfLastName = createInputField(new JTextField(12));
        gbc.gridx = 1;
        form.add(tfLastName, gbc);

        gbc.gridx = 2;
        form.add(new JLabel("Year Level:"), gbc);
        tfYearLevel = createInputField(new JTextField(12));
        gbc.gridx = 3;
        form.add(tfYearLevel, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        form.add(new JLabel("Block:"), gbc);
        cbBlock = new JComboBox<>(new String[]{"Block-C"});
        cbBlock.setPreferredSize(new Dimension(150, 28));
        cbBlock.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gbc.gridx = 1;
        form.add(cbBlock, gbc);

        // ---------------------------
        // BUTTONS PANEL
        // ---------------------------
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttons.setBackground(Color.decode("#ced4da"));

        JButton btnAdd = createProfessionalButton("Add Student");
        JButton btnUpdate = createProfessionalButton("Update Student");
        JButton btnDelete = createProfessionalButton("Delete Student");
        JButton btnClear = createProfessionalButton("Clear Field");

        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnClear);

        // ---------------------------
        // FORM + BUTTONS WRAPPER
        // ---------------------------
        JPanel bottomWrapper = new JPanel(new BorderLayout());
        bottomWrapper.setBackground(Color.decode("#ced4da"));
        bottomWrapper.add(form, BorderLayout.CENTER);
        bottomWrapper.add(buttons, BorderLayout.SOUTH);
        add(bottomWrapper, BorderLayout.SOUTH);

        // ---------------------------
        // EVENT LISTENERS
        // ---------------------------
        btnAdd.addActionListener(this::onAdd);
        btnUpdate.addActionListener(this::onUpdate);
        btnDelete.addActionListener(this::onDelete);
        btnClear.addActionListener(a -> clearFields());

        table.getSelectionModel().addListSelectionListener(ev -> {
            if (!ev.getValueIsAdjusting()) onTableSelect();
        });

        loadStudents();
    }

    // ---------------------------
    // HELPER METHODS
    // ---------------------------

    private JTextField createInputField(JTextField tf) {
        tf.setPreferredSize(new Dimension(150, 28));
        tf.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1, true));
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return tf;
    }

    private JButton createProfessionalButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(BLUE);
        b.setForeground(WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setPreferredSize(new Dimension(140, 32));
        b.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1, true));
        return b;
    }

    private String safe(Object o) { return (o == null) ? "" : o.toString(); }

    private void loadStudents() {
        try {
            List<Student> students = dao.findAllByBlock("block-c");
            tableModel.setRowCount(0);

            for (Student s : students) {
                tableModel.addRow(new Object[]{
                        s.getId(),
                        s.getStudentNumber(),
                        s.getFirstName(),
                        s.getMiddleName(),
                        s.getLastName(),
                        s.getEmail(),
                        s.getContactNo(),
                        s.getCourse(),
                        s.getYearLevel(),
                        s.getBlock()
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load students: " + ex.getMessage());
        }
    }

    private void onAdd(ActionEvent ev) {
        try {
            String nextId = dao.getNextStudentNumber();
            tfStudentId.setText(nextId);

            Student s = readForm();
            s.setStudentNumber(nextId);

            dao.save(s);

            JOptionPane.showMessageDialog(this, "Student added\nAssigned ID: " + nextId);
            clearFields();
            loadStudents();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to add: " + ex.getMessage());
        }
    }

    private void onUpdate(ActionEvent ev) {
        int sel = table.getSelectedRow();
        if (sel == -1) {
            JOptionPane.showMessageDialog(this, "Select a student to update");
            return;
        }

        int id = (int) tableModel.getValueAt(sel, 0);

        try {
            Student s = readForm();
            s.setId(id);

            dao.update(s);
            JOptionPane.showMessageDialog(this, "Student updated");

            clearFields();
            loadStudents();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to update: " + ex.getMessage());
        }
    }

    private void onDelete(ActionEvent ev) {
        int sel = table.getSelectedRow();
        if (sel == -1) {
            JOptionPane.showMessageDialog(this, "Select a student to delete");
            return;
        }

        int id = (int) tableModel.getValueAt(sel, 0);

        int ok = JOptionPane.showConfirmDialog(
                this, "Delete selected student?", "Confirm", JOptionPane.YES_NO_OPTION);

        if (ok != JOptionPane.YES_OPTION) return;

        try {
            dao.delete(id);
            JOptionPane.showMessageDialog(this, "Student deleted");

            clearFields();
            loadStudents();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to delete: " + ex.getMessage());
        }
    }
    

    private Student readForm() {
        Student s = new Student();
        s.setStudentNumber(tfStudentId.getText().trim());
        s.setFirstName(tfFirstName.getText().trim());
        s.setMiddleName(tfMiddleName.getText().trim());
        s.setLastName(tfLastName.getText().trim());
        s.setEmail(tfEmail.getText().trim());
        s.setContactNo(tfContactNo.getText().trim());
        s.setCourse(tfCourse.getText().trim());
        s.setYearLevel(tfYearLevel.getText().trim());
        s.setBlock((String) cbBlock.getSelectedItem());
        return s;
    }

    private void clearFields() {
        tfStudentId.setText("");
        tfFirstName.setText("");
        tfMiddleName.setText("");
        tfLastName.setText("");
        tfEmail.setText("");
        tfContactNo.setText("");
        tfCourse.setText("");
        tfYearLevel.setText("");
        cbBlock.setSelectedIndex(0);
        table.clearSelection();
    }

    private void onTableSelect() {
        int sel = table.getSelectedRow();
        if (sel == -1) return;

        tfStudentId.setText(safe(tableModel.getValueAt(sel, 1)));
        tfFirstName.setText(safe(tableModel.getValueAt(sel, 2)));
        tfMiddleName.setText(safe(tableModel.getValueAt(sel, 3)));
        tfLastName.setText(safe(tableModel.getValueAt(sel, 4)));
        tfEmail.setText(safe(tableModel.getValueAt(sel, 5)));
        tfContactNo.setText(safe(tableModel.getValueAt(sel, 6)));
        tfCourse.setText(safe(tableModel.getValueAt(sel, 7)));
        tfYearLevel.setText(safe(tableModel.getValueAt(sel, 8)));
        cbBlock.setSelectedItem(safe(tableModel.getValueAt(sel, 9)));
    }
}
