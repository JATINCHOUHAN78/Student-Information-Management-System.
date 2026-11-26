package sims;

import java.awt.*;
import javax.swing.*;

/** Read-only view for a logged-in student (username = roll no). */
public class MyDetailsPanel extends JPanel {
    public MyDetailsPanel(String roll) {
        setLayout(new BorderLayout(5, 5));
        JTextArea info = new JTextArea(8, 40);
        info.setEditable(false);
        info.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JTable marks = new JTable();
        try {
            String name = Db.scalar("SELECT name FROM students WHERE roll_no=?", roll);
            String course = Db.scalar("SELECT c.name FROM students s LEFT JOIN courses c ON c.id=s.course_id WHERE s.roll_no=?", roll);
            String year = Db.scalar("SELECT year FROM students WHERE roll_no=?", roll);
            String tot = Db.scalar("SELECT COUNT(*) FROM attendance WHERE roll_no=?", roll);
            String pres = Db.scalar("SELECT COUNT(*) FROM attendance WHERE roll_no=? AND status='P'", roll);
            double pct = tot.equals("0") ? 0 : 100.0 * Integer.parseInt(pres) / Integer.parseInt(tot);
            String fee = Db.scalar("SELECT total_fee FROM students WHERE roll_no=?", roll);
            String paid = Db.scalar("SELECT SUM(amount) FROM fees WHERE roll_no=?", roll);
            double total = fee.isEmpty() ? 0 : Double.parseDouble(fee), p = paid.isEmpty() ? 0 : Double.parseDouble(paid);
            info.setText(String.format(
                "Roll No    : %s%nName       : %s%nCourse     : %s%nYear       : %s%n%n" +
                "Attendance : %s/%s days (%.1f%%)%nFees       : Total %.2f | Paid %.2f | Due %.2f",
                roll, name, course, year, pres, tot, pct, total, p, total - p));
            marks.setModel(Db.query("SELECT subject AS Subject, exam AS Exam, marks AS Marks, max_marks AS OutOf, " +
                "ROUND(marks*100.0/max_marks,1) AS Percent FROM marks WHERE roll_no=? ORDER BY subject", roll));
        } catch (Exception e) { Ui.error(this, e); }
        info.setBorder(BorderFactory.createTitledBorder("My Profile"));
        add(info, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(marks);
        sp.setBorder(BorderFactory.createTitledBorder("My Marks"));
        add(sp, BorderLayout.CENTER);
    }
}
