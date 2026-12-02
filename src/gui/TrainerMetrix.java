package gui;

import database.AppUser;
import database.Db;
import database.Util;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import ui.DataTable;
import ui.Theme;
import ui.Widgets;


public class TrainerMetrix extends CrudPanel {

    public TrainerMetrix() {
        initComponents();
         GreenOptionPane.apply();
        ensureGenderColumn();
        if (!AppUser.canManageGym()) bar.remove(btnAssign);   
        init(titleLabel, crumbLabel, search, count, table, editBtn, delBtn, addBtn, bar);
    }

    private void ensureGenderColumn() {
        try {
            if (Db.number("SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() "
                    + "AND TABLE_NAME = 'trainer' AND COLUMN_NAME = 'gender'") == 0)
                Db.update("ALTER TABLE trainer ADD COLUMN gender VARCHAR(45) NOT NULL DEFAULT 'Male' AFTER trainer_name");
        } catch (SQLException ex) { error(Util.friendly(ex)); }
    }

    @Override protected String title() { return "Trainer"; }
    @Override protected String table() { return "trainer"; }
    @Override protected String idColumn() { return "trainer_id"; }
    @Override protected boolean canEdit() { return AppUser.canManageGym(); }

    @Override
    protected String baseSql() {
        return "SELECT t.trainer_id AS ID, t.trainer_name AS Name, t.gender AS Gender, t.contact_number AS Contact, sp.field AS Specialization, "
                + "t.session_fee AS `Fee (Rs)`, "
                + "(SELECT COUNT(*) FROM trainer_has_member h WHERE h.trainer_trainer_id = t.trainer_id) AS Members, "
                + "st.status AS Status "
                + "FROM trainer t "
                + "JOIN specalization sp ON sp.specalization_id = t.specalization_specalization_id "
                + "JOIN trainer_active_status st ON st.trainer_active_status_id = t.trainer_active_status_trainer_active_status_id";
    }

    @Override protected String[] searchColumns() { return new String[]{"t.trainer_name", "t.contact_number", "sp.field", "st.status"}; }
    @Override protected String orderBy() { return "t.trainer_id"; }

    @Override
    protected F[] fields() {
        return new F[]{
            F.image("profile_img", "Photo"),
            F.text("trainer_name", "Trainer name"),
            F.choice("gender", "Gender", "Male", "Female", "Other"),
            F.text("contact_number", "Contact number").phone(),
            F.decimal("session_fee", "Session fee (Rs)"),
            F.combo("specalization_specalization_id", "Specialization", "SELECT specalization_id, field FROM specalization ORDER BY field"),
            F.combo("trainer_active_status_trainer_active_status_id", "Status",
                    "SELECT trainer_active_status_id, status FROM trainer_active_status ORDER BY trainer_active_status_id")
        };
    }

    private void assignDialog(int trainerId, String trainerName) {
        DefaultListModel<Db.Item> have = new DefaultListModel<>(), free = new DefaultListModel<>();
        try {
            for (Db.Item i : Db.items("SELECT m.member_id, CONCAT(m.name, '  (#', m.member_id, ')') FROM member m "
                    + "JOIN trainer_has_member h ON h.member_member_id = m.member_id WHERE h.trainer_trainer_id=? ORDER BY m.name", trainerId))
                have.addElement(i);
            for (Db.Item i : Db.items("SELECT m.member_id, CONCAT(m.name, '  (#', m.member_id, ')') FROM member m "
                    + "WHERE m.member_id NOT IN (SELECT member_member_id FROM trainer_has_member WHERE trainer_trainer_id=?) ORDER BY m.name", trainerId))
                free.addElement(i);
        } catch (SQLException e) { error(Util.friendly(e)); return; }

        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this), "Assign members", Dialog.ModalityType.APPLICATION_MODAL);
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Theme.BG);
        root.setBorder(new EmptyBorder(20, 24, 18, 24));
        root.add(Widgets.label("Members of " + trainerName, 18f, true, Theme.TEXT), BorderLayout.NORTH);

        JList<Db.Item> haveL = list(have), freeL = list(free);
        JPanel mid = Widgets.transparent(new GridLayout(2, 1, 0, 8));
        Widgets.Btn toHave = Widgets.primary("<  Add"), toFree = Widgets.ghost("Remove  >");
        toHave.addActionListener(e -> move(freeL, free, have));
        toFree.addActionListener(e -> move(haveL, have, free));
        mid.add(toHave);
        mid.add(toFree);
        JPanel midWrap = Widgets.transparent(new GridBagLayout());
        midWrap.add(mid);

        JPanel left = Widgets.transparent(new BorderLayout(0, 6));
        left.add(Widgets.label("Assigned", 12.5f, true, Theme.MUTED), BorderLayout.NORTH);
        left.add(Widgets.scroll(haveL), BorderLayout.CENTER);
        JPanel right = Widgets.transparent(new BorderLayout(0, 6));
        right.add(Widgets.label("Available", 12.5f, true, Theme.MUTED), BorderLayout.NORTH);
        right.add(Widgets.scroll(freeL), BorderLayout.CENTER);
        JPanel lists = Widgets.transparent(new BorderLayout(12, 0));
        left.setPreferredSize(new Dimension(250, 300));
        right.setPreferredSize(new Dimension(250, 300));
        lists.add(left, BorderLayout.WEST);
        lists.add(midWrap, BorderLayout.CENTER);
        lists.add(right, BorderLayout.EAST);
        root.add(lists, BorderLayout.CENTER);

        JPanel btns = Widgets.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        Widgets.Btn cancel = Widgets.ghost("Cancel"), save = Widgets.primary("Save");
        cancel.addActionListener(e -> dlg.dispose());
        save.addActionListener(e -> {
            try {
                Db.update("DELETE FROM trainer_has_member WHERE trainer_trainer_id=?", trainerId);
                List<Db.Item> sel = new ArrayList<>();
                for (int i = 0; i < have.size(); i++) sel.add(have.get(i));
                for (Db.Item m : sel) Db.update("INSERT INTO trainer_has_member (trainer_trainer_id, member_member_id) VALUES (?,?)", trainerId, m.id);
                refresh();
                dlg.dispose();
            } catch (SQLException ex) { error(Util.friendly(ex)); }
        });
        btns.add(cancel);
        btns.add(save);
        root.add(btns, BorderLayout.SOUTH);
        dlg.setContentPane(root);
        dlg.pack();
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private static JList<Db.Item> list(DefaultListModel<Db.Item> m) {
        JList<Db.Item> l = new JList<>(m);
        l.setBackground(Theme.CARD);
        l.setForeground(Theme.TEXT);
        l.setSelectionBackground(Theme.GREEN);
        l.setSelectionForeground(Color.WHITE);
        l.setFixedCellHeight(30);
        l.setFont(Theme.font(Font.PLAIN, 13f));
        return l;
    }

    private static void move(JList<Db.Item> from, DefaultListModel<Db.Item> src, DefaultListModel<Db.Item> dst) {
        List<Db.Item> sel = from.getSelectedValuesList();
        for (Db.Item i : sel) { src.removeElement(i); dst.addElement(i); }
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
        btnProfile = new Widgets.Btn("Profile", Widgets.Kind.GHOST);
        btnAssign = new Widgets.Btn("Assign Members", Widgets.Kind.GHOST);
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
        btnProfile.setText("Profile");
        btnProfile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProfileActionPerformed(evt);
            }
        });
        bar.add(btnProfile);
        btnAssign.setText("Assign Members");
        btnAssign.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAssignActionPerformed(evt);
            }
        });
        bar.add(btnAssign);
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

    private void btnProfileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProfileActionPerformed
        int id = DataTable.selectedId(table);
        if (id < 0) { warn("Select a trainer first."); return; }
        new TrainerDetails(SwingUtilities.getWindowAncestor(this), id).setVisible(true);
    }//GEN-LAST:event_btnProfileActionPerformed

    private void btnAssignActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAssignActionPerformed
        int id = DataTable.selectedId(table);
        if (id < 0) { warn("Select a trainer first."); return; }
        assignDialog(id, String.valueOf(DataTable.selectedValue(table, 1)));
    }//GEN-LAST:event_btnAssignActionPerformed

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
    private javax.swing.JButton btnAssign;
    private javax.swing.JButton btnCsv;
    private javax.swing.JButton btnProfile;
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
