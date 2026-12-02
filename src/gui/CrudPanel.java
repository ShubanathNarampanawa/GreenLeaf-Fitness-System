
package gui;

import database.Db;
import database.Util;
import java.awt.*;
import java.io.File;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import ui.DataTable;
import ui.DatePicker;
import ui.ImagePicker;
import ui.Theme;
import ui.Widgets;

/**
 * Shared logic of the Members, Trainers, Sessions, Equipment, Payments and Staff screens:
 * search, table loading, Add / Edit / Delete dialogs and CSV export. Every screen is a NetBeans
 * form (.form) that draws its own layout; the sub-class only describes the SQL and the form fields
 * and passes its components to init(...).
 */
public class CrudPanel extends JPanel {

    // ------------------------------------------------------------------ field definition
    public enum Type { TEXT, INT, DECIMAL, DATE, COMBO, CHOICE, IMAGE }

    public static class F {
        final String column, label;
        final Type type;
        String comboSql;
        String[] options;
        boolean required = true;
        boolean computed;
        Double min, max;
        Function<String, String> check;
        JComponent comp;

        F(String column, String label, Type type) {
            this.column = column;
            this.label = label;
            this.type = type;
        }

        public static F text(String col, String label) {
            return new F(col, label, Type.TEXT);
        }

        public static F integer(String col, String label) {
            return new F(col, label, Type.INT);
        }

        public static F decimal(String col, String label) {
            return new F(col, label, Type.DECIMAL);
        }

        public static F date(String col, String label) {
            return new F(col, label, Type.DATE);
        }

        /** Combo box with a fixed list of text values stored as-is. */
        public static F choice(String col, String label, String... options) {
            F f = new F(col, label, Type.CHOICE);
            f.options = options;
            return f;
        }

        /** Photo (stored in a BLOB column; optional). */
        public static F image(String col, String label) {
            F f = new F(col, label, Type.IMAGE);
            f.required = false;
            return f;
        }

        public static F combo(String col, String label, String sql) {
            F f = new F(col, label, Type.COMBO);
            f.comboSql = sql;
            return f;
        }

        public F computed() {
            computed = true;
            required = false;
            return this;
        }

        public F optional() {
            required = false;
            return this;
        }

        public F range(double mn, double mx) {
            min = mn;
            max = mx;
            return this;
        }

        public F check(Function<String, String> c) {
            check = c;
            return this;
        }

        public F nic() {
            return check(s -> Util.validNic(s) ? null
                    : label + " must be 9 digits + V/X or 12 digits.");
        }

        public F phone() {
            return check(s -> Util.validPhone(s) ? null
                    : label + " must be like 0771234567.");
        }

        JComponent build() throws SQLException {
            switch (type) {
                case DATE:
                    comp = new DatePicker();
                    break;

                case IMAGE:
                    database.ImageStore.ensureColumns();
                    comp = new ImagePicker();
                    break;

                case COMBO:
                    Widgets.Combo<Db.Item> c = new Widgets.Combo<>();
                    for (Db.Item i : Db.items(comboSql)) {
                        c.addItem(i);
                    }
                    comp = c;
                    break;

                case CHOICE:
                    Widgets.Combo<String> ch = new Widgets.Combo<>();
                    for (String o : options) {
                        ch.addItem(o);
                    }
                    if (ch.getItemCount() > 0) {
                        ch.setSelectedIndex(0);
                    }
                    comp = ch;
                    break;

                default:
                    comp = new Widgets.Field(18);
            }

            if (computed) {
                comp.setEnabled(false);
            }

            return comp;
        }

        void setValue(Object v) {
            switch (type) {
                case DATE:
                    ((DatePicker) comp).setDate(
                            v == null ? null : ((java.sql.Date) v).toLocalDate());
                    break;

                case IMAGE:
                    ((ImagePicker) comp).setBytes(
                            v instanceof byte[] ? (byte[]) v : null);
                    break;

                case COMBO:
                    @SuppressWarnings("unchecked")
                    JComboBox<Db.Item> cb = (JComboBox<Db.Item>) comp;

                    int id = ((Number) v).intValue();

                    for (int i = 0; i < cb.getItemCount(); i++) {
                        if (cb.getItemAt(i).id == id) {
                            cb.setSelectedIndex(i);
                        }
                    }
                    break;

                case CHOICE:
                    @SuppressWarnings("unchecked")
                    JComboBox<String> chb = (JComboBox<String>) comp;

                    chb.setSelectedIndex(-1);

                    for (int i = 0; i < chb.getItemCount(); i++) {
                        if (chb.getItemAt(i).equalsIgnoreCase(
                                String.valueOf(v).trim())) {
                            chb.setSelectedIndex(i);
                        }
                    }
                    break;

                default:
                    ((JTextField) comp).setText(
                            v == null ? "" : v.toString());
            }
        }

        /** Returns the validated value, or throws IllegalArgumentException. */
        Object value() {
            switch (type) {
                case DATE: {
                    LocalDate d = ((DatePicker) comp).getDate();

                    if (d == null) {
                        throw new IllegalArgumentException(
                                label + " must be a valid date (yyyy-MM-dd).");
                    }

                    return java.sql.Date.valueOf(d);
                }

                case IMAGE:
                    return ((ImagePicker) comp).getBytes();

                case COMBO: {
                    Object o = ((JComboBox<?>) comp).getSelectedItem();

                    if (o == null) {
                        throw new IllegalArgumentException(
                                "Please select " + label + ".");
                    }

                    return ((Db.Item) o).id;
                }

                case CHOICE: {
                    Object o = ((JComboBox<?>) comp).getSelectedItem();

                    if (o == null) {
                        throw new IllegalArgumentException(
                                "Please select " + label + ".");
                    }

                    return o.toString();
                }

                default: {
                    String s = ((JTextField) comp).getText().trim();

                    if (s.isEmpty()) {
                        if (required) {
                            throw new IllegalArgumentException(
                                    label + " is required.");
                        }
                        return null;
                    }

                    if (type == Type.TEXT) {
                        if (s.length() > 100) {
                            throw new IllegalArgumentException(
                                    label + " is too long.");
                        }
                    } else {
                        double d;

                        try {
                            d = Double.parseDouble(s);
                        } catch (NumberFormatException e) {
                            throw new IllegalArgumentException(
                                    label + " must be a number.");
                        }

                        if (type == Type.INT && d != Math.floor(d)) {
                            throw new IllegalArgumentException(
                                    label + " must be a whole number.");
                        }

                        if (min != null && d < min) {
                            throw new IllegalArgumentException(
                                    label + " must be at least " + trim(min) + ".");
                        }

                        if (max != null && d > max) {
                            throw new IllegalArgumentException(
                                    label + " must be at most " + trim(max) + ".");
                        }

                        if (min == null && d < 0) {
                            throw new IllegalArgumentException(
                                    label + " cannot be negative.");
                        }
                    }

                    if (check != null) {
                        String err = check.apply(s);

                        if (err != null) {
                            throw new IllegalArgumentException(err);
                        }
                    }

                    return type == Type.INT
                            ? (Object) Integer.valueOf((int) Double.parseDouble(s))
                            : type == Type.DECIMAL
                                    ? (Object) new BigDecimal(s)
                                    : s;
                }
            }
        }

        private static String trim(double d) {
            return d == Math.floor(d)
                    ? String.valueOf((long) d)
                    : String.valueOf(d);
        }
    }

    // ------------------------------------------------------------------ to be provided by sub-classes

    protected String title() { return ""; }
    protected String table() { return ""; }
    protected String idColumn() { return ""; }
    protected String baseSql() { return ""; }
    protected String[] searchColumns() { return new String[0]; }
    protected String orderBy() { return ""; }
    protected F[] fields() { return new F[0]; }

    protected String beforeSave(
            Map<String, Object> values, boolean isNew, int id)
            throws SQLException {
        return null;
    }

    protected void afterSave(boolean isNew, int id) { }

    protected void beforeDelete(int id) throws SQLException { }

    protected boolean canEdit() { return true; }

    protected void onSelectionChanged(int id) { }

    protected void formBuilt(boolean isNew, Map<String, F> byColumn) { }

    protected void setSearch(String text) {
        search.setText(text);
        refresh();
    }

    // ------------------------------------------------------------------ components

    protected JTable table;
    private JTextField search;
    private JLabel count;
    protected JButton addBtn, editBtn, delBtn;
    private boolean built;

    public CrudPanel() { }

    protected final void init(
            JLabel titleLabel,
            JLabel crumbLabel,
            JTextField search,
            JLabel count,
            JTable table,
            JButton editBtn,
            JButton delBtn,
            JButton addBtn,
            JPanel bar) {

        if (built) return;

        built = true;

        this.search = search;
        this.count = count;
        this.table = table;
        this.editBtn = editBtn;
        this.delBtn = delBtn;
        this.addBtn = addBtn;

        titleLabel.setText(title() + " List");
        crumbLabel.setText(title() + "   >   " + title() + " List");

        search.putClientProperty(
                "JTextField.placeholderText", "Search here...");

        addBtn.setText("+  Add " + title());

        if (!canEdit()) {
            bar.remove(editBtn);
            bar.remove(delBtn);
            bar.remove(addBtn);
        }

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;

            boolean sel = table.getSelectedRow() >= 0;

            editBtn.setEnabled(sel);
            delBtn.setEnabled(sel);

            onSelectionChanged(DataTable.selectedId(table));
        });

        editBtn.setEnabled(false);
        delBtn.setEnabled(false);

        refresh();
    }

    public void refresh() {
        String sql = baseSql();

        String q = search.getText().trim();

        Object[] params = new Object[0];

        String[] cols = searchColumns();

        if (!q.isEmpty() && cols.length > 0) {
            StringBuilder w = new StringBuilder(" WHERE (");

            params = new Object[cols.length];

            for (int i = 0; i < cols.length; i++) {
                if (i > 0) w.append(" OR ");

                w.append(cols[i]).append(" LIKE ?");

                params[i] = "%" + q + "%";
            }

            sql += w + ")";
        }

        sql += " ORDER BY " + orderBy();

        try {
            Db.query(sql, rs -> DataTable.load(table, rs), params);

            for (F f : fields()) {
                if (f.type == Type.IMAGE) {
                    DataTable.loadPhotos(table, table(), idColumn(), f.column);
                    break;
                }
            }

            count.setText(
                    "Showing " + table.getRowCount() + " record(s)");

        } catch (SQLException e) {
            error(Util.friendly(e));
        }
    }

    // ------------------------------------------------------------------ add / edit dialog

    protected void openForm(int id) {
        boolean isNew = id < 0;

        F[] fs = fields();

        boolean twoCols = false;

        JDialog dlg = new JDialog(
                SwingUtilities.getWindowAncestor(this),
                (isNew ? "Add " : "Edit ") + title(),
                Dialog.ModalityType.APPLICATION_MODAL);

        JPanel root = new JPanel(new BorderLayout(0, 14));

        root.setBackground(Theme.BG);

        root.setBorder(new EmptyBorder(20, 24, 18, 24));

        JPanel header = Widgets.transparent(new BorderLayout(0, 12));

        header.add(
                Widgets.label(
                        (isNew ? "Add new " : "Edit ")
                                + title().toLowerCase(),
                        18f, true, Theme.TEXT),
                BorderLayout.NORTH);

        root.add(header, BorderLayout.NORTH);

        JPanel grid = Widgets.transparent(new GridBagLayout());

        GridBagConstraints gc = new GridBagConstraints();

        gc.insets = new Insets(0, 0, 12, 14);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;

        try {
            List<F> plain = new ArrayList<>();

            JPanel pics = Widgets.transparent(
                    new GridLayout(0, 1, 0, 8));

            for (F f : fs) {
                if (f.type == Type.IMAGE) {
                    JPanel cell = Widgets.transparent(
                            new BorderLayout(0, 5));

                    cell.add(
                            Widgets.label(f.label, 12.5f, true, Theme.MUTED),
                            BorderLayout.NORTH);

                    cell.add(f.build(), BorderLayout.CENTER);

                    pics.add(cell);

                } else {
                    plain.add(f);
                }
            }

            if (pics.getComponentCount() > 0) {
                header.add(pics, BorderLayout.CENTER);
            }

            twoCols = plain.size() > 4;

            int cols = twoCols ? 2 : 1;

            for (int i = 0; i < plain.size(); i++) {
                JPanel cell = Widgets.transparent(
                        new BorderLayout(0, 5));

                cell.add(
                        Widgets.label(
                                plain.get(i).label,
                                12.5f, true, Theme.MUTED),
                        BorderLayout.NORTH);

                cell.add(plain.get(i).build(), BorderLayout.CENTER);

                gc.gridx = i % cols;
                gc.gridy = i / cols;

                grid.add(cell, gc);
            }

            if (!isNew) {
                loadRecord(id, fs);
            }

            Map<String, F> byCol = new LinkedHashMap<>();

            for (F f : fs) {
                byCol.put(f.column, f);
            }

            formBuilt(isNew, byCol);

        } catch (SQLException e) {
            error(Util.friendly(e));
            return;
        }

        root.add(grid, BorderLayout.CENTER);

        JPanel btns = Widgets.transparent(
                new FlowLayout(FlowLayout.RIGHT, 8, 0));

        Widgets.Btn cancel = Widgets.ghost("Cancel");

        Widgets.Btn save = Widgets.primary(
                isNew ? "Save" : "Update");

        cancel.addActionListener(e -> dlg.dispose());

        save.addActionListener(e -> {
            if (save(fs, isNew, id)) {
                dlg.dispose();
            }
        });

        btns.add(cancel);
        btns.add(save);

        root.add(btns, BorderLayout.SOUTH);

        dlg.setContentPane(root);

        dlg.getRootPane().setDefaultButton(save);

        dlg.pack();

        dlg.setMinimumSize(
                new Dimension(twoCols ? 620 : 380, 0));

        dlg.setLocationRelativeTo(this);

        dlg.setVisible(true);
    }

    private void loadRecord(int id, F[] fs) throws SQLException {
        Db.query(
                "SELECT * FROM " + table()
                        + " WHERE " + idColumn() + " = ?",
                rs -> {
                    if (rs.next()) {
                        for (F f : fs) {
                            f.setValue(rs.getObject(f.column));
                        }
                    }
                },
                id);
    }

    private boolean save(F[] fs, boolean isNew, int id) {
        Map<String, Object> values = new LinkedHashMap<>();

        try {
            for (F f : fs) {
                if (!f.computed) {
                    values.put(f.column, f.value());
                }
            }

            String err = beforeSave(values, isNew, id);

            if (err != null) {
                warn(err);
                return false;
            }

            List<Object> params = new ArrayList<>(values.values());

            String sql;

            if (isNew) {
                StringBuilder c = new StringBuilder();
                StringBuilder q = new StringBuilder();

                for (String k : values.keySet()) {
                    c.append(c.length() > 0 ? "," : "")
                            .append('`').append(k).append('`');

                    q.append(q.length() > 0 ? ",?" : "?");
                }

                sql = "INSERT INTO " + table()
                        + " (" + c + ") VALUES (" + q + ")";

            } else {
                StringBuilder s = new StringBuilder();

                for (String k : values.keySet()) {
                    s.append(s.length() > 0 ? "," : "")
                            .append('`').append(k).append("`=?");
                }

                sql = "UPDATE " + table()
                        + " SET " + s
                        + " WHERE " + idColumn() + "=?";

                params.add(id);
            }

            Db.update(sql, params.toArray());

            int newId = id;

            if (isNew) {
                Object last = Db.scalar(
                        "SELECT MAX(" + idColumn() + ") FROM " + table());

                newId = last instanceof Number
                        ? ((Number) last).intValue()
                        : -1;
            }

            refresh();

            afterSave(isNew, newId);

            return true;

        } catch (IllegalArgumentException e) {
            warn(e.getMessage());

        } catch (SQLException e) {
            error(Util.friendly(e));
        }

        return false;
    }

    protected void deleteSelected() {
        int id = DataTable.selectedId(table);

        if (id < 0) return;

        int ok = showGreenConfirmDialog(
                this,
                "Delete the selected " + title().toLowerCase()
                        + "?\nThis cannot be undone.",
                "Confirm delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (ok != JOptionPane.YES_OPTION) return;

        try {
            beforeDelete(id);

            Db.update(
                    "DELETE FROM " + table()
                            + " WHERE " + idColumn() + "=?",
                    id);

            refresh();

        } catch (IllegalStateException e) {
            warn(e.getMessage());

        } catch (SQLException e) {
            error(Util.friendly(e));
        }
    }

    protected void exportCsv() {
        JFileChooser fc = new JFileChooser();
        GreenOptionPane.style(fc);

        fc.setSelectedFile(
                new File(title().toLowerCase() + "-list.csv"));

        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        try (PrintWriter w = new PrintWriter(
                fc.getSelectedFile(), "UTF-8")) {

            int cols = table.getColumnCount();

            StringBuilder sb = new StringBuilder();

            for (int c = 0; c < cols; c++) {
                sb.append(c > 0 ? "," : "")
                        .append(csv(table.getColumnName(c)));
            }

            w.println(sb);

            for (int r = 0; r < table.getRowCount(); r++) {
                sb.setLength(0);

                for (int c = 0; c < cols; c++) {
                    sb.append(c > 0 ? "," : "")
                            .append(csv(table.getValueAt(r, c)));
                }

                w.println(sb);
            }

            info(
                    "Exported " + table.getRowCount()
                            + " rows to\n"
                            + fc.getSelectedFile().getAbsolutePath());

        } catch (Exception e) {
            error("Could not write file: " + e.getMessage());
        }
    }

    private static String csv(Object o) {
        String s = o == null ? "" : o.toString();

        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    // ------------------------------------------------------------------
    // GREEN JOptionPane BUTTONS
    // ------------------------------------------------------------------

    private static int showGreenConfirmDialog(
            Component parent,
            Object message,
            String title,
            int optionType,
            int messageType) {

        Object oldBackground = UIManager.get("Button.background");
        Object oldForeground = UIManager.get("Button.foreground");
        Object oldFocus = UIManager.get("Button.focus");

        try {
            UIManager.put(
                    "Button.background",
                    new Color(34, 139, 84));

            UIManager.put(
                    "Button.foreground",
                    Color.WHITE);

            UIManager.put(
                    "Button.focus",
                    new Color(34, 139, 84));

            return JOptionPane.showConfirmDialog(
                    parent,
                    message,
                    title,
                    optionType,
                    messageType);

        } finally {
            restoreUIDefault("Button.background", oldBackground);
            restoreUIDefault("Button.foreground", oldForeground);
            restoreUIDefault("Button.focus", oldFocus);
        }
    }

    private static void showGreenMessageDialog(
            Component parent,
            Object message,
            String title,
            int messageType) {

        Object oldBackground = UIManager.get("Button.background");
        Object oldForeground = UIManager.get("Button.foreground");
        Object oldFocus = UIManager.get("Button.focus");

        try {
            UIManager.put(
                    "Button.background",
                    new Color(34, 139, 84));

            UIManager.put(
                    "Button.foreground",
                    Color.WHITE);

            UIManager.put(
                    "Button.focus",
                    new Color(34, 139, 84));

            JOptionPane.showMessageDialog(
                    parent,
                    message,
                    title,
                    messageType);

        } finally {
            restoreUIDefault("Button.background", oldBackground);
            restoreUIDefault("Button.foreground", oldForeground);
            restoreUIDefault("Button.focus", oldFocus);
        }
    }

    private static void restoreUIDefault(String key, Object value) {
        if (value == null) {
            UIManager.getDefaults().remove(key);
        } else {
            UIManager.put(key, value);
        }
    }

    // ------------------------------------------------------------------
    // MESSAGE DIALOGS

    protected void warn(String m) {
        showGreenMessageDialog(
                this,
                m,
                "Check your input",
                JOptionPane.WARNING_MESSAGE);
    }

    protected void error(String m) {
        showGreenMessageDialog(
                this,
                m,
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }

    protected void info(String m) {
        showGreenMessageDialog(
                this,
                m,
                "GreenLeaf",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
