
package schoolattendance;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ReportsPanel extends JPanel {

    private final Color DARK_BLUE = new Color(19, 45, 76);
    private final Color BLUE = new Color(37, 117, 210);
    private final Color BACKGROUND = new Color(243, 246, 250);

    private JComboBox<String> filterType;
    private JTextField dateField;

    private JLabel totalLabel;
    private JLabel presentLabel;
    private JLabel absentLabel;
    private JLabel lateLabel;
    private JLabel excusedLabel;
    private JLabel rateLabel;

    private JTable table;
    private DefaultTableModel model;

    private ArrayList<AttendanceRecord> filteredRecords =
            new ArrayList<>();

    public ReportsPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND);

        setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);

        loadReport();
    }

    // ================= HEADER =================

    private JPanel createHeader() {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel title = new JLabel("Attendance Reports");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(DARK_BLUE);

        JLabel subtitle = new JLabel(
                "View, analyze, and export student attendance records."
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        panel.add(title);
        panel.add(Box.createVerticalStrut(8));
        panel.add(subtitle);

        return panel;
    }

    // ================= MAIN CONTENT =================

    private JPanel createMainContent() {

        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setOpaque(false);

        panel.add(createFilterPanel(), BorderLayout.NORTH);
        panel.add(createTablePanel(), BorderLayout.CENTER);

        return panel;
    }

    // ================= FILTER PANEL =================

    private JPanel createFilterPanel() {

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));

        panel.setBackground(Color.WHITE);

        panel.setBorder(
                BorderFactory.createLineBorder(
                        new Color(225, 230, 235)
                )
        );

        filterType = new JComboBox<>(
                new String[]{"Daily", "Monthly"}
        );

        filterType.setFont(new Font("Arial", Font.PLAIN, 13));

        dateField = new JTextField(
                LocalDate.now().toString(), 12
        );

        dateField.setFont(new Font("Arial", Font.PLAIN, 13));

        JButton searchButton = new JButton("Generate Report");
        styleButton(searchButton, BLUE);

        JButton exportButton = new JButton("Export CSV");
        styleButton(exportButton, new Color(35, 145, 90));

        searchButton.addActionListener(e -> loadReport());

        exportButton.addActionListener(e -> exportCSV());

        filterType.addActionListener(e -> {

            if (filterType.getSelectedItem().equals("Daily")) {
                dateField.setText(LocalDate.now().toString());
            } else {
                dateField.setText(
                        YearMonth.now().toString()
                );
            }
        });

        panel.add(new JLabel("Report Type:"));
        panel.add(filterType);

        panel.add(new JLabel("Date:"));
        panel.add(dateField);

        panel.add(searchButton);
        panel.add(exportButton);

        return panel;
    }

    // ================= SUMMARY CARDS =================

    private JPanel createSummaryPanel() {

        JPanel panel = new JPanel(
                new GridLayout(1, 6, 10, 10)
        );

        panel.setOpaque(false);

        totalLabel = new JLabel("0");
        presentLabel = new JLabel("0");
        absentLabel = new JLabel("0");
        lateLabel = new JLabel("0");
        excusedLabel = new JLabel("0");
        rateLabel = new JLabel("0%");

        panel.add(createSummaryCard("Total Records", totalLabel));
        panel.add(createSummaryCard("Present", presentLabel));
        panel.add(createSummaryCard("Absent", absentLabel));
        panel.add(createSummaryCard("Late", lateLabel));
        panel.add(createSummaryCard("Excused", excusedLabel));
        panel.add(createSummaryCard("Attendance Rate", rateLabel));

        return panel;
    }

    private JPanel createSummaryCard(String title, JLabel value) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(225, 230, 235)
                        ),
                        BorderFactory.createEmptyBorder(
                                12, 10, 12, 10
                        )
                )
        );

        JLabel name = new JLabel(title);
        name.setForeground(Color.GRAY);
        name.setFont(new Font("Arial", Font.PLAIN, 11));

        value.setForeground(BLUE);
        value.setFont(new Font("Arial", Font.BOLD, 23));

        card.add(name);
        card.add(Box.createVerticalStrut(8));
        card.add(value);

        return card;
    }

    // ================= TABLE =================

    private JPanel createTablePanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);

        panel.add(createSummaryPanel(), BorderLayout.NORTH);

        String[] columns = {
                "Date",
                "Student ID",
                "Student Name",
                "Grade",
                "Section",
                "Status",
                "Time In",
                "Remarks",
                "Marked By"
        };

        model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);

        table.setRowHeight(28);
        table.setFont(new Font("Arial", Font.PLAIN, 12));

        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        table.getTableHeader().setBackground(DARK_BLUE);
        table.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(table);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(225, 230, 235)
                )
        );

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ================= GENERATE REPORT =================

    private void loadReport() {

        try {

            String type = filterType.getSelectedItem().toString();
            String selectedDate = dateField.getText().trim();

            if (type.equals("Daily")) {
                LocalDate.parse(selectedDate);
            } else {
                YearMonth.parse(selectedDate);
            }

            model.setRowCount(0);
            filteredRecords.clear();

            ArrayList<Student> students = Database.getStudents();

            Map<String, Student> studentMap = new HashMap<>();

            for (Student student : students) {
                studentMap.put(student.getId(), student);
            }

            int present = 0;
            int absent = 0;
            int late = 0;
            int excused = 0;

            ArrayList<AttendanceRecord> records =
                    Database.getAttendance();

            for (AttendanceRecord record : records) {

                boolean matches;

                if (type.equals("Daily")) {

                    matches = record.getDate().equals(selectedDate);

                } else {

                    matches = record.getDate().startsWith(selectedDate);
                }

                if (!matches) {
                    continue;
                }

                filteredRecords.add(record);

                Student student =
                        studentMap.get(record.getStudentId());

                String studentName =
                        student == null ? "Unknown Student" : student.getName();

                String grade =
                        student == null ? "" : student.getGrade();

                String section =
                        student == null ? "" : student.getSection();

                String status = record.getStatus().toUpperCase();

                switch (status) {

                    case "PRESENT":
                        present++;
                        break;

                    case "ABSENT":
                        absent++;
                        break;

                    case "LATE":
                        late++;
                        break;

                    case "EXCUSED":
                        excused++;
                        break;
                }

                model.addRow(new Object[]{
                        record.getDate(),
                        record.getStudentId(),
                        studentName,
                        grade,
                        section,
                        status,
                        record.getTimeIn(),
                        record.getRemarks(),
                        record.getMarkedBy()
                });
            }

            int total = present + absent + late + excused;

            // Present and Late count as attended.
            double attendanceRate = total == 0
                    ? 0
                    : ((present + late) * 100.0 / total);

            totalLabel.setText(String.valueOf(total));
            presentLabel.setText(String.valueOf(present));
            absentLabel.setText(String.valueOf(absent));
            lateLabel.setText(String.valueOf(late));
            excusedLabel.setText(String.valueOf(excused));

            rateLabel.setText(
                    String.format("%.1f%%", attendanceRate)
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid date format.\n\n" +
                            "Daily: YYYY-MM-DD\n" +
                            "Monthly: YYYY-MM",
                    "Invalid Date",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ================= EXPORT CSV =================

    private void exportCSV() {

        if (filteredRecords.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "There are no records to export.",
                    "Export",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Save Attendance Report");

        chooser.setSelectedFile(
                new File("attendance_report.csv")
        );

        int result = chooser.showSaveDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getAbsolutePath() + ".csv");
        }

        try (PrintWriter writer = new PrintWriter(
                file, StandardCharsets.UTF_8.name()
        )) {

            writer.println(
                    "Date,Student ID,Student Name,Grade,Section," +
                            "Status,Time In,Remarks,Marked By"
            );

            for (int row = 0; row < model.getRowCount(); row++) {

                StringBuilder line = new StringBuilder();

                for (int column = 0;
                     column < model.getColumnCount();
                     column++) {

                    if (column > 0) {
                        line.append(",");
                    }

                    Object value = model.getValueAt(row, column);

                    line.append(csvEscape(
                            value == null ? "" : value.toString()
                    ));
                }

                writer.println(line);
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Report exported successfully!\n\n" +
                            file.getAbsolutePath(),
                    "Export Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to export report: " + e.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String csvEscape(String value) {

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    // ================= BUTTON STYLE =================

    private void styleButton(JButton button, Color color) {

        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBorder(
                BorderFactory.createEmptyBorder(9, 15, 9, 15)
        );

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );
    }
}
