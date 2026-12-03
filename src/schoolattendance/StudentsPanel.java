
package schoolattendance;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

public class StudentsPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private JTextField searchField;

    private List<Student> students;

    public StudentsPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(243, 246, 250));

        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // ================= HEADER =================

        JLabel title = new JLabel("Student Management");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(new Color(19, 45, 76));

        JLabel subtitle = new JLabel(
                "Add, edit, delete and manage student records."
        );
        subtitle.setForeground(Color.GRAY);

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setOpaque(false);

        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitle);

        // ================= TOOLBAR =================

        JPanel toolbar = new JPanel(new BorderLayout(10, 10));
        toolbar.setOpaque(false);

        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(250, 38));
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Search: "), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);

        JButton addButton = createButton("Add Student", new Color(37, 117, 210));
        JButton editButton = createButton("Edit", new Color(230, 160, 40));
        JButton deleteButton = createButton("Delete", new Color(220, 70, 70));
        JButton refreshButton = createButton("Refresh", new Color(80, 90, 105));

        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(refreshButton);

        toolbar.add(searchPanel, BorderLayout.WEST);
        toolbar.add(buttons, BorderLayout.EAST);

        // ================= TABLE =================

        String[] columns = {
                "Student ID",
                "Full Name",
                "Grade",
                "Section",
                "Gender",
                "Contact"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(32);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );
        table.getTableHeader().setBackground(new Color(19, 45, 76));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230))
        );

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );
        tableCard.add(scrollPane, BorderLayout.CENTER);

        // ================= ACTIONS =================

        addButton.addActionListener(e -> addStudent());
        editButton.addActionListener(e -> editStudent());
        deleteButton.addActionListener(e -> deleteStudent());
        refreshButton.addActionListener(e -> loadStudents());

        TableRowSorter<DefaultTableModel> sorter =
                new TableRowSorter<>(model);

        table.setRowSorter(sorter);

        searchField.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {
                    public void insertUpdate(
                            javax.swing.event.DocumentEvent e) {
                        filter();
                    }

                    public void removeUpdate(
                            javax.swing.event.DocumentEvent e) {
                        filter();
                    }

                    public void changedUpdate(
                            javax.swing.event.DocumentEvent e) {
                        filter();
                    }

                    private void filter() {
                        String text = searchField.getText().trim();

                        if (text.isEmpty()) {
                            sorter.setRowFilter(null);
                        } else {
                            sorter.setRowFilter(
                                    RowFilter.regexFilter(
                                            "(?i)" + java.util.regex.Pattern.quote(text)
                                    )
                            );
                        }
                    }
                }
        );

        // ================= LAYOUT =================

        JPanel top = new JPanel(new BorderLayout(10, 15));
        top.setOpaque(false);
        top.add(heading, BorderLayout.NORTH);
        top.add(toolbar, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);

        loadStudents();
    }

    // ================= BUTTON DESIGN =================

    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);

        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setPreferredSize(new Dimension(115, 38));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // ================= LOAD STUDENTS =================

    private void loadStudents() {

        try {
            students = Database.getStudents();
            model.setRowCount(0);

            for (Student student : students) {
                model.addRow(new Object[]{
                        student.getId(),
                        student.getName(),
                        student.getGrade(),
                        student.getSection(),
                        student.getGender(),
                        student.getContact()
                });
            }

        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load students: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ================= ADD STUDENT =================

    private void addStudent() {

        JTextField id = new JTextField();
        JTextField name = new JTextField();
        JTextField grade = new JTextField();
        JTextField section = new JTextField();
        JComboBox<String> gender = new JComboBox<>(
                new String[]{"Male", "Female", "Other"}
        );
        JTextField contact = new JTextField();

        JPanel form = createForm(
                id, name, grade, section, gender, contact
        );

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                "Add New Student",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        if (id.getText().trim().isEmpty()
                || name.getText().trim().isEmpty()
                || grade.getText().trim().isEmpty()
                || section.getText().trim().isEmpty()) {

            showError("Please complete the Student ID, Name, Grade and Section.");
            return;
        }

        try {
            Student student = new Student(
                    id.getText().trim(),
                    name.getText().trim(),
                    grade.getText().trim(),
                    section.getText().trim(),
                    gender.getSelectedItem().toString(),
                    contact.getText().trim()
            );

            Database.addStudent(student);
            loadStudents();

            JOptionPane.showMessageDialog(
                    this,
                    "Student added successfully!"
            );

        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    // ================= EDIT STUDENT =================

    private void editStudent() {

        Student selected = getSelectedStudent();

        if (selected == null) {
            showError("Please select a student to edit.");
            return;
        }

        JTextField id = new JTextField(selected.getId());
        id.setEditable(false);

        JTextField name = new JTextField(selected.getName());
        JTextField grade = new JTextField(selected.getGrade());
        JTextField section = new JTextField(selected.getSection());

        JComboBox<String> gender = new JComboBox<>(
                new String[]{"Male", "Female", "Other"}
        );
        gender.setSelectedItem(selected.getGender());

        JTextField contact = new JTextField(selected.getContact());

        JPanel form = createForm(
                id, name, grade, section, gender, contact
        );

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                "Edit Student",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        if (name.getText().trim().isEmpty()
                || grade.getText().trim().isEmpty()
                || section.getText().trim().isEmpty()) {

            showError("Name, Grade and Section cannot be empty.");
            return;
        }

        try {
            Student updated = new Student(
                    selected.getId(),
                    name.getText().trim(),
                    grade.getText().trim(),
                    section.getText().trim(),
                    gender.getSelectedItem().toString(),
                    contact.getText().trim()
            );

            Database.updateStudent(updated);
            loadStudents();

            JOptionPane.showMessageDialog(
                    this,
                    "Student updated successfully!"
            );

        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    // ================= DELETE STUDENT =================

    private void deleteStudent() {

        Student selected = getSelectedStudent();

        if (selected == null) {
            showError("Please select a student to delete.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete " + selected.getName() + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {

            try {
                Database.deleteStudent(selected.getId());
                loadStudents();

                JOptionPane.showMessageDialog(
                        this,
                        "Student deleted successfully!"
                );

            } catch (RuntimeException e) {
                showError(e.getMessage());
            }
        }
    }

    // ================= SELECTED STUDENT =================

    private Student getSelectedStudent() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            return null;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);

        if (modelRow < 0 || modelRow >= students.size()) {
            return null;
        }

        return students.get(modelRow);
    }

    // ================= FORM DESIGN =================

    private JPanel createForm(
            JTextField id,
            JTextField name,
            JTextField grade,
            JTextField section,
            JComboBox<String> gender,
            JTextField contact) {

        JPanel form = new JPanel(new GridLayout(6, 2, 10, 12));

        form.add(new JLabel("Student ID:"));
        form.add(id);

        form.add(new JLabel("Full Name:"));
        form.add(name);

        form.add(new JLabel("Grade:"));
        form.add(grade);

        form.add(new JLabel("Section:"));
        form.add(section);

        form.add(new JLabel("Gender:"));
        form.add(gender);

        form.add(new JLabel("Contact:"));
        form.add(contact);

        return form;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Notice",
                JOptionPane.WARNING_MESSAGE
        );
    }
}
