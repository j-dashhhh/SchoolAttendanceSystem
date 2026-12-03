
package schoolattendance;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class MainFrame extends JFrame {

    private User currentUser;

    private JPanel contentPanel;
    private CardLayout cardLayout;

    private final Color DARK_BLUE = new Color(19, 45, 76);
    private final Color BLUE = new Color(37, 117, 210);
    private final Color BACKGROUND = new Color(243, 246, 250);

    // Dashboard value labels
    private JLabel totalStudentsValue = new JLabel("0");
    private JLabel presentValue = new JLabel("0");
    private JLabel absentValue = new JLabel("0");
    private JLabel lateValue = new JLabel("0");
    private JLabel excusedValue = new JLabel("0");

    public MainFrame(User user) {

        currentUser = user;

        setTitle("School Attendance Management System");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // TOP NAVIGATION BAR
        add(createTopBar(), BorderLayout.NORTH);

        // MAIN CONTENT
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BACKGROUND);

        contentPanel.add(createDashboard(), "dashboard");
        contentPanel.add(createStudentsPanel(), "students");
        contentPanel.add(createAttendancePanel(), "attendance");
        contentPanel.add(createReportsPanel(), "reports");

        add(contentPanel, BorderLayout.CENTER);

        showPage("dashboard");
    }

    // ================= TOP BAR =================

    private JPanel createTopBar() {

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(DARK_BLUE);
        topBar.setPreferredSize(new Dimension(1200, 75));
        topBar.setBorder(
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        );

        JLabel logo = new JLabel("SCHOOL ATTENDANCE");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Arial", Font.BOLD, 20));

        topBar.add(logo, BorderLayout.WEST);

        JPanel navigation = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 5)
        );

        navigation.setOpaque(false);

        addNavigationButton(navigation, "Dashboard", "dashboard");
        addNavigationButton(navigation, "Students", "students");
        addNavigationButton(navigation, "Attendance", "attendance");
        addNavigationButton(navigation, "Reports", "reports");

        topBar.add(navigation, BorderLayout.CENTER);

        JPanel rightPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 5)
        );

        rightPanel.setOpaque(false);

        JLabel account = new JLabel(
                currentUser.getFullName() +
                        " (" + currentUser.getRole() + ")"
        );

        account.setForeground(Color.WHITE);
        account.setFont(new Font("Arial", Font.PLAIN, 12));

        JButton logoutButton = new JButton("Logout");
        logoutButton.setFocusPainted(false);
        logoutButton.setBackground(new Color(220, 70, 70));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFont(new Font("Arial", Font.BOLD, 12));

        logoutButton.addActionListener(e -> {

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to log out?",
                    "Logout",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {
                dispose();
                new LoginFrame().setVisible(true);
            }
        });

        rightPanel.add(account);
        rightPanel.add(logoutButton);

        topBar.add(rightPanel, BorderLayout.EAST);

        return topBar;
    }

    // ================= NAVIGATION BUTTONS =================

    private void addNavigationButton(
            JPanel panel, String text, String page
    ) {

        JButton button = new JButton(text);

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setBackground(DARK_BLUE);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> showPage(page));

        panel.add(button);
    }

    // ================= PAGE NAVIGATION =================

    private void showPage(String page) {

        cardLayout.show(contentPanel, page);

        // Refresh dashboard whenever it is opened
        if (page.equals("dashboard")) {
            updateDashboard();
        }
    }

    // ================= DASHBOARD =================

    private JPanel createDashboard() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND);
        panel.setBorder(
                BorderFactory.createEmptyBorder(30, 30, 30, 30)
        );

        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setForeground(DARK_BLUE);

        JLabel welcome = new JLabel(
                "Welcome, " + currentUser.getFullName()
        );

        welcome.setFont(new Font("Arial", Font.PLAIN, 15));
        welcome.setForeground(Color.GRAY);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        heading.add(title);
        heading.add(Box.createVerticalStrut(8));
        heading.add(welcome);

        panel.add(heading, BorderLayout.NORTH);

        // FIVE DASHBOARD CARDS
        JPanel stats = new JPanel(
                new GridLayout(1, 5, 15, 15)
        );

        stats.setOpaque(false);
        stats.setBorder(
                BorderFactory.createEmptyBorder(40, 0, 0, 0)
        );

        stats.add(createStat("Total Students", totalStudentsValue));
        stats.add(createStat("Present Today", presentValue));
        stats.add(createStat("Absent Today", absentValue));
        stats.add(createStat("Late Today", lateValue));
        stats.add(createStat("Excused Today", excusedValue));

        panel.add(stats, BorderLayout.CENTER);

        return panel;
    }

    // ================= STATISTICS CARDS =================

    private JPanel createStat(String title, JLabel number) {

        JPanel card = new JPanel();

        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(225, 230, 235)
                        ),
                        BorderFactory.createEmptyBorder(
                                25, 15, 25, 15
                        )
                )
        );

        JLabel name = new JLabel(title);
        name.setForeground(Color.GRAY);
        name.setFont(new Font("Arial", Font.PLAIN, 13));

        number.setFont(new Font("Arial", Font.BOLD, 32));
        number.setForeground(BLUE);

        card.add(name);
        card.add(Box.createVerticalStrut(15));
        card.add(number);

        return card;
    }

    // ================= UPDATE DASHBOARD =================

    private void updateDashboard() {

        String today = LocalDate.now().toString();

        int totalStudents = Database.getTotalStudents();
        int present = Database.getPresentCount(today);
        int absent = Database.getAbsentCount(today);
        int late = Database.getLateCount(today);
        int excused = Database.getExcusedCount(today);

        totalStudentsValue.setText(String.valueOf(totalStudents));
        presentValue.setText(String.valueOf(present));
        absentValue.setText(String.valueOf(absent));
        lateValue.setText(String.valueOf(late));
        excusedValue.setText(String.valueOf(excused));

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // ================= STUDENTS PAGE =================

    private JPanel createStudentsPanel() {
        return new StudentsPanel();
    }

    // ================= ATTENDANCE PAGE =================

    private JPanel createAttendancePanel() {
        return new AttendancePanel(currentUser);
    }

    // ================= REPORTS PAGE =================

    private JPanel createReportsPanel() {
        return new ReportsPanel();
    }
}
