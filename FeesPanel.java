package sims;

import java.awt.*;
import java.time.LocalDate;
import javax.swing.*;

public class FeesPanel extends JPanel {
    private final JTextField roll = new JTextField(8), amount = new JTextField(8),
            date = new JTextField(LocalDate.now().toString(), 9), note = new JTextField(12);
    private final JLabel summary = new JLabel(" ");
    private final JTable table = new JTable();

    public FeesPanel(boolean admin) {
        setLayout(new BorderLayout(5, 5));
        JPanel f = new JPanel(new FlowLayout(FlowLayout.LEFT));
        f.add(new JLabel("Roll No:")); f.add(roll);
        f.add(Ui.btn("Show History", e -> load()));
        if (admin) {
            f.add(new JLabel("Amount:")); f.add(amount);
            f.add(new JLabel("Date:")); f.add(date);
            f.add(new JLabel("Note:")); f.add(note);
            f.add(Ui.btn("Add Payment", e -> add()));
        }
        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(f); top.add(summary);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void load() {
        try {
            String r = roll.getText().trim();
            if (Db.scalar("SELECT COUNT(*) FROM students WHERE roll_no=?", r).equals("0")) {
                summary.setText("  No such student."); table.setModel(new javax.swing.table.DefaultTableModel()); return; }
            table.setModel(Db.query("SELECT id AS ID, paid_on AS Date, amount AS Amount, note AS Note FROM fees WHERE roll_no=? ORDER BY paid_on", r));
            double total = Double.parseDouble(Db.scalar("SELECT total_fee FROM students WHERE roll_no=?", r));
            String ps = Db.scalar("SELECT SUM(amount) FROM fees WHERE roll_no=?", r);
            double paid = ps.isEmpty() ? 0 : Double.parseDouble(ps);
            summary.setText(String.format("  %s  |  Total: %.2f   Paid: %.2f   Due: %.2f",
                Db.scalar("SELECT name FROM students WHERE roll_no=?", r), total, paid, total - paid));
        } catch (Exception e) { Ui.error(this, e); }
    }

    private void add() {
        try {
            double a = Double.parseDouble(amount.getText().trim());
            if (a <= 0) { Ui.info(this, "Amount must be positive."); return; }
            LocalDate.parse(date.getText().trim());
            Db.update("INSERT INTO fees(roll_no,amount,paid_on,note) VALUES(?,?,?,?)",
                roll.getText().trim(), a, date.getText().trim(), note.getText().trim());
            amount.setText(""); note.setText(""); load();
        } catch (NumberFormatException | java.time.format.DateTimeParseException e) {
            Ui.info(this, "Enter a valid amount and date (YYYY-MM-DD).");
        } catch (Exception e) { Ui.error(this, e); }
    }
}
