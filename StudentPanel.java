package sims;

import java.awt.*;
import javax.swing.*;

public class StudentPanel extends JPanel {
    private final JTextField roll = new JTextField(15), name = new JTextField(15), email = new JTextField(15),
            phone = new JTextField(15), year = new JTextField(15), fee = new JTextField(15),
            address = new JTextField(15), search = new JTextField(15);
    private final JComboBox<String> course = new JComboBox<>();
    private final JTable table = new JTable();
    private final boolean editable;

    public StudentPanel(boolean editable) {
        this.editable = editable;
        setLayout(new BorderLayout(5, 5));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Student Details"));
        Ui.row(form, 0, "Roll No:", roll);
        Ui.row(form, 1, "Name:", name);
        Ui.row(form, 2, "Email:", email);
        Ui.row(form, 3, "Phone:", phone);
        Ui.row(form, 4, "Course:", course);
        Ui.row(form, 5, "Year (1-4):", year);
        Ui.row(form, 6, "Total Fee:", fee);
        Ui.row(form, 7, "Address:", address);

        JPanel btns = new JPanel(new GridLayout(0, 2, 5, 5));
        if (editable) {
            btns.add(Ui.btn("Add", e -> add()));
            btns.add(Ui.btn("Update", e -> update()));
            btns.add(Ui.btn("Delete", e -> delete()));
        }
        btns.add(Ui.btn("Clear", e -> clear()));
        JPanel west = new JPanel(new BorderLayout());
        west.add(form, BorderLayout.CENTER);
        west.add(btns, BorderLayout.SOUTH);
        west.setPreferredSize(new Dimension(300, 0));
        add(west, BorderLayout.WEST);

        JPanel sp = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sp.add(new JLabel("Search (roll / name):")); sp.add(search);
        sp.add(Ui.btn("Search", e -> load()));
        JPanel right = new JPanel(new BorderLayout());
        right.add(sp, BorderLayout.NORTH);
        right.add(new JScrollPane(table), BorderLayout.CENTER);
        add(right, BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) fillFromRow(); });
        loadCourses();
        load();
    }

    private void loadCourses() {
        try {
            course.removeAllItems();
            javax.swing.table.DefaultTableModel m = Db.query("SELECT code FROM courses ORDER BY code");
            for (int i = 0; i < m.getRowCount(); i++) course.addItem(m.getValueAt(i, 0).toString());
        } catch (Exception e) { Ui.error(this, e); }
    }

    private void load() {
        try {
            String s = "%" + search.getText().trim() + "%";
            table.setModel(Db.query(
                "SELECT s.roll_no AS RollNo, s.name AS Name, s.email AS Email, s.phone AS Phone, c.code AS Course, " +
                "s.year AS Year, s.total_fee AS TotalFee, s.address AS Address FROM students s " +
                "LEFT JOIN courses c ON c.id=s.course_id WHERE s.roll_no LIKE ? OR s.name LIKE ? ORDER BY s.roll_no", s, s));
        } catch (Exception e) { Ui.error(this, e); }
    }

    private void fillFromRow() {
        int r = table.getSelectedRow();
        if (r < 0) return;
        roll.setText(val(r, 0)); name.setText(val(r, 1)); email.setText(val(r, 2)); phone.setText(val(r, 3));
        course.setSelectedItem(val(r, 4)); year.setText(val(r, 5)); fee.setText(val(r, 6)); address.setText(val(r, 7));
        roll.setEditable(false);
    }

    private String val(int r, int c) { Object o = table.getValueAt(r, c); return o == null ? "" : o.toString(); }

    private void clear() {
        roll.setText(""); name.setText(""); email.setText(""); phone.setText(""); year.setText("");
        fee.setText(""); address.setText(""); roll.setEditable(true); table.clearSelection();
    }

    private boolean valid() {
        if (Ui.blank(roll.getText()) || Ui.blank(name.getText())) { Ui.info(this, "Roll No and Name are required."); return false; }
        try {
            if (!Ui.blank(year.getText())) { int y = Integer.parseInt(year.getText().trim()); if (y < 1 || y > 4) throw new NumberFormatException(); }
            if (!Ui.blank(fee.getText())) Double.parseDouble(fee.getText().trim());
        } catch (NumberFormatException e) { Ui.info(this, "Year must be 1-4 and Fee must be a number."); return false; }
        if (!Ui.blank(email.getText()) && !email.getText().matches("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$")) {
            Ui.info(this, "Invalid email address."); return false; }
        if (!Ui.blank(phone.getText()) && !phone.getText().matches("\\d{10}")) {
            Ui.info(this, "Phone must be 10 digits."); return false; }
        return true;
    }

    private Object[] fields() throws Exception {
        String cid = Db.scalar("SELECT id FROM courses WHERE code=?", String.valueOf(course.getSelectedItem()));
        return new Object[] { name.getText().trim(), email.getText().trim(), phone.getText().trim(),
            cid.isEmpty() ? null : Integer.valueOf(cid),
            Ui.blank(year.getText()) ? null : Integer.valueOf(year.getText().trim()),
            Ui.blank(fee.getText()) ? 0.0 : Double.valueOf(fee.getText().trim()), address.getText().trim() };
    }

    private void add() {
        if (!valid()) return;
        try {
            Object[] f = fields();
            String r = roll.getText().trim();
            Db.update("INSERT INTO students(roll_no,name,email,phone,course_id,year,total_fee,address) VALUES(?,?,?,?,?,?,?,?)",
                r, f[0], f[1], f[2], f[3], f[4], f[5], f[6]);
            // Student login: username = roll no, default password = roll no
            Db.update("INSERT OR IGNORE INTO users(username,password,role) VALUES(?,?,'STUDENT')", r, Db.hash(r));
            clear(); load();
            Ui.info(this, "Student added. Login: " + r + " / " + r);
        } catch (Exception e) { Ui.error(this, e); }
    }

    private void update() {
        if (roll.isEditable()) { Ui.info(this, "Select a student from the table first."); return; }
        if (!valid()) return;
        try {
            Object[] f = fields();
            Db.update("UPDATE students SET name=?,email=?,phone=?,course_id=?,year=?,total_fee=?,address=? WHERE roll_no=?",
                f[0], f[1], f[2], f[3], f[4], f[5], f[6], roll.getText().trim());
            load(); Ui.info(this, "Updated.");
        } catch (Exception e) { Ui.error(this, e); }
    }

    private void delete() {
        if (roll.isEditable()) { Ui.info(this, "Select a student from the table first."); return; }
        if (!Ui.confirm(this, "Delete " + roll.getText() + " and all their attendance, marks and fee records?")) return;
        try {
            String r = roll.getText().trim();
            Db.update("DELETE FROM students WHERE roll_no=?", r);
            Db.update("DELETE FROM users WHERE username=? AND role='STUDENT'", r);
            clear(); load();
        } catch (Exception e) { Ui.error(this, e); }
    }
}
