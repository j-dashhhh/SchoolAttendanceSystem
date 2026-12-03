
package schoolattendance;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class AttendancePanel extends JPanel {

    private final User currentUser;

    private JTable table;
    private DefaultTableModel model;
    private JTextField dateField;

    private final String[] statuses = {
            "Not Marked", "Present", "Absent", "Late", "Excused"
    };

    private final Color DARK_BLUE = new Color(19, 45, 76);
    private final Color BLUE = new Color(37, 117, 210);
    private final Color BACKGROUND = new Color(243, 246, 250);

    public AttendancePanel(User user) {

        currentUser = user;

        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // ================= HEADER =================

        JLabel title = new JLabel("Attendance Management");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(DARK_BLUE);

        JLabel subtitle = new JLabel(
                "Record and manage daily student attendance."
        );
        subtitle.setForeground(Color.GRAY);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitle);

        // ================= DATE TOOLBAR =================

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        toolbar.setBackground(Color.WHITE);

        JLabel dateLabel = new JLabel("Attendance Date:");

        dateField = new JTextField(
                LocalDate.now().toString(), 10
        );
        dateField.setFont(new Font("Arial", Font.PLAIN, 14));

        JButton loadButton = createButton("Load Date", BLUE);
        JButton markAllButton = createButton(
                "Mark All Present", new Color(35, 150, 95)
        );
        JButton saveButton = createButton(
                "Save Attendance", new Color(19, 45, 76)
        );

        toolbar.add(dateLabel);
        toolbar.add(dateField);
        toolbar.add(loadButton);
        toolbar.add(markAllButton);
        toolbar.add(saveButton);

        // ================= TABLE =================

        String[] columns = {
                "Student ID",
                "Student Name",
                "Grade",
                "Section",
                "Status",
                "Time In",
                "Remarks"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column >= 4;
            }
        };

        table = new JTable(model);
        table.setRowHeight(34);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );
        table.getTableHeader().setBackground(DARK_BLUE);
        table.getTableHeader().setForeground(Color.WHITE);

        JComboBox<String> statusCombo = new JComboBox<>(statuses);
        table.getColumnModel().getColumn(4).setCellEditor(
                new DefaultCellEditor(statusCombo)
        );

        table.getColumnModel().getColumn(0).setPreferredWidth(90);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(4).setPreferredWidth(110);
        table.getColumnModel().getColumn(5).setPreferredWidth(100);
        table.getColumnModel().getColumn(6).setPreferredWidth(200);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230))
        );

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tableCard.add(scrollPane, BorderLayout.CENTER);

        // ================= SUMMARY =================

        JLabel summaryLabel = new JLabel(" ");
        summaryLabel.setFont(new Font("Arial", Font.BOLD, 13));
        summaryLabel.setForeground(DARK_BLUE);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(5, 5, 0, 5));
        bottom.add(summaryLabel, BorderLayout.WEST);

        // ================= PAGE LAYOUT =================

        JPanel top = new JPanel(new BorderLayout(10, 15));
        top.setOpaque(false);
        top.add(heading, BorderLayout.NORTH);
        top.add(toolbar, BorderLayout.SOUTH);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setOpaque(false);
        center.add(tableCard, BorderLayout.CENTER);
        center.add(bottom, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        // ================= BUTTON ACTIONS =================

        loadButton.addActionListener(e -> loadAttendance());

        markAllButton.addActionListener(e -> markAllPresent());

        saveButton.addActionListener(e -> saveAttendance());

        loadAttendance();
    }

    // ================= BUTTON DESIGN =================

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setPreferredSize(new Dimension(145, 36));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // ================= VALIDATE DATE =================

    private String getSelectedDate() {

        String date = dateField.getText().trim();

        try {
            LocalDate.parse(date);
            return date;

        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Invalid date. Use YYYY-MM-DD format."
            );
        }
    }

    // ================= LOAD ATTENDANCE =================

    private void loadAttendance() {

        try {
            String date = getSelectedDate();

            model.setRowCount(0);

            List<Student> students = Database.getStudents();
            List<AttendanceRecord> records = Database.getAttendance();

            for (Student student : students) {

                String status = "Not Marked";
                String timeIn = "";
                String remarks = "";

                for (AttendanceRecord record : records) {

                    if (record.getStudentId().equalsIgnoreCase(
                            student.getId())
                            && record.getDate().equals(date)) {

                        status = record.getStatus();
                        timeIn = record.getTimeIn();
                        remarks = record.getRemarks();
                        break;
                    }
                }

                model.addRow(new Object[]{
                        student.getId(),
                        student.getName(),
                        student.getGrade(),
                        student.getSection(),
                        status,
                        timeIn,
                        remarks
                });
            }

        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    // ================= MARK ALL PRESENT =================

    private void markAllPresent() {

        try {
            getSelectedDate();

            for (int row = 0; row < model.getRowCount(); row++) {

                String currentStatus =
                        model.getValueAt(row, 4).toString();

                // Do not overwrite existing attendance.
                if (currentStatus.equals("Not Marked")) {

                    model.setValueAt("Present", row, 4);

                    String time = LocalTime.now().format(
                            DateTimeFormatter.ofPattern("HH:mm")
                    );

                    model.setValueAt(time, row, 5);
                }
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Unmarked students have been set to Present.\n" +
                            "Click Save Attendance to store the changes."
            );

        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    // ================= SAVE ATTENDANCE =================


    private void saveAttendance() {

        try {
            String date = getSelectedDate();

            if (table.isEditing()) {
                table.getCellEditor().stopCellEditing();
            }

            int saved = 0;
            int failed = 0;

            for (int row = 0; row < model.getRowCount(); row++) {

                String studentId = model.getValueAt(row, 0).toString();
                String status = model.getValueAt(row, 4).toString();

                String timeIn = model.getValueAt(row, 5) == null
                        ? ""
                        : model.getValueAt(row, 5).toString().trim();

                String remarks = model.getValueAt(row, 6) == null
                        ? ""
                        : model.getValueAt(row, 6).toString().trim();

                if (status.equals("Not Marked")) {
                    continue;
                }

                if (status.equals("Absent") || status.equals("Excused")) {
                    timeIn = "";
                }

                if ((status.equals("Present") || status.equals("Late"))
                        && !timeIn.isEmpty()
                        && !timeIn.matches("([01]\\d|2[0-3]):[0-5]\\d")) {

                    throw new IllegalArgumentException(
                            "Invalid time-in for student " + studentId +
                                    ". Use HH:mm, for example 07:30."
                    );
                }

                AttendanceRecord record = new AttendanceRecord(
                        studentId,
                        date,
                        status,
                        timeIn,
                        remarks,
                        currentUser.getUsername()
                );

                AttendanceRecord existing =
                        Database.findAttendance(studentId, date);

                boolean success;

                if (existing == null) {
                    success = Database.addAttendance(record);
                } else {
                    success = Database.updateAttendance(record);
                }

                if (success) {
                    saved++;
                } else {
                    failed++;
                }
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Attendance saving completed!\n\n" +
                            "Successfully saved: " + saved +
                            "\nFailed: " + failed
            );

            loadAttendance();

        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }


    // ================= ERROR MESSAGE =================

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Attendance Notice",
                JOptionPane.WARNING_MESSAGE
        );
    }
}
