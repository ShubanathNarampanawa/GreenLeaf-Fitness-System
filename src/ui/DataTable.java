
package ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;

/** Styled read-only JTable + helpers to fill it from a ResultSet. */
public final class DataTable {

    private static final DecimalFormat MONEY = new DecimalFormat("#,##0.00");
    private static final Map<String, Color> PILLS = new HashMap<>();

    static {
        PILLS.put("active", Theme.GREEN);
        PILLS.put("not", Theme.RED);
        PILLS.put("not-active", Theme.RED);
        PILLS.put("not active", Theme.RED);
        PILLS.put("inactive", Theme.RED);
        PILLS.put("suspended", Theme.YELLOW);
        PILLS.put("on leave", Theme.YELLOW);
        PILLS.put("gold", Theme.YELLOW);
        PILLS.put("silver", new Color(0x9FB3C8));
        PILLS.put("platinum", new Color(0xA78BFA));
    }

    private DataTable() { }

    public static JTable create() {

        DefaultTableModel m = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        JTable t = new JTable(m);

        t.setRowHeight(44);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);
        t.setBackground(Theme.CARD);
        t.setForeground(Theme.TEXT);
        t.setSelectionBackground(Theme.alpha(Theme.GREEN, 255));
        t.setSelectionForeground(Color.WHITE);
        t.setFont(Theme.font(Font.PLAIN, 13f));
        t.setAutoCreateRowSorter(true);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader h = t.getTableHeader();

        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(100, 40));

        h.setDefaultRenderer(new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable tb, Object v,
                    boolean s, boolean f,
                    int r, int c) {

                JLabel l = new JLabel(v == null ? "" : v.toString());

                l.setOpaque(true);
                l.setBackground(Theme.CARD_ALT);
                l.setForeground(Theme.TEXT);
                l.setFont(Theme.font(Font.BOLD, 12.5f));
                l.setBorder(new EmptyBorder(0, 12, 0, 12));

                return l;
            }
        });

        t.setDefaultRenderer(Object.class, new CellRenderer());

        return t;
    }

    public static DefaultTableModel model(JTable t) {
        return (DefaultTableModel) t.getModel();
    }

    /** Fills the table; column titles come from the SQL aliases. */
    public static void load(JTable t, ResultSet rs) throws SQLException {

        DefaultTableModel m = model(t);

        ResultSetMetaData md = rs.getMetaData();
        int n = md.getColumnCount();

        String[] cols = new String[n];

        for (int i = 0; i < n; i++) {
            cols[i] = md.getColumnLabel(i + 1);
        }

        m.setDataVector(new Object[0][0], cols);

        while (rs.next()) {

            Object[] row = new Object[n];

            for (int i = 0; i < n; i++) {
                row[i] = rs.getObject(i + 1);
            }

            m.addRow(row);
        }

        TableColumnModel cm = t.getColumnModel();

        if (n > 0) {
            cm.getColumn(0).setMaxWidth(70);
            cm.getColumn(0).setPreferredWidth(56);

            if (n > 1) {
                cm.getColumn(1).setPreferredWidth(190);
            }
        }
    }

    // ------------------------------------------------------------------ round photos in the Name column
    private static final String PHOTO_SRC = "gl.photoSource";   // String[]{table, idColumn, imageColumn}
    private static final String PHOTO_MAP = "gl.photoMap";      // Map<Integer, BufferedImage> (30 px thumbnails)
    private static final int PHOTO = 30;

    /**
     * Staff / Trainer / Member lists: reads every picture of that table once, shrinks it to a small
     * thumbnail and remembers it, so the Name column can show it inside a little circle.
     * Call it after load(); it changes nothing else in the table (no extra column).
     */
    public static void loadPhotos(JTable t, String table, String idColumn, String imageColumn) {
        Map<Integer, BufferedImage> map = new HashMap<>();
        try {
            database.ImageStore.ensureColumns();
            database.Db.query("SELECT `" + idColumn + "`, `" + imageColumn + "` FROM `" + table
                    + "` WHERE `" + imageColumn + "` IS NOT NULL", rs -> {
                while (rs.next()) {
                    BufferedImage img = database.ImageStore.decode(rs.getBytes(2));
                    if (img != null) map.put(rs.getInt(1), Painters.cover(img, PHOTO, PHOTO));
                }
            });
        } catch (SQLException ignored) {
            // photos are optional: the list still works, the circle just shows the initial
        }
        t.putClientProperty(PHOTO_SRC, new String[]{table, idColumn, imageColumn});
        t.putClientProperty(PHOTO_MAP, map);
        int nameCol = t.getColumnModel().getColumnCount() > 1 ? t.getColumnModel().getColumnIndex("Name") : -1;
        if (nameCol >= 0) t.getColumnModel().getColumn(nameCol).setPreferredWidth(240);   // room for the circle
        t.repaint();
    }

    /** ID (first column) of the selected row, or -1. */
    public static int selectedId(JTable t) {

        int r = t.getSelectedRow();

        if (r < 0) return -1;

        Object v = t.getModel().getValueAt(
                t.convertRowIndexToModel(r), 0
        );

        return v instanceof Number
                ? ((Number) v).intValue()
                : -1;
    }

    public static Object selectedValue(JTable t, int col) {

        int r = t.getSelectedRow();

        return r < 0
                ? null
                : t.getModel().getValueAt(
                        t.convertRowIndexToModel(r), col
                );
    }

    static class CellRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable t, Object v,
                boolean sel, boolean foc,
                int r, int c) {

            String colName = t.getColumnName(c);

            String text;

            if (v == null) {
                text = "-";
            } else if (v instanceof BigDecimal
                    || v instanceof Double
                    || v instanceof Float) {

                text = MONEY.format(
                        ((Number) v).doubleValue()
                );

            } else {
                text = v.toString();
            }

            boolean pill = !sel
                    && v != null
                    && (
                        colName.equalsIgnoreCase("Status")
                        || colName.equalsIgnoreCase("Membership")
                    )
                    && PILLS.containsKey(text.toLowerCase().trim());

            Color rowBg = sel
                    ? Theme.GREEN
                    : (r % 2 == 0
                        ? Theme.CARD
                        : new Color(0x272A34));

            if (pill) {

                Color pc = PILLS.get(text.toLowerCase().trim());

                JPanel p = new JPanel(
                        new FlowLayout(FlowLayout.LEFT, 12, 0)
                ) {
                    @Override
                    public void doLayout() {
                        super.doLayout();
                    }
                };

                p.setBackground(rowBg);

                JLabel l = new JLabel(text) {

                    @Override
                    protected void paintComponent(Graphics g0) {

                        Graphics2D g =
                                (Graphics2D) g0.create();

                        Widgets.aa(g);

                        g.setColor(Theme.alpha(pc, 45));

                        g.fillRoundRect(
                                0, 0,
                                getWidth(),
                                getHeight(),
                                getHeight(),
                                getHeight()
                        );

                        g.dispose();

                        super.paintComponent(g0);
                    }
                };

                l.setOpaque(false);
                l.setForeground(pc);
                l.setFont(Theme.font(Font.BOLD, 12f));
                l.setBorder(
                        new EmptyBorder(4, 12, 4, 12)
                );

                p.add(l);

                p.setBorder(
                        new EmptyBorder(
                                t.getRowHeight() / 2 - 14,
                                0, 0, 0
                        )
                );

                return p;
            }

            @SuppressWarnings("unchecked")
            Map<Integer, BufferedImage> photos = (Map<Integer, BufferedImage>) t.getClientProperty(PHOTO_MAP);
            if (photos != null && colName.equalsIgnoreCase("Name")) {

                Object idv = t.getModel().getValueAt(t.convertRowIndexToModel(r), 0);
                BufferedImage photo = idv instanceof Number ? photos.get(((Number) idv).intValue()) : null;
                String ini = text.equals("-") || text.isEmpty() ? "?" : text.substring(0, 1).toUpperCase();

                JLabel pl = new JLabel(text) {
                    @Override
                    protected void paintComponent(Graphics g0) {
                        super.paintComponent(g0);                // row background + name text first
                        Graphics2D g = (Graphics2D) g0.create();
                        Widgets.aa(g);
                        int x = 12, y = (getHeight() - PHOTO) / 2;
                        if (photo != null) {
                            g.setPaint(new TexturePaint(photo, new Rectangle(x, y, PHOTO, PHOTO)));
                            g.fillOval(x, y, PHOTO, PHOTO);
                        } else {
                            g.setColor(Theme.GREEN);
                            g.fillOval(x, y, PHOTO, PHOTO);
                            g.setColor(Color.WHITE);
                            g.setFont(Theme.font(Font.BOLD, 13f));
                            FontMetrics fm = g.getFontMetrics();
                            g.drawString(ini, x + (PHOTO - fm.stringWidth(ini)) / 2, y + (PHOTO + fm.getAscent()) / 2 - 2);
                        }
                        g.setColor(sel ? Color.WHITE : Theme.alpha(Color.WHITE, 40));   // thin ring
                        g.drawOval(x, y, PHOTO - 1, PHOTO - 1);
                        g.dispose();
                    }
                };
                pl.setOpaque(true);
                pl.setBackground(rowBg);
                pl.setForeground(sel ? Color.WHITE : Theme.TEXT);
                pl.setFont(t.getFont());
                pl.setBorder(new EmptyBorder(0, 12 + PHOTO + 10, 0, 12));
                return pl;
            }

            JLabel l = new JLabel(text);

            l.setOpaque(true);
            l.setBackground(rowBg);

            l.setForeground(
                    sel
                    ? Color.WHITE
                    : (
                        v instanceof Number
                        || colName.toLowerCase().contains("id")
                        ? Theme.MUTED
                        : Theme.TEXT
                    )
            );

            l.setFont(t.getFont());
            l.setBorder(new EmptyBorder(0, 12, 0, 12));

            return l;
        }
    }
}