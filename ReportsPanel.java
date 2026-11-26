package sims;

import java.awt.*;
import java.io.*;
import javax.swing.*;
import javax.swing.table.TableModel;

public class ReportsPanel extends JPanel {
    private final JComboBox<String> type = new JComboBox<>(new String[] {
        "Student List", "Attendance Summary", "Result Summary", "Fee Dues" });
    private final JTable table = new JTable();

    public ReportsPanel() {
        setLayout(new BorderLayout(5, 5));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Report:")); top.add(type);
        top.add(Ui.btn("Generate", e -> generate()));
        top.add(Ui.btn("Export CSV (Excel)", e -> export()));
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void generate() {
        String sql;
        switch (type.getSelectedIndex()) {
            case 1:
                sql = "SELECT s.roll_no AS RollNo, s.name AS Name, COUNT(a.id) AS TotalDays, " +
                      "COALESCE(SUM(a.status='P'),0) AS Present, COALESCE(ROUND(100.0*SUM(a.status='P')/COUNT(a.id),1),0) AS Percent " +
                      "FROM students s LEFT JOIN attendance a ON a.roll_no=s.roll_no GROUP BY s.roll_no ORDER BY s.roll_no"; break;
            case 2:
                sql = "SELECT s.roll_no AS RollNo, s.name AS Name, COUNT(m.id) AS Entries, COALESCE(SUM(m.marks),0) AS Obtained, " +
                      "COALESCE(SUM(m.max_marks),0) AS OutOf, COALESCE(ROUND(100.0*SUM(m.marks)/SUM(m.max_marks),1),0) AS Percent " +
                      "FROM students s LEFT JOIN marks m ON m.roll_no=s.roll_no GROUP BY s.roll_no ORDER BY s.roll_no"; break;
            case 3:
                sql = "SELECT s.roll_no AS RollNo, s.name AS Name, s.total_fee AS TotalFee, COALESCE(SUM(f.amount),0) AS Paid, " +
                      "s.total_fee-COALESCE(SUM(f.amount),0) AS Due FROM students s LEFT JOIN fees f ON f.roll_no=s.roll_no " +
                      "GROUP BY s.roll_no ORDER BY Due DESC"; break;
            default:
                sql = "SELECT s.roll_no AS RollNo, s.name AS Name, c.code AS Course, s.year AS Year, s.phone AS Phone, s.email AS Email " +
                      "FROM students s LEFT JOIN courses c ON c.id=s.course_id ORDER BY s.roll_no";
        }
        try { table.setModel(Db.query(sql)); } catch (Exception e) { Ui.error(this, e); }
    }

    private void export() {
        TableModel m = table.getModel();
        if (m.getColumnCount() == 0) { Ui.info(this, "Generate a report first."); return; }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(type.getSelectedItem().toString().replace(' ', '_') + ".csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (PrintWriter w = new PrintWriter(fc.getSelectedFile(), "UTF-8")) {
            for (int c = 0; c < m.getColumnCount(); c++) w.print((c > 0 ? "," : "") + m.getColumnName(c));
            w.println();
            for (int r = 0; r < m.getRowCount(); r++) {
                for (int c = 0; c < m.getColumnCount(); c++) {
                    Object o = m.getValueAt(r, c);
                    w.print((c > 0 ? "," : "") + "\"" + (o == null ? "" : o.toString().replace("\"", "\"\"")) + "\"");
                }
                w.println();
            }
            Ui.info(this, "Exported to " + fc.getSelectedFile().getName());
        } catch (Exception e) { Ui.error(this, e); }
    }
}
