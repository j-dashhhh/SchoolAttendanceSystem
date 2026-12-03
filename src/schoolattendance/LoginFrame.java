package schoolattendance;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame() {

        setTitle("School Attendance System");
        setSize(500, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel main = new JPanel(new GridBagLayout());
        main.setBackground(new Color(243, 246, 250));

        JPanel card = new JPanel();
        card.setPreferredSize(new Dimension(350, 400));
        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(30, 35, 30, 35));

        JLabel title = new JLabel("SCHOOL ATTENDANCE");
        title.setFont(new Font("Arial", Font.BOLD, 21));
        title.setForeground(new Color(19, 45, 76));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Management System");
        subtitle.setForeground(Color.GRAY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        usernameField = new JTextField();
        passwordField = new JPasswordField();

        styleField(usernameField);
        styleField(passwordField);

        JButton loginButton = new JButton("SIGN IN");
        loginButton.setBackground(new Color(37, 117, 210));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        loginButton.addActionListener(e -> login());

        card.add(title);
        card.add(Box.createVerticalStrut(8));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(35));

        card.add(new JLabel("Username"));
        card.add(Box.createVerticalStrut(7));
        card.add(usernameField);

        card.add(Box.createVerticalStrut(18));

        card.add(new JLabel("Password"));
        card.add(Box.createVerticalStrut(7));
        card.add(passwordField);

        card.add(Box.createVerticalStrut(28));
        card.add(loginButton);

        main.add(card);
        add(main);
    }



    private void styleField(JTextField field) {
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setFont(new Font("Arial", Font.PLAIN, 14));
    }

    private void login() {

        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        User user = Database.authenticate(username, password);

        if (user == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid username or password!"
            );
            return;
        }

        dispose();

        new MainFrame(user).setVisible(true);
    }
}