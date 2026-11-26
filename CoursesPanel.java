package sims;

import java.awt.*;
import javax.swing.*;

public class CoursesPanel extends JPanel {
    private final JTextField code = new JTextField(10), name = new JTextField(25);
    private final JTable table = new JTable();

    public CoursesPanel() {
        setLayout(new BorderLayout(5, 5));
        JPanel f = new JPanel(new FlowLayout(FlowLayout.LEFT));
        f.add(new JLabel("Code:")); f.add(code);
        f.add(new JLabel("Name:")); f.add(name);
        f.add(Ui.btn("Add Course", e -> add()));
        f.add(Ui.btn("Delete Selected", e -> delete()));
        add(f, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        load();
    }

    private void load() {
        try { table.setModel(Db.query("SELECT id AS ID, code AS Code, name AS Name FROM courses ORDER BY code")); }
        catch (Exception e) { Ui.error(this, e); }
    }

    private void add() {
        if (Ui.blank(code.getText()) || Ui.blank(name.getText())) { Ui.info(this, "Enter code and name."); return; }
        try {
            Db.update("INSERT INTO courses(code,name) VALUES(?,?)", code.getText().trim().toUpperCase(), name.getText().trim());
            code.setText(""); name.setText(""); load();
        } catch (Exception e) { Ui.error(this, e); }
    }

    private void delete() {
        int r = table.getSelectedRow();
        if (r < 0) { Ui.info(this, "Select a course first."); return; }
        try {
            String id = table.getValueAt(r, 0).toString();
            if (!Db.scalar("SELECT COUNT(*) FROM students WHERE course_id=?", id).equals("0")) {
                Ui.info(this, "Students are enrolled in this course. Cannot delete."); return;
            }
            if (Ui.confirm(this, "Delete this course?")) { Db.update("DELETE FROM courses WHERE id=?", id); load(); }
        } catch (Exception e) { Ui.error(this, e); }
    }
}
