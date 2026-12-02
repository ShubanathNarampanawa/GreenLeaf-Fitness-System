package gui;

import database.AppUser;
import java.awt.CardLayout;
import ui.DataTable;
import ui.Theme;
import ui.Widgets;


public class Payments extends javax.swing.JPanel {

    public Payments() {
        initComponents();
         GreenOptionPane.apply();
        pnlBody.add(new MemberPayments(), "member");
        ((Widgets.Btn) btnMemberTab).setActive(true);
        if (AppUser.canPayroll()) {
            pnlBody.add(new StaffPayments(), "staff");     
        } else {
            pnlTabs.remove(btnStaffTab);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTabs = new javax.swing.JPanel();
        btnMemberTab = new Widgets.Btn("Member Payments", Widgets.Kind.SIDEBAR);
        btnStaffTab = new Widgets.Btn("Staff Payroll", Widgets.Kind.SIDEBAR);
        pnlBody = new javax.swing.JPanel();

        setBackground(new java.awt.Color(26, 28, 35));
        setLayout(new java.awt.BorderLayout(0, 10));

        pnlTabs.setOpaque(false);
        pnlTabs.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));

        btnMemberTab.setText("Member Payments");
        btnMemberTab.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMemberTabActionPerformed(evt);
            }
        });
        pnlTabs.add(btnMemberTab);

        btnStaffTab.setText("Staff Payroll");
        btnStaffTab.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnStaffTabActionPerformed(evt);
            }
        });
        pnlTabs.add(btnStaffTab);

        add(pnlTabs, java.awt.BorderLayout.NORTH);

        pnlBody.setOpaque(false);
        pnlBody.setLayout(new java.awt.CardLayout());
        add(pnlBody, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnMemberTabActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMemberTabActionPerformed
        ((CardLayout) pnlBody.getLayout()).show(pnlBody, "member");
        ((Widgets.Btn) btnMemberTab).setActive(true);
        ((Widgets.Btn) btnStaffTab).setActive(false);
    }//GEN-LAST:event_btnMemberTabActionPerformed

    private void btnStaffTabActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffTabActionPerformed
        ((CardLayout) pnlBody.getLayout()).show(pnlBody, "staff");
        ((Widgets.Btn) btnMemberTab).setActive(false);
        ((Widgets.Btn) btnStaffTab).setActive(true);
    }//GEN-LAST:event_btnStaffTabActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnMemberTab;
    private javax.swing.JButton btnStaffTab;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlTabs;
    // End of variables declaration//GEN-END:variables
}
