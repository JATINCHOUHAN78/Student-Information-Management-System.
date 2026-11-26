package sims;

import java.awt.*;
import javax.swing.*;

/** Main window. Tabs shown depend on the logged-in role. */
public class DashboardFrame extends JFrame {
    public DashboardFrame(String username, String role) {
        super("SIMS - " + username + " (" + role + ")");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JTabbedPane tabs = new JTabbedPane();

        if (role.equals("STUDENT")) {
            tabs.addTab("My Details", new MyDetailsPanel(username));
        } else {
            boolean admin = role.equals("ADMIN");
            tabs.addTab("Students", new StudentPanel(admin));
            if (admin) tabs.addTab("Courses", new CoursesPanel());
            tabs.addTab("Attendance", new AttendancePanel());
            tabs.addTab("Marks", new MarksPanel());
            tabs.addTab("Fees", new FeesPanel(admin));
            tabs.addTab("Reports", new ReportsPanel());
        }

        JButton logout = Ui.btn("Logout", e -> { dispose(); new LoginFrame().setVisible(true); });
        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        top.add(new JLabel("Logged in as: " + username + "   "));
        top.add(logout);
        add(top, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        setSize(950, 600);
        setLocationRelativeTo(null);
    }
}
