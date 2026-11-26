package sims;

import java.awt.*;
import javax.swing.*;

public class MarksPanel extends JPanel {
    private final JTextField roll = new JTextField(8), subject = new JTextField(12),
            marks = new JTextField(5), max = new JTextField("100", 5), filter = new JTextField(8);
    private final JComboBox<String> exam = new JComboBox<>(new String[] { "Mid Sem 1", "Mid Sem 2", "End Sem", "Practical" });
    private final JTable table = new JTable();

    public MarksPanel() {
        setLayout(new BorderLayout(5, 5));
        JPanel f = new JPanel(new FlowLayout(FlowLayout.LEFT));
        f.add(new JLabel("Roll No:")); f.add(roll);
        f.add(new JLabel("Subject:")); f.add(subject);
        f.add(new JLabel("Exam:")); f.add(exam);
        f.add(new JLabel("Marks:")); f.add(marks);
        f.add(new JLabel("Out of:")); f.add(max);
        f.add(Ui.btn("Add Marks", e -> add()));
        JPanel g = new JPanel(new FlowLayout(FlowLayout.LEFT));
        g.add(new JLabel("Filter by Roll No:")); g.add(filter);
        g.add(Ui.btn("Show", e -> load()));
        g.add(Ui.btn("Delete Selected", e -> delete()));
        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(f); top.add(g);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        load();
    }

    private void load() {
        try {
            table.setModel(Db.query(
                "SELECT m.id AS ID, m.roll_no AS RollNo, s.name AS Name, m.subject AS Subject, m.exam AS Exam, " +
                "m.marks AS Marks, m.max_marks AS OutOf, ROUND(m.marks*100.0/m.max_marks,1) AS Percent " +
                "FROM marks m JOIN students s ON s.roll_no=m.roll_no WHERE m.roll_no LIKE ? ORDER BY m.roll_no, m.subject",
                "%" + filter.getText().trim() + "%"));
        } catch (Exception e) { Ui.error(this, e); }
    }

    private void add() {
        if (Ui.blank(roll.getText()) || Ui.blank(subject.getText())) { Ui.info(this, "Roll No and Subject are required."); return; }
        try {
            double m = Double.parseDouble(marks.getText().trim()), mx = Double.parseDouble(max.getText().trim());
            if (mx <= 0 || m < 0 || m > mx) { Ui.info(this, "Marks must be between 0 and max marks."); return; }
            Db.update("INSERT INTO marks(roll_no,subject,exam,marks,max_marks) VALUES(?,?,?,?,?)",
                roll.getText().trim(), subject.getText().trim(), exam.getSelectedItem(), m, mx);
            marks.setText(""); subject.setText(""); load();
        } catch (NumberFormatException e) { Ui.info(this, "Marks and Out of must be numbers.");
        } catch (Exception e) { Ui.error(this, e); }
    }

    private void delete() {
        int r = table.getSelectedRow();
        if (r < 0) { Ui.info(this, "Select a row first."); return; }
        try {
            if (Ui.confirm(this, "Delete this marks entry?")) { Db.update("DELETE FROM marks WHERE id=?", table.getValueAt(r, 0)); load(); }
        } catch (Exception e) { Ui.error(this, e); }
    }
}
