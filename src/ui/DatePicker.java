package ui;

import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** yyyy-MM-dd text field with a drop-down calendar. */
public class DatePicker extends JPanel {

    private final Widgets.Field field = new Widgets.Field(10);
    private final Widgets.Btn open = new Widgets.Btn("Pick", Widgets.Kind.GHOST);
    private YearMonth shown = YearMonth.now();

    public DatePicker() {
        super(new BorderLayout(6, 0));
        setOpaque(false);
        field.setText(LocalDate.now().toString());
        open.setBorder(new EmptyBorder(9, 12, 9, 12));
        open.addActionListener(e -> showPopup());
        add(field, BorderLayout.CENTER);
        add(open, BorderLayout.EAST);
    }

    public String getText() { return field.getText().trim(); }

    public LocalDate getDate() {
        try { return LocalDate.parse(getText()); } catch (Exception e) { return null; }
    }

    public void setDate(LocalDate d) { field.setText(d == null ? "" : d.toString()); }

    @Override
    public void setEnabled(boolean b) { super.setEnabled(b); field.setEnabled(b); open.setEnabled(b); }

    private void showPopup() {
        LocalDate cur = getDate();
        shown = cur == null ? YearMonth.now() : YearMonth.from(cur);
        JPopupMenu pm = new JPopupMenu();
        pm.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        pm.setBackground(Theme.CARD);
        build(pm);
        pm.show(this, 0, getHeight() + 4);
    }

    private void build(JPopupMenu pm) {
        pm.removeAll();
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(Theme.CARD);
        p.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        Widgets.Btn prev = new Widgets.Btn("<", Widgets.Kind.GHOST), next = new Widgets.Btn(">", Widgets.Kind.GHOST);
        prev.addActionListener(e -> { shown = shown.minusMonths(1); build(pm); pm.pack(); pm.repaint(); });
        next.addActionListener(e -> { shown = shown.plusMonths(1); build(pm); pm.pack(); pm.repaint(); });
        JLabel t = Widgets.label(shown.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + shown.getYear(),
                14f, true, Theme.TEXT);
        t.setHorizontalAlignment(SwingConstants.CENTER);
        head.add(prev, BorderLayout.WEST);
        head.add(t, BorderLayout.CENTER);
        head.add(next, BorderLayout.EAST);
        p.add(head, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(0, 7, 3, 3));
        grid.setOpaque(false);
        for (DayOfWeek d : DayOfWeek.values()) {
            JLabel l = Widgets.label(d.getDisplayName(TextStyle.SHORT, Locale.ENGLISH).substring(0, 2), 11f, true, Theme.MUTED);
            l.setHorizontalAlignment(SwingConstants.CENTER);
            grid.add(l);
        }
        int offset = shown.atDay(1).getDayOfWeek().getValue() - 1;
        for (int i = 0; i < offset; i++) grid.add(new JLabel());
        LocalDate selected = getDate();
        for (int d = 1; d <= shown.lengthOfMonth(); d++) {
            LocalDate date = shown.atDay(d);
            boolean sel = date.equals(selected), today = date.equals(LocalDate.now());
            JButton b = new JButton(String.valueOf(d));
            b.setFocusPainted(false);
            b.setBorderPainted(false);
            b.setMargin(new Insets(4, 0, 4, 0));
            b.setFont(Theme.font(Font.PLAIN, 12f));
            b.setPreferredSize(new Dimension(34, 30));
            b.setBackground(sel ? Theme.GREEN : Theme.CARD_ALT);
            b.setForeground(sel ? Color.WHITE : today ? Theme.GREEN : Theme.TEXT);
            b.setOpaque(true);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.addActionListener(e -> { setDate(date); pm.setVisible(false); });
            grid.add(b);
        }
        p.add(grid, BorderLayout.CENTER);
        pm.add(p);
    }
}
