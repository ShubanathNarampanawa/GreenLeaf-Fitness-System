package gui;

import database.AppUser;
import database.Db;
import database.Util;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import ui.DataTable;
import ui.Theme;
import ui.Widgets;


public class StaffHub extends CrudPanel {

    public StaffHub() {
        initComponents();
         GreenOptionPane.apply();
        if (!AppUser.canStaff()) bar.remove(btnLogin);   
        init(titleLabel, crumbLabel, search, count, table, editBtn, delBtn, addBtn, bar);
    }

    @Override protected String title() { return "Staff"; }
    @Override protected String table() { return "staff"; }
    @Override protected String idColumn() { return "staff_id"; }
    @Override protected boolean canEdit() { return AppUser.canStaff(); }

    @Override
    protected String baseSql() {
        return "SELECT s.staff_id AS ID, s.name AS Name, s.NIC AS NIC, s.gender AS Gender, s.contact_number AS Contact, r.rol_name AS Role, "
                + "s.join_date AS Joined, IFNULL(u.Username, '-') AS Login "
                + "FROM staff s JOIN roll r ON r.roll_id = s.roll_roll_id "
                + "LEFT JOIN userbility u ON u.staff_staff_id = s.staff_id";
    }

    @Override protected String[] searchColumns() { return new String[]{"s.name", "s.NIC", "s.contact_number", "r.rol_name", "u.Username"}; }
    @Override protected String orderBy() { return "s.staff_id"; }

    @Override
    protected F[] fields() {
        return new F[]{
            F.image("image", "Photo"),
            F.text("name", "Full name"),
            F.text("NIC", "NIC").nic(),
            F.choice("gender", "Gender", "Male", "Female", "Other"),
            F.text("contact_number", "Contact number").phone(),
            F.text("address", "Address"),
            F.date("join_date", "Join date"),
            F.combo("roll_roll_id", "Role", "SELECT roll_id, rol_name FROM roll ORDER BY roll_id")
        };
    }


    @Override
    protected void afterSave(boolean isNew, int id) {
        if (!isNew && id == AppUser.staffId) {
            java.awt.Window w = SwingUtilities.getWindowAncestor(this);
            if (w instanceof Dashboard) ((Dashboard) w).refreshAvatar();
        }
    }

    @Override
    protected void beforeDelete(int id) {
        if (id == AppUser.staffId) throw new IllegalStateException("You cannot delete the account you are logged in with.");
    }


    private void authDialog(int staffId, String staffName) {
        String existing = null;
        try {
            Object o = Db.scalar("SELECT Username FROM userbility WHERE staff_staff_id=?", staffId);
            existing = o == null ? null : o.toString();
        } catch (SQLException e) { error(Util.friendly(e)); return; }
        final boolean has = existing != null;

        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this), "Login account", Dialog.ModalityType.APPLICATION_MODAL);
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Theme.BG);
        root.setBorder(new EmptyBorder(20, 24, 18, 24));
        root.add(Widgets.label("Login for " + staffName, 18f, true, Theme.TEXT), BorderLayout.NORTH);

        Widgets.Field user = new Widgets.Field(20);
        if (has) user.setText(existing);
        Widgets.Pass pass = new Widgets.Pass(20), pass2 = new Widgets.Pass(20);
        JPanel form = Widgets.transparent(new GridLayout(0, 1, 0, 10));
        form.add(cell("Username", user));
        form.add(cell(has ? "New password (leave empty to keep)" : "Password (min 6 characters)", pass));
        form.add(cell("Confirm password", pass2));
        root.add(form, BorderLayout.CENTER);

        JPanel btns = Widgets.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        Widgets.Btn cancel = Widgets.ghost("Cancel"), save = Widgets.primary("Save");
        cancel.addActionListener(e -> dlg.dispose());
        if (has) {
            Widgets.Btn remove = Widgets.danger("Remove login");
            remove.addActionListener(e -> {
                if (staffId == AppUser.staffId) { warn("You cannot remove your own login."); return; }
                try { Db.update("DELETE FROM userbility WHERE staff_staff_id=?", staffId); refresh(); dlg.dispose(); }
                catch (SQLException ex) { error(Util.friendly(ex)); }
            });
            btns.add(remove);
        }
        btns.add(cancel);
        btns.add(save);
        save.addActionListener(e -> {
            String u = user.getText().trim();
            String p1 = new String(pass.getPassword()), p2 = new String(pass2.getPassword());
            if (u.length() < 3) { warn("Username must be at least 3 characters."); return; }
            if (!has || !p1.isEmpty()) {
                if (p1.length() < 6) { warn("Password must be at least 6 characters."); return; }
                if (!p1.equals(p2)) { warn("Passwords do not match."); return; }
            }
            try {
                if (has) {
                    if (p1.isEmpty()) Db.update("UPDATE userbility SET Username=? WHERE staff_staff_id=?", u, staffId);
                    else Db.update("UPDATE userbility SET Username=?, password=? WHERE staff_staff_id=?", u, p1, staffId);
                } else {
                    Db.update("INSERT INTO userbility (Username, password, staff_staff_id) VALUES (?,?,?)", u, p1, staffId);
                }
                refresh();
                dlg.dispose();
            } catch (SQLException ex) { error(Util.friendly(ex)); }
        });
        root.add(btns, BorderLayout.SOUTH);
        dlg.setContentPane(root);
        dlg.setMinimumSize(new Dimension(420, 0));
        dlg.pack();
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private static JPanel cell(String label, JComponent c) {
        JPanel p = Widgets.transparent(new BorderLayout(0, 5));
        p.add(Widgets.label(label, 12.5f, true, Theme.MUTED), BorderLayout.NORTH);
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlNorth = new javax.swing.JPanel();
        pnlHead = new javax.swing.JPanel();
        pnlTitles = new javax.swing.JPanel();
        titleLabel = new javax.swing.JLabel();
        crumbLabel = new javax.swing.JLabel();
        bar = new javax.swing.JPanel();
        btnLogin = new Widgets.Btn("Login Account", Widgets.Kind.GHOST);
        btnCsv = new Widgets.Btn("Export CSV", Widgets.Kind.GHOST);
        editBtn = new Widgets.Btn("Edit", Widgets.Kind.GHOST);
        delBtn = new Widgets.Btn("Delete", Widgets.Kind.DANGER);
        addBtn = new Widgets.Btn("+  Add", Widgets.Kind.PRIMARY);
        pnlSearch = new javax.swing.JPanel();
        search = new Widgets.Field(22);
        btnSearch = new Widgets.Btn("Search", Widgets.Kind.PRIMARY);
        btnReset = new Widgets.Btn("Reset", Widgets.Kind.GHOST);
        pnlCard = new Widgets.Card();
        scrTable = Widgets.scroll(null);
        table = DataTable.create();
        count = new javax.swing.JLabel();

        setBackground(new java.awt.Color(26, 28, 35));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 4, 4, 4));
        setLayout(new java.awt.BorderLayout(0, 14));

        pnlNorth.setOpaque(false);
        pnlNorth.setLayout(new java.awt.BorderLayout(0, 12));
        pnlHead.setOpaque(false);
        pnlHead.setLayout(new java.awt.BorderLayout());
        pnlTitles.setOpaque(false);
        pnlTitles.setLayout(new java.awt.GridLayout(2, 1, 0, 2));
        titleLabel.setText("Title List");
        titleLabel.setFont(Theme.font(java.awt.Font.BOLD, 22f));
        titleLabel.setForeground(new java.awt.Color(236, 238, 243));
        pnlTitles.add(titleLabel);
        crumbLabel.setText("Title   >   Title List");
        crumbLabel.setFont(Theme.font(java.awt.Font.PLAIN, 12.5f));
        crumbLabel.setForeground(new java.awt.Color(139, 144, 160));
        pnlTitles.add(crumbLabel);
        pnlHead.add(pnlTitles, java.awt.BorderLayout.WEST);
        bar.setOpaque(false);
        bar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));
        btnLogin.setText("Login Account");
        btnLogin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLoginActionPerformed(evt);
            }
        });
        bar.add(btnLogin);
        btnCsv.setText("Export CSV");
        btnCsv.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCsvActionPerformed(evt);
            }
        });
        bar.add(btnCsv);
        editBtn.setText("Edit");
        editBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                editBtnActionPerformed(evt);
            }
        });
        bar.add(editBtn);
        delBtn.setText("Delete");
        delBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                delBtnActionPerformed(evt);
            }
        });
        bar.add(delBtn);
        addBtn.setText("+  Add");
        addBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addBtnActionPerformed(evt);
            }
        });
        bar.add(addBtn);
        pnlHead.add(bar, java.awt.BorderLayout.EAST);
        pnlNorth.add(pnlHead, java.awt.BorderLayout.NORTH);
        pnlSearch.setOpaque(false);
        pnlSearch.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        search.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                searchActionPerformed(evt);
            }
        });
        pnlSearch.add(search);
        btnSearch.setText("Search");
        btnSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSearchActionPerformed(evt);
            }
        });
        pnlSearch.add(btnSearch);
        btnReset.setText("Reset");
        btnReset.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetActionPerformed(evt);
            }
        });
        pnlSearch.add(btnReset);
        pnlNorth.add(pnlSearch, java.awt.BorderLayout.CENTER);
        add(pnlNorth, java.awt.BorderLayout.NORTH);
        pnlCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 6, 6, 6));
        pnlCard.setLayout(new java.awt.BorderLayout());
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tableMouseClicked(evt);
            }
        });
        scrTable.setViewportView(table);
        pnlCard.add(scrTable, java.awt.BorderLayout.CENTER);
        add(pnlCard, java.awt.BorderLayout.CENTER);
        count.setText("");
        count.setFont(Theme.font(java.awt.Font.PLAIN, 12.5f));
        count.setForeground(new java.awt.Color(139, 144, 160));
        add(count, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void btnLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoginActionPerformed
        int id = DataTable.selectedId(table);
        if (id < 0) { warn("Select a staff member first."); return; }
        authDialog(id, String.valueOf(DataTable.selectedValue(table, 1)));
    }//GEN-LAST:event_btnLoginActionPerformed

    private void btnCsvActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCsvActionPerformed
        exportCsv();
    }//GEN-LAST:event_btnCsvActionPerformed

    private void editBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_editBtnActionPerformed
        openForm(DataTable.selectedId(table));
    }//GEN-LAST:event_editBtnActionPerformed

    private void delBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_delBtnActionPerformed
        deleteSelected();
    }//GEN-LAST:event_delBtnActionPerformed

    private void addBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addBtnActionPerformed
        openForm(-1);
    }//GEN-LAST:event_addBtnActionPerformed

    private void searchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchActionPerformed
        refresh();
    }//GEN-LAST:event_searchActionPerformed

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        refresh();
    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
        search.setText("");
        refresh();
    }//GEN-LAST:event_btnResetActionPerformed

    private void tableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tableMouseClicked
        if (evt.getClickCount() == 2 && canEdit() && table.getSelectedRow() >= 0) openForm(DataTable.selectedId(table));
    }//GEN-LAST:event_tableMouseClicked

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton addBtn;
    private javax.swing.JPanel bar;
    private javax.swing.JButton btnCsv;
    private javax.swing.JButton btnLogin;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnSearch;
    private javax.swing.JLabel count;
    private javax.swing.JLabel crumbLabel;
    private javax.swing.JButton delBtn;
    private javax.swing.JButton editBtn;
    private javax.swing.JPanel pnlCard;
    private javax.swing.JPanel pnlHead;
    private javax.swing.JPanel pnlNorth;
    private javax.swing.JPanel pnlSearch;
    private javax.swing.JPanel pnlTitles;
    private javax.swing.JScrollPane scrTable;
    private javax.swing.JTextField search;
    private javax.swing.JTable table;
    private javax.swing.JLabel titleLabel;
    // End of variables declaration//GEN-END:variables
}
