package ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.text.JTextComponent;

/** Small hand-painted Swing components so the UI looks the same on any look-and-feel. */
public final class Widgets {

    private Widgets() { }

    public static void aa(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    // ------------------------------------------------------------------ labels
    public static JLabel label(String text, float size, boolean bold, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(bold ? Font.BOLD : Font.PLAIN, size));
        l.setForeground(color);
        return l;
    }

    public static JLabel title(String text) { return label(text, 22f, true, Theme.TEXT); }

    public static JLabel muted(String text) { return label(text, 12.5f, false, Theme.MUTED); }

    // ------------------------------------------------------------------ cards
    public static class Card extends JPanel {
        private final int arc;
        private Color fill;

        public Card() { this(16, Theme.CARD); }

        public Card(int arc, Color fill) {
            this.arc = arc;
            this.fill = fill;
            setOpaque(false);
            setBorder(new EmptyBorder(16, 18, 16, 18));
        }

        public void setFill(Color c) { fill = c; repaint(); }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            aa(g);
            g.setColor(fill);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
            g.dispose();
            super.paintComponent(g0);
        }
    }

    // ------------------------------------------------------------------ buttons
    public enum Kind { PRIMARY, GHOST, DANGER, SIDEBAR }

    public static class Btn extends JButton {
        private final Kind kind;
        private boolean hover;
        private boolean active;

        public Btn(String text, Kind kind) {
            super(text);
            this.kind = kind;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFont(Theme.font(Font.BOLD, 13f));
            setForeground(kind == Kind.SIDEBAR ? Theme.MUTED : Theme.TEXT);
            if (kind == Kind.SIDEBAR) {
                setHorizontalAlignment(SwingConstants.LEFT);
                setBorder(new EmptyBorder(11, 16, 11, 16));
                setFont(Theme.font(Font.PLAIN, 14f));
            } else {
                setBorder(new EmptyBorder(9, 18, 9, 18));
            }
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        public void setActive(boolean a) {
            active = a;
            if (kind == Kind.SIDEBAR) setForeground(a ? Color.WHITE : Theme.MUTED);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            aa(g);
            int w = getWidth(), h = getHeight();
            boolean en = isEnabled();
            Color bg;
            switch (kind) {
                case PRIMARY: bg = hover ? Theme.GREEN_DARK : Theme.GREEN; break;
                case DANGER: bg = hover ? Theme.RED : Theme.alpha(Theme.RED, 40); break;
                case SIDEBAR: bg = active ? Theme.GREEN : (hover ? Theme.CARD : null); break;
                default: bg = hover ? Theme.BORDER : Theme.CARD_ALT;
            }
            if (!en) bg = Theme.CARD_ALT;
            if (bg != null) {
                g.setColor(bg);
                g.fillRoundRect(0, 0, w, h, kind == Kind.SIDEBAR ? 10 : 12, kind == Kind.SIDEBAR ? 10 : 12);
            }
            Color fg = !en ? Theme.MUTED : (kind == Kind.PRIMARY ? Color.WHITE
                    : kind == Kind.DANGER ? (hover ? Color.WHITE : Theme.RED) : getForeground());
            g.setColor(fg);
            g.setFont(getFont());
            FontMetrics fm = g.getFontMetrics();
            Insets in = getInsets();
            int tx = kind == Kind.SIDEBAR ? in.left : (w - fm.stringWidth(getText())) / 2;
            g.drawString(getText(), tx, (h - fm.getHeight()) / 2 + fm.getAscent());
            g.dispose();
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            Insets in = getInsets();
            return new Dimension(fm.stringWidth(getText()) + in.left + in.right,
                    fm.getHeight() + in.top + in.bottom);
        }
    }

    public static Btn primary(String t) { return new Btn(t, Kind.PRIMARY); }
    public static Btn ghost(String t) { return new Btn(t, Kind.GHOST); }
    public static Btn danger(String t) { return new Btn(t, Kind.DANGER); }

    // ------------------------------------------------------------------ inputs
    public static class Field extends JTextField {
        public Field(int cols) {
            super(cols);
            style(this);
        }
        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            aa(g);
            g.setColor(isEnabled() ? Theme.CARD_ALT : Theme.CARD);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g.setColor(isFocusOwner() ? Theme.GREEN : Theme.BORDER);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            Object ph = getClientProperty("JTextField.placeholderText");
            if (ph != null && getText().isEmpty()) {
                g.setColor(Theme.MUTED);
                g.setFont(getFont());
                Insets in = getInsets();
                g.drawString(ph.toString(), in.left, (getHeight() - g.getFontMetrics().getHeight()) / 2 + g.getFontMetrics().getAscent());
            }
            g.dispose();
            super.paintComponent(g0);
        }
    }

    public static class Pass extends JPasswordField {
        public Pass(int cols) {
            super(cols);
            style(this);
        }
        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            aa(g);
            g.setColor(Theme.CARD_ALT);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g.setColor(isFocusOwner() ? Theme.GREEN : Theme.BORDER);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g.dispose();
            super.paintComponent(g0);
        }
    }

    public static void style(JTextComponent c) {
        c.setOpaque(false);
        c.setForeground(Theme.TEXT);
        c.setCaretColor(Theme.GREEN);
        c.setSelectionColor(Theme.GREEN);
        c.setSelectedTextColor(Color.WHITE);
        c.setFont(Theme.font(Font.PLAIN, 13.5f));
        c.setBorder(new EmptyBorder(9, 12, 9, 12));
        c.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) { c.repaint(); }
            @Override public void focusLost(java.awt.event.FocusEvent e) { c.repaint(); }
        });
    }

    public static class Combo<T> extends JComboBox<T> {
        public Combo() {
            setOpaque(false);
            setUI(new ComboUI());
            setFont(Theme.font(Font.PLAIN, 13.5f));
            setForeground(Theme.TEXT);
            setBackground(Theme.CARD_ALT);
            setBorder(new EmptyBorder(2, 6, 2, 2));
            setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean sel, boolean foc) {
                    JLabel c = (JLabel) super.getListCellRendererComponent(l, v, i, sel, foc);
                    c.setBorder(new EmptyBorder(7, 10, 7, 10));
                    c.setOpaque(true);
                    c.setBackground(sel ? Theme.GREEN : Theme.CARD_ALT);
                    c.setForeground(sel ? Color.WHITE : Theme.TEXT);
                    return c;
                }
            });
        }
        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            aa(g);
            g.setColor(isEnabled() ? Theme.CARD_ALT : Theme.CARD);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g.setColor(hasFocus() ? Theme.GREEN : Theme.BORDER);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g.dispose();
            super.paintComponent(g0);
        }
        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(Math.max(d.width, 120), 38);
        }
    }

    static class ComboUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton b = new JButton() {
                @Override
                protected void paintComponent(Graphics g0) {
                    Graphics2D g = (Graphics2D) g0.create();
                    aa(g);
                    g.setColor(Theme.MUTED);
                    g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int cx = getWidth() / 2, cy = getHeight() / 2;
                    g.drawLine(cx - 4, cy - 2, cx, cy + 2);
                    g.drawLine(cx, cy + 2, cx + 4, cy - 2);
                    g.dispose();
                }
            };
            b.setBorder(new EmptyBorder(0, 0, 0, 0));
            b.setContentAreaFilled(false);
            b.setFocusPainted(false);
            b.setOpaque(false);
            b.setPreferredSize(new Dimension(28, 28));
            return b;
        }
        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) { }
        @Override
        protected javax.swing.plaf.basic.ComboPopup createPopup() {
            javax.swing.plaf.basic.BasicComboPopup p = new javax.swing.plaf.basic.BasicComboPopup(comboBox);
            p.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
            return p;
        }
    }

    // ------------------------------------------------------------------ scroll pane
    public static JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Theme.CARD);
        sp.setBackground(Theme.CARD);
        sp.getVerticalScrollBar().setUI(new SlimBar());
        sp.getHorizontalScrollBar().setUI(new SlimBar());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(10, 10));
        sp.getHorizontalScrollBar().setPreferredSize(new Dimension(10, 10));
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    /** Scroll pane for a page-sized area (background = app background). */
    public static JScrollPane pageScroll(Component c) {
        JScrollPane sp = scroll(c);
        sp.getViewport().setBackground(Theme.BG);
        sp.setBackground(Theme.BG);
        return sp;
    }

    static class SlimBar extends BasicScrollBarUI {
        @Override protected void configureScrollBarColors() { }
        @Override protected JButton createDecreaseButton(int o) { return zero(); }
        @Override protected JButton createIncreaseButton(int o) { return zero(); }
        private JButton zero() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }
        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            Container par = c.getParent();
            g.setColor(par != null ? par.getBackground() : Theme.CARD);
            g.fillRect(r.x, r.y, r.width, r.height);
        }
        @Override
        protected void paintThumb(Graphics g0, JComponent c, Rectangle r) {
            if (r.isEmpty()) return;
            Graphics2D g = (Graphics2D) g0.create();
            aa(g);
            g.setColor(isThumbRollover() ? Theme.MUTED : Theme.BORDER);
            g.fillRoundRect(r.x + 1, r.y + 1, r.width - 2, r.height - 2, 8, 8);
            g.dispose();
        }
    }

    // ------------------------------------------------------------------ misc
    public static JPanel transparent(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setOpaque(false);
        return p;
    }

    public static Component gap(int w, int h) { return Box.createRigidArea(new Dimension(w, h)); }
}
