package sims;

import java.awt.*;
import java.awt.event.ActionListener;
import javax.swing.*;

/** Small Swing helpers shared by all screens. */
public class Ui {
    public static JButton btn(String text, ActionListener a) {
        JButton b = new JButton(text);
        b.addActionListener(a);
        return b;
    }

    public static void error(Component parent, Exception e) {
        String m = e.getMessage() == null ? e.toString() : e.getMessage();
        if (m.contains("UNIQUE")) m = "This record already exists.";
        else if (m.contains("FOREIGN KEY")) m = "Student with this Roll No does not exist.";
        JOptionPane.showMessageDialog(parent, m, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String msg) {
        return JOptionPane.showConfirmDialog(parent, msg, "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /** Adds "label: field" rows into a GridBagLayout form panel. */
    public static void row(JPanel p, int y, String label, JComponent f) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 5, 3, 5);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0; g.gridy = y;
        p.add(new JLabel(label), g);
        g.gridx = 1; g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;
        p.add(f, g);
    }

    public static boolean blank(String s) { return s == null || s.trim().isEmpty(); }
}
