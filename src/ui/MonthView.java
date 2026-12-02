package ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;
import javax.swing.JComponent;

/** Month calendar that highlights marked days (used on the trainer profile). */
public class MonthView extends JComponent {

    private YearMonth month = YearMonth.now();
    private Set<Integer> marked = new HashSet<>();
    private Consumer<YearMonth> onChange;
    private final Rectangle prev = new Rectangle(), next = new Rectangle();

    /** No-argument constructor so the calendar can be dropped into a NetBeans form; call setOnChange(..) afterwards. */
    public MonthView() { this(m -> { }); }

    public void setOnChange(Consumer<YearMonth> onChange) { this.onChange = onChange; }

    public MonthView(Consumer<YearMonth> onChange) {
        this.onChange = onChange;
        setPreferredSize(new Dimension(300, 250));
        setOpaque(false);
        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (prev.contains(e.getPoint())) { month = month.minusMonths(1); fire(); }
                else if (next.contains(e.getPoint())) { month = month.plusMonths(1); fire(); }
            }
        });
    }

    private void fire() { marked = new HashSet<>(); repaint(); onChange.accept(month); }

    public YearMonth getMonth() { return month; }

    public void setMarked(Set<Integer> days) { marked = days; repaint(); }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Widgets.aa(g);
        int w = getWidth();
        g.setFont(Theme.font(Font.BOLD, 14f));
        g.setColor(Theme.TEXT);
        String t = month.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + month.getYear();
        g.drawString(t, 4, 20);
        prev.setBounds(w - 60, 4, 26, 24);
        next.setBounds(w - 30, 4, 26, 24);
        g.setColor(Theme.CARD_ALT);
        g.fillRoundRect(prev.x, prev.y, prev.width, prev.height, 8, 8);
        g.fillRoundRect(next.x, next.y, next.width, next.height, 8, 8);
        g.setColor(Theme.TEXT);
        g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(prev.x + 15, prev.y + 7, prev.x + 11, prev.y + 12);
        g.drawLine(prev.x + 11, prev.y + 12, prev.x + 15, prev.y + 17);
        g.drawLine(next.x + 11, next.y + 7, next.x + 15, next.y + 12);
        g.drawLine(next.x + 15, next.y + 12, next.x + 11, next.y + 17);

        int top = 44, cw = w / 7, ch = Math.max(26, (getHeight() - top - 20) / 6);
        g.setFont(Theme.font(Font.PLAIN, 11f));
        g.setColor(Theme.MUTED);
        for (int i = 0; i < 7; i++) {
            String d = DayOfWeek.of(i + 1).getDisplayName(TextStyle.NARROW, Locale.ENGLISH);
            g.drawString(d, i * cw + (cw - g.getFontMetrics().stringWidth(d)) / 2, top - 8);
        }
        int offset = month.atDay(1).getDayOfWeek().getValue() - 1;
        LocalDate today = LocalDate.now();
        g.setFont(Theme.font(Font.PLAIN, 12f));
        for (int d = 1; d <= month.lengthOfMonth(); d++) {
            int idx = offset + d - 1;
            int cx = (idx % 7) * cw + cw / 2, cy = top + (idx / 7) * ch + ch / 2;
            int r = Math.min(cw, ch) / 2 - 3;
            boolean m = marked.contains(d);
            if (m) { g.setColor(Theme.GREEN); g.fillOval(cx - r, cy - r, r * 2, r * 2); }
            else if (month.atDay(d).equals(today)) { g.setColor(Theme.GREEN); g.drawOval(cx - r, cy - r, r * 2, r * 2); }
            g.setColor(m ? Color.WHITE : Theme.TEXT);
            String s = String.valueOf(d);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(s, cx - fm.stringWidth(s) / 2, cy + fm.getAscent() / 2 - 1);
        }
        g.dispose();
    }
}
