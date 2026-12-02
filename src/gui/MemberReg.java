package gui;

import ui.Widgets;
import ui.Theme;
import ui.DataTable;


public class MemberReg extends CrudPanel {

    public MemberReg() {
        initComponents();
         GreenOptionPane.apply();
        init(titleLabel, crumbLabel, search, count, table, editBtn, delBtn, addBtn, bar);
    }

    @Override protected String title() { return "Member"; }
    @Override protected String table() { return "member"; }
    @Override protected String idColumn() { return "member_id"; }

    @Override
    protected String baseSql() {
        return "SELECT m.member_id AS ID, m.name AS Name, m.NIC AS NIC, m.gender AS Gender, m.age AS Age, m.contact AS Contact, "
                + "t.type AS Membership, m.join_date AS Joined, s.status AS Status "
                + "FROM member m "
                + "JOIN membership_type t ON t.membership_type_id = m.membership_type_membership_type_id "
                + "JOIN member_active_status s ON s.member_active_status_id = m.member_active_member_active_id";
    }

    @Override protected String[] searchColumns() { return new String[]{"m.name", "m.NIC", "m.contact", "t.type", "s.status", "m.member_id"}; }
    @Override protected String orderBy() { return "m.member_id DESC"; }

    @Override
    protected F[] fields() {
        return new F[]{
            F.image("member_image", "Photo"),
            F.text("name", "Full name"),
            F.text("NIC", "NIC").nic(),
            F.choice("gender", "Gender", "Male", "Female", "Other"),
            F.integer("age", "Age").range(10, 100),
            F.text("contact", "Contact number").phone(),
            F.text("address", "Address"),
            F.date("join_date", "Join date"),
            F.combo("membership_type_membership_type_id", "Membership type",
                    "SELECT membership_type_id, type FROM membership_type ORDER BY membership_type_id"),
            F.combo("member_active_member_active_id", "Status",
                    "SELECT member_active_status_id, status FROM member_active_status ORDER BY member_active_status_id")
        };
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
