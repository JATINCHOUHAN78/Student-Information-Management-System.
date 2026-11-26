package sims;

import java.awt.*;
import javax.swing.*;

public class LoginFrame extends JFrame {
    private final JTextField user = new JTextField(15);
    private final JPasswordField pass = new JPasswordField(15);

    public LoginFrame() {
        super("Student Information Management System - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        Ui.row(form, 0, "Username:", user);
        Ui.row(form, 1, "Password:", pass);
        JButton login = Ui.btn("Login", e -> doLogin());
        getRootPane().setDefaultButton(login);

        JLabel title = new JLabel("Student Information Management System", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        title.setBorder(BorderFactory.createEmptyBorder(15, 10, 0, 10));
        JLabel hint = new JLabel("Default: admin/admin123, teacher/teacher123", SwingConstants.CENTER);
        hint.setFont(hint.getFont().deriveFont(10f));
        JPanel south = new JPanel(new GridLayout(2, 1));
        JPanel bp = new JPanel(); bp.add(login);
        south.add(bp); south.add(hint);

        add(title, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }

    private void doLogin() {
        try {
            String u = user.getText().trim();
            String role = Db.scalar("SELECT role FROM users WHERE username=? AND password=?",
                    u, Db.hash(new String(pass.getPassword())));
            if (role.isEmpty()) {
                Ui.info(this, "Invalid username or password.");
                return;
            }
            dispose();
            new DashboardFrame(u, role).setVisible(true);
        } catch (Exception ex) { Ui.error(this, ex); }
    }
}
