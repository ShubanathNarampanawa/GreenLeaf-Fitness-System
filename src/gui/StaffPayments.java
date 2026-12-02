package gui;

import database.Db;
import database.Util;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Map;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import ui.DataTable;
import ui.Theme;
import ui.Widgets;


public class StaffPayments extends CrudPanel {
    public StaffPayments() {
        initComponents();
         GreenOptionPane.apply();
        btnBill = Widgets.ghost("Pay Slip");
        btnBill.setEnabled(false);
        btnBill.addActionListener(e -> { int id = DataTable.selectedId(table); if (id >= 0) showSlip(id); });
        bar.add(btnBill, 1);                  
        init(titleLabel, crumbLabel, search, count, table, editBtn, delBtn, addBtn, bar);
    }

    private Widgets.Btn btnBill;

    @Override protected void onSelectionChanged(int id) { if (btnBill != null) btnBill.setEnabled(id >= 0); }

    @Override protected void afterSave(boolean isNew, int id) {
        if (isNew && id > 0) javax.swing.SwingUtilities.invokeLater(() -> showSlip(id));  
    }


    private void showSlip(int id) {
        try {
            Db.query("SELECT p.payroll_id, s.staff_id, s.name, s.NIC, r.rol_name, p.salary, p.`date` "
                    + "FROM payroll p JOIN staff s ON s.staff_id = p.staff_staff_id JOIN roll r ON r.roll_id = s.roll_roll_id "
                    + "WHERE p.payroll_id = ?", rs -> {
                if (!rs.next()) return;
                String no = String.format("PS-%05d", rs.getInt(1));
                BillDialog.Bill b = new BillDialog.Bill("SALARY PAY SLIP", no);
                b.pair("Staff", rs.getString(3) + " (#" + rs.getInt(2) + ")");
                b.pair("NIC", rs.getString(4));
                b.pair("Role", rs.getString(5));
                b.pair("Paid on", String.valueOf(rs.getDate(7)));
                b.total("NET SALARY", rs.getDouble(6));
                b.footer("Salary payment confirmation");
                BillDialog.show(this, "Pay slip " + no, b.toString(), "payslip-" + no);
            }, id);
        } catch (SQLException ex) { error(Util.friendly(ex)); }
    }

    @Override protected String title() { return "Payroll"; }
    @Override protected String table() { return "payroll"; }
    @Override protected String idColumn() { return "payroll_id"; }

    @Override
    protected String baseSql() {
        return "SELECT p.payroll_id AS ID, p.Name AS Staff, r.rol_name AS Role, p.salary AS `Salary (Rs)`, p.`date` AS `Paid On` "
                + "FROM payroll p JOIN staff s ON s.staff_id = p.staff_staff_id JOIN roll r ON r.roll_id = s.roll_roll_id";
    }

    @Override protected String[] searchColumns() { return new String[]{"p.Name", "r.rol_name", "p.`date`"}; }
    @Override protected String orderBy() { return "p.`date` DESC, p.payroll_id DESC"; }

    @Override
    protected F[] fields() {
        return new F[]{
            F.combo("staff_staff_id", "Staff member", "SELECT staff_id, name FROM staff ORDER BY name"),
            F.decimal("salary", "Salary (Rs)"),
            F.date("date", "Payment date")
        };
    }

    @Override
    protected String beforeSave(Map<String, Object> v, boolean isNew, int id) throws SQLException {
        if (((BigDecimal) v.get("salary")).signum() <= 0) return "Salary must be greater than zero.";
        Object n = Db.scalar("SELECT name FROM staff WHERE staff_id=?", v.get("staff_staff_id"));
        v.put("Name", n == null ? "" : n.toString());
        return null;
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void formBuilt(boolean isNew, Map<String, F> f) {
        if (!isNew) return;
        JComboBox<Db.Item> staff = (JComboBox<Db.Item>) f.get("staff_staff_id").comp;
        JTextField salary = (JTextField) f.get("salary").comp;
        staff.addActionListener(e -> {
            Db.Item s = (Db.Item) staff.getSelectedItem();
            if (s == null) return;
            try {   
                Object last = Db.scalar("SELECT salary FROM payroll WHERE staff_staff_id=? ORDER BY `date` DESC, payroll_id DESC LIMIT 1", s.id);
                if (last != null) salary.setText(new BigDecimal(last.toString()).setScale(2).toPlainString());
            } catch (SQLException ex) {  }
        });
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
