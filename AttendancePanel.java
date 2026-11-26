package sims;

import java.awt.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AttendancePanel extends JPanel {
    private final JTextField date = new JTextField(LocalDate.now().toString(), 10);
    private final JComboBox<String> course = new JComboBox<>();
    private final JTable table = new JTable();

    public AttendancePanel() {
        setLayout(new BorderLayout(5, 5));
        try {
            course.addItem("ALL");
            DefaultTableModel m = Db.query("SELECT code FROM courses ORDER BY code");
            for (int i = 0; i < m.getRowCount(); i++) course.addItem(m.getValueAt(i, 0).toString());
        } catch (Exception e) { Ui.error(this, e); }

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Date (YYYY-MM-DD):")); top.add(date);
        top.add(new JLabel("Course:")); top.add(course);
        top.add(Ui.btn("Load Students", e -> load()));
        top.add(Ui.btn("Mark All Present", e -> setAll(true)));
        top.add(Ui.btn("Save Attendance", e -> save()));
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void load() {
        try {
            LocalDate.parse(date.getText().trim());
            String c = String.valueOf(course.getSelectedItem());
            DefaultTableModel q = Db.query(
                "SELECT s.roll_no, s.name, COALESCE(a.status,'P') AS st FROM students s " +
                "LEFT JOIN courses c ON c.id=s.course_id LEFT JOIN attendance a ON a.roll_no=s.roll_no AND a.date=? " +
                "WHERE ?='ALL' OR c.code=? ORDER BY s.roll_no", date.getText().trim(), c, c);
            DefaultTableModel m = new DefaultTableModel(new Object[] { "Roll No", "Name", "Present" }, 0) {
                @Override public Class<?> getColumnClass(int i) { return i == 2 ? Boolean.class : String.class; }
                @Override public boolean isCellEditable(int r, int c) { return c == 2; }
            };
            for (int i = 0; i < q.getRowCount(); i++)
                m.addRow(new Object[] { q.getValueAt(i, 0), q.getValueAt(i, 1), "P".equals(q.getValueAt(i, 2)) });
            table.setModel(m);
        } catch (java.time.format.DateTimeParseException e) {
            Ui.info(this, "Enter date as YYYY-MM-DD.");
        } catch (Exception e) { Ui.error(this, e); }
    }

    private void setAll(boolean v) {
        for (int i = 0; i < table.getRowCount(); i++) table.setValueAt(v, i, 2);
    }

    private void save() {
        if (table.getRowCount() == 0) { Ui.info(this, "Load students first."); return; }
        try {
            for (int i = 0; i < table.getRowCount(); i++) {
                boolean p = (Boolean) table.getValueAt(i, 2);
                Db.update("INSERT INTO attendance(roll_no,date,status) VALUES(?,?,?) " +
                    "ON CONFLICT(roll_no,date) DO UPDATE SET status=excluded.status",
                    table.getValueAt(i, 0), date.getText().trim(), p ? "P" : "A");
            }
            Ui.info(this, "Attendance saved for " + date.getText().trim());
        } catch (Exception e) { Ui.error(this, e); }
    }
}
