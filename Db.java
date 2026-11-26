package sims;

import java.security.MessageDigest;
import java.sql.*;
import java.util.Vector;
import javax.swing.table.DefaultTableModel;

/** Database helper: connection, schema creation, and simple query utilities. */
public class Db {
    static String URL = "jdbc:sqlite:sims.db";

    public static Connection conn() throws SQLException {
        Connection c = DriverManager.getConnection(URL);
        try (Statement s = c.createStatement()) { s.execute("PRAGMA foreign_keys=ON"); }
        return c;
    }

    public static void init() throws SQLException {
        String[] ddl = {
            "CREATE TABLE IF NOT EXISTS users(id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT UNIQUE NOT NULL, password TEXT NOT NULL, role TEXT NOT NULL)",
            "CREATE TABLE IF NOT EXISTS courses(id INTEGER PRIMARY KEY AUTOINCREMENT, code TEXT UNIQUE NOT NULL, name TEXT NOT NULL)",
            "CREATE TABLE IF NOT EXISTS students(roll_no TEXT PRIMARY KEY, name TEXT NOT NULL, email TEXT, phone TEXT, course_id INTEGER, year INTEGER, total_fee REAL DEFAULT 0, address TEXT, FOREIGN KEY(course_id) REFERENCES courses(id))",
            "CREATE TABLE IF NOT EXISTS attendance(id INTEGER PRIMARY KEY AUTOINCREMENT, roll_no TEXT NOT NULL, date TEXT NOT NULL, status TEXT NOT NULL, UNIQUE(roll_no,date), FOREIGN KEY(roll_no) REFERENCES students(roll_no) ON DELETE CASCADE)",
            "CREATE TABLE IF NOT EXISTS marks(id INTEGER PRIMARY KEY AUTOINCREMENT, roll_no TEXT NOT NULL, subject TEXT NOT NULL, exam TEXT NOT NULL, marks REAL NOT NULL, max_marks REAL NOT NULL, FOREIGN KEY(roll_no) REFERENCES students(roll_no) ON DELETE CASCADE)",
            "CREATE TABLE IF NOT EXISTS fees(id INTEGER PRIMARY KEY AUTOINCREMENT, roll_no TEXT NOT NULL, amount REAL NOT NULL, paid_on TEXT NOT NULL, note TEXT, FOREIGN KEY(roll_no) REFERENCES students(roll_no) ON DELETE CASCADE)"
        };
        try (Connection c = conn(); Statement s = c.createStatement()) {
            for (String q : ddl) s.execute(q);
        }
        if (scalar("SELECT COUNT(*) FROM users").equals("0")) {
            update("INSERT INTO users(username,password,role) VALUES(?,?,?)", "admin", hash("admin123"), "ADMIN");
            update("INSERT INTO users(username,password,role) VALUES(?,?,?)", "teacher", hash("teacher123"), "TEACHER");
        }
        if (scalar("SELECT COUNT(*) FROM courses").equals("0")) {
            update("INSERT INTO courses(code,name) VALUES(?,?)", "CSE", "B.Tech Computer Science");
            update("INSERT INTO courses(code,name) VALUES(?,?)", "IT", "B.Tech Information Technology");
            update("INSERT INTO courses(code,name) VALUES(?,?)", "ECE", "B.Tech Electronics & Communication");
        }
    }

    public static String hash(String s) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(s.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    private static void bind(PreparedStatement ps, Object[] p) throws SQLException {
        for (int i = 0; i < p.length; i++) ps.setObject(i + 1, p[i]);
    }

    public static int update(String sql, Object... p) throws SQLException {
        try (Connection c = conn(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, p);
            return ps.executeUpdate();
        }
    }

    /** Returns first column of first row as String, or "" if none/null. */
    public static String scalar(String sql, Object... p) throws SQLException {
        try (Connection c = conn(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, p);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getObject(1) != null) return rs.getString(1);
                return "";
            }
        }
    }

    /** Runs a SELECT and returns a read-only table model. */
    public static DefaultTableModel query(String sql, Object... p) throws SQLException {
        try (Connection c = conn(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, p);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                int n = md.getColumnCount();
                Vector<String> cols = new Vector<>();
                for (int i = 1; i <= n; i++) cols.add(md.getColumnLabel(i));
                Vector<Vector<Object>> rows = new Vector<>();
                while (rs.next()) {
                    Vector<Object> r = new Vector<>();
                    for (int i = 1; i <= n; i++) r.add(rs.getObject(i));
                    rows.add(r);
                }
                return new DefaultTableModel(rows, cols) {
                    @Override public boolean isCellEditable(int r, int c) { return false; }
                };
            }
        }
    }
}
