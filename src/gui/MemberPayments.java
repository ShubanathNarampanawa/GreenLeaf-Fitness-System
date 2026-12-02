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


public class MemberPayments extends CrudPanel {
    public MemberPayments() {
        initComponents();
         GreenOptionPane.apply();
        seedPaymentTypes();
        btnBill = Widgets.ghost("Bill");
        btnBill.setEnabled(false);
        btnBill.addActionListener(e -> { int id = DataTable.selectedId(table); if (id >= 0) showBill(id); });
        bar.add(btnBill, 1);                     
        init(titleLabel, crumbLabel, search, count, table, editBtn, delBtn, addBtn, bar);
    }

    private Widgets.Btn btnBill;

  
    private void seedPaymentTypes() {
        try {
            if (Db.number("SELECT COUNT(*) FROM memberPaymentType") == 0) {
                for (String t : new String[]{"Cash", "Card", "Online Transfer"})
                    Db.update("INSERT INTO memberPaymentType (type) VALUES (?)", t);
            }
        } catch (SQLException ex) {  }
    }

    @Override protected void onSelectionChanged(int id) { if (btnBill != null) btnBill.setEnabled(id >= 0); }

    @Override protected void afterSave(boolean isNew, int id) {
        if (isNew && id > 0) javax.swing.SwingUtilities.invokeLater(() -> showBill(id));  
    }

   
    private void showBill(int id) {
        try {
            Db.query("SELECT p.payment_id, m.member_id, m.name, m.NIC, m.contact, p.payment_date, p.session_cost, \n"
                    + "p.equipment_cost, p.total_amount, IFNULL(pt.type, '-') "
                    + "FROM payment p JOIN member m ON m.member_id = p.member_member_id "
                    + "LEFT JOIN memberPaymentType pt ON pt.id = p.memberPaymentType_id WHERE p.payment_id = ?", rs -> {
                if (!rs.next()) return;
                String no = String.format("GL-%05d", rs.getInt(1));
                BillDialog.Bill b = new BillDialog.Bill("PAYMENT BILL", no);
                b.pair("Member", rs.getString(3) + " (#" + rs.getInt(2) + ")");
                b.pair("NIC", rs.getString(4));
                b.pair("Contact", rs.getString(5));
                b.pair("Payment date", String.valueOf(rs.getDate(6)));
                b.pair("Paid by", rs.getString(10));
                b.line('-');
                b.pair("Session fees", Util.money(rs.getDouble(7)));
                b.pair("Equipment charges", Util.money(rs.getDouble(8)));
                b.total("TOTAL", rs.getDouble(9));
                b.footer("Thank you for training with us!", "Keep this bill as your payment proof.");
                BillDialog.show(this, "Bill " + no, b.toString(), "bill-" + no);
            }, id);
        } catch (SQLException ex) { error(Util.friendly(ex)); }
    }

    @Override protected String title() { return "Payment"; }
    @Override protected String table() { return "payment"; }
    @Override protected String idColumn() { return "payment_id"; }

    @Override
    protected String baseSql() {
        return "SELECT p.payment_id AS ID, m.name AS Member, p.payment_date AS Date, p.session_cost AS `Session Cost`, "
                + "p.equipment_cost AS `Equipment Cost`, p.total_amount AS `Total (Rs)`, IFNULL(pt.type, '-') AS `Paid By` "
                + "FROM payment p JOIN member m ON m.member_id = p.member_member_id "
                + "LEFT JOIN memberPaymentType pt ON pt.id = p.memberPaymentType_id";
    }

    @Override protected String[] searchColumns() { return new String[]{"m.name", "p.payment_date", "p.payment_id"}; }
    @Override protected String orderBy() { return "p.payment_date DESC, p.payment_id DESC"; }

    @Override
    protected F[] fields() {
        return new F[]{
            F.combo("member_member_id", "Member", "SELECT member_id, CONCAT(name, '  (#', member_id, ')') FROM member ORDER BY name"),
            F.date("payment_date", "Payment date"),
            F.combo("memberPaymentType_id", "Payment type", "SELECT id, type FROM memberPaymentType ORDER BY id"),
            F.decimal("session_cost", "Session cost (Rs)"),
            F.decimal("equipment_cost", "Equipment cost (Rs)"),
            F.decimal("total_amount", "Total amount (Rs)").computed()
        };
    }

    @Override
    protected String beforeSave(Map<String, Object> v, boolean isNew, int id) {
        BigDecimal total = ((BigDecimal) v.get("session_cost")).add((BigDecimal) v.get("equipment_cost"));
        if (total.signum() <= 0) return "Total amount must be greater than zero.";
        v.put("total_amount", total);
        return null;
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void formBuilt(boolean isNew, Map<String, F> f) {
        JTextField session = (JTextField) f.get("session_cost").comp, equip = (JTextField) f.get("equipment_cost").comp,
                total = (JTextField) f.get("total_amount").comp;
        Runnable calc = () -> {
            try {
                BigDecimal t = new BigDecimal(session.getText().trim()).add(new BigDecimal(equip.getText().trim()));
                total.setText(t.toPlainString());
            } catch (Exception ex) { total.setText(""); }
        };
        DocumentListener dl = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { calc.run(); }
            public void removeUpdate(DocumentEvent e) { calc.run(); }
            public void changedUpdate(DocumentEvent e) { calc.run(); }
        };
        session.getDocument().addDocumentListener(dl);
        equip.getDocument().addDocumentListener(dl);
        if (isNew) {
            session.setText("0");
            equip.setText("0");
            JComboBox<Db.Item> member = (JComboBox<Db.Item>) f.get("member_member_id").comp;
            member.addActionListener(e -> {
                Db.Item m = (Db.Item) member.getSelectedItem();
                if (m == null) return;
                try {
                    double sum = Db.number("SELECT SUM(t.session_fee) FROM session s JOIN trainer t ON t.trainer_id=s.trainer_trainer_id "
                            + "WHERE s.member_member_id=? AND YEAR(s.session_date)=YEAR(CURDATE()) AND MONTH(s.session_date)=MONTH(CURDATE()) "
                            + "AND s.session_date<=CURDATE()", m.id);
                    session.setText(new BigDecimal(sum).setScale(2, java.math.RoundingMode.HALF_UP).toPlainString());
                } catch (SQLException ex) { }
            });
            member.setSelectedIndex(member.getItemCount() > 0 ? 0 : -1);
            if (member.getItemCount() > 0) member.getActionListeners()[member.getActionListeners().length - 1]
                    .actionPerformed(new java.awt.event.ActionEvent(member, 0, ""));
        }
        calc.run();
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
