package gui;

import database.AppUser;
import database.Util;
import java.awt.*;
import java.io.File;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import ui.Theme;
import ui.Widgets;

/**
 * Shows a printable bill / pay slip after a payment is saved (or when the Bill button is pressed).
 * Build the text with {@link Bill}, then call {@link #show}.
 */
public final class BillDialog {

    private static final int W = 44;     // characters per line on the receipt

    private BillDialog() { }

    /** Small helper that lays out a receipt as aligned monospaced text. */
    public static final class Bill {
        private final StringBuilder sb = new StringBuilder();

        public Bill(String heading, String billNo) {
            line('=');
            center("GREENLEAF FITNESS CENTER");
            center(heading);
            line('=');
            pair("Bill No", billNo);
            pair("Printed", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            pair("Issued by", AppUser.name.isEmpty() ? "-" : AppUser.name);
            line('-');
        }

        public Bill pair(String label, String value) {
            String l = label + ":";
            String v = value == null ? "-" : value;
            int gap = W - l.length() - v.length();
            sb.append(l).append(" ".repeat(Math.max(1, gap))).append(v).append('\n');
            return this;
        }

        public Bill line(char c) { sb.append(String.valueOf(c).repeat(W)).append('\n'); return this; }

        public Bill center(String t) {
            sb.append(" ".repeat(Math.max(0, (W - t.length()) / 2))).append(t).append('\n');
            return this;
        }

        public Bill blank() { sb.append('\n'); return this; }

        public Bill total(String label, double amount) {
            line('-');
            pair(label, Util.money(amount));
            line('=');
            return this;
        }

        public Bill footer(String... lines) {
            blank();
            for (String t : lines) center(t);
            return this;
        }

        @Override public String toString() { return sb.toString(); }
    }

    public static void show(Component parent, String title, String text, String fileName) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog dlg = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);

        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setBackground(Color.WHITE);
        area.setForeground(Color.BLACK);
        area.setBorder(new EmptyBorder(18, 22, 18, 22));

        JScrollPane sp = new JScrollPane(area);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        sp.setPreferredSize(new Dimension(500, 460));

        Widgets.Btn print = Widgets.primary("Print");
        Widgets.Btn save = Widgets.ghost("Save as text");
        Widgets.Btn close = Widgets.ghost("Close");
        print.addActionListener(e -> {
            try {
                area.print(null, null, true, null, null, true);
            } catch (Exception ex) {
                GreenOptionPane.apply(); JOptionPane.showMessageDialog(dlg, "Could not print: " + ex.getMessage(), "Print", JOptionPane.ERROR_MESSAGE);
            }
        });
        save.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            GreenOptionPane.style(fc);
            fc.setSelectedFile(new File(fileName + ".txt"));
            if (fc.showSaveDialog(dlg) != JFileChooser.APPROVE_OPTION) return;
            try (PrintWriter w = new PrintWriter(fc.getSelectedFile(), "UTF-8")) {
                w.print(text);
                GreenOptionPane.apply(); JOptionPane.showMessageDialog(dlg, "Saved to\n" + fc.getSelectedFile().getAbsolutePath(), "GreenLeaf", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                GreenOptionPane.apply(); JOptionPane.showMessageDialog(dlg, "Could not write file: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        close.addActionListener(e -> dlg.dispose());

        JPanel btns = Widgets.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.add(save);
        btns.add(close);
        btns.add(print);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Theme.BG);
        root.setBorder(new EmptyBorder(18, 22, 16, 22));
        root.add(Widgets.label(title, 18f, true, Theme.TEXT), BorderLayout.NORTH);
        root.add(sp, BorderLayout.CENTER);
        root.add(btns, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.getRootPane().setDefaultButton(print);
        dlg.pack();
        dlg.setLocationRelativeTo(parent);
        dlg.setVisible(true);
    }
}
