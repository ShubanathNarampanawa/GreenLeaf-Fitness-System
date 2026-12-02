package gui;

import database.AppUser;
import database.Db;
import database.Util;
import java.awt.EventQueue;
import java.sql.SQLException;
import javax.swing.ImageIcon;
import ui.Theme;
import ui.Widgets;

public class Login extends javax.swing.JFrame {


    private final char echo;

    public Login() {
        initComponents();
        
        setIconImage(new ImageIcon(getClass().getResource("/images/logo.jpeg")).getImage());
        
         GreenOptionPane.apply();
        echo = txtPass.getEchoChar();
        getRootPane().setDefaultButton(btnLogin);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlRoot = new javax.swing.JPanel();
        pnlBrand = new ui.Painters.Brand();
        pnlForm = new javax.swing.JPanel();
        lblWelcome = new javax.swing.JLabel();
        filler1 = new javax.swing.Box.Filler(new java.awt.Dimension(0, 4), new java.awt.Dimension(0, 4), new java.awt.Dimension(32767, 4));
        lblSignIn = new javax.swing.JLabel();
        filler2 = new javax.swing.Box.Filler(new java.awt.Dimension(0, 28), new java.awt.Dimension(0, 28), new java.awt.Dimension(32767, 28));
        pnlUserCell = new javax.swing.JPanel();
        lblUser = new javax.swing.JLabel();
        txtUser = new Widgets.Field(20);
        filler3 = new javax.swing.Box.Filler(new java.awt.Dimension(0, 14), new java.awt.Dimension(0, 14), new java.awt.Dimension(32767, 14));
        pnlPassCell = new javax.swing.JPanel();
        lblPass = new javax.swing.JLabel();
        txtPass = new Widgets.Pass(20);
        filler4 = new javax.swing.Box.Filler(new java.awt.Dimension(0, 8), new java.awt.Dimension(0, 8), new java.awt.Dimension(32767, 8));
        chkShow = new javax.swing.JCheckBox();
        filler5 = new javax.swing.Box.Filler(new java.awt.Dimension(0, 6), new java.awt.Dimension(0, 6), new java.awt.Dimension(32767, 6));
        lblMessage = new javax.swing.JLabel();
        filler6 = new javax.swing.Box.Filler(new java.awt.Dimension(0, 10), new java.awt.Dimension(0, 10), new java.awt.Dimension(32767, 10));
        btnLogin = new Widgets.Btn("Login", Widgets.Kind.PRIMARY);

        setTitle("GreenLeaf Fitness Center - Login");
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        pnlRoot.setLayout(new java.awt.GridLayout(1, 2));

        pnlBrand.setLayout(null);
        pnlRoot.add(pnlBrand);

        pnlForm.setBackground(new java.awt.Color(26, 28, 35));
        pnlForm.setBorder(javax.swing.BorderFactory.createEmptyBorder(80, 56, 40, 56));
        pnlForm.setLayout(new javax.swing.BoxLayout(pnlForm, javax.swing.BoxLayout.Y_AXIS));

        lblWelcome.setText("GreenLeaf Fitness");
        lblWelcome.setFont(Theme.font(java.awt.Font.BOLD, 26f));
        lblWelcome.setForeground(new java.awt.Color(236, 238, 243));
        pnlForm.add(lblWelcome);
        pnlForm.add(filler1);

        lblSignIn.setText("Sign in to continue to your dashboard");
        lblSignIn.setFont(Theme.font(java.awt.Font.PLAIN, 12.5f));
        lblSignIn.setForeground(new java.awt.Color(139, 144, 160));
        pnlForm.add(lblSignIn);
        pnlForm.add(filler2);

        pnlUserCell.setOpaque(false);
        pnlUserCell.setAlignmentX(0.0F);
        pnlUserCell.setLayout(new java.awt.BorderLayout(0, 5));

        lblUser.setText("User name");
        lblUser.setFont(Theme.font(java.awt.Font.BOLD, 12.5f));
        lblUser.setForeground(new java.awt.Color(139, 144, 160));
        pnlUserCell.add(lblUser, java.awt.BorderLayout.NORTH);
        pnlUserCell.add(txtUser, java.awt.BorderLayout.CENTER);

        pnlForm.add(pnlUserCell);
        pnlForm.add(filler3);

        pnlPassCell.setOpaque(false);
        pnlPassCell.setAlignmentX(0.0F);
        pnlPassCell.setLayout(new java.awt.BorderLayout(0, 5));

        lblPass.setText("Password");
        lblPass.setFont(Theme.font(java.awt.Font.BOLD, 12.5f));
        lblPass.setForeground(new java.awt.Color(139, 144, 160));
        pnlPassCell.add(lblPass, java.awt.BorderLayout.NORTH);
        pnlPassCell.add(txtPass, java.awt.BorderLayout.CENTER);

        pnlForm.add(pnlPassCell);
        pnlForm.add(filler4);

        chkShow.setBackground(new java.awt.Color(26, 28, 35));
        chkShow.setForeground(new java.awt.Color(139, 144, 160));
        chkShow.setText("Show password");
        chkShow.setFocusPainted(false);
        chkShow.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkShowActionPerformed(evt);
            }
        });
        pnlForm.add(chkShow);
        pnlForm.add(filler5);

        lblMessage.setText(" ");
        lblMessage.setFont(Theme.font(java.awt.Font.BOLD, 12.5f));
        lblMessage.setForeground(new java.awt.Color(242, 85, 90));
        pnlForm.add(lblMessage);
        pnlForm.add(filler6);

        btnLogin.setText("Login");
        btnLogin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLoginActionPerformed(evt);
            }
        });
        pnlForm.add(btnLogin);

        pnlRoot.add(pnlForm);

        getContentPane().add(pnlRoot, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void chkShowActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkShowActionPerformed
        txtPass.setEchoChar(chkShow.isSelected() ? (char) 0 : echo);
    }//GEN-LAST:event_chkShowActionPerformed

    private void btnLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoginActionPerformed
        String u = txtUser.getText().trim();
        String p = new String(txtPass.getPassword());
        if (u.isEmpty() || p.isEmpty()) { lblMessage.setText("Please enter user name and password."); return; }
        try {
            int[] staffId = {0};
            String[] who = new String[2];
            Db.query("SELECT s.staff_id, s.name, r.rol_name FROM userbility u "
                            + "JOIN staff s ON u.staff_staff_id = s.staff_id JOIN roll r ON s.roll_roll_id = r.roll_id "
                            + "WHERE u.Username = ? AND u.password = ?", rs -> {
                        if (rs.next()) { staffId[0] = rs.getInt(1); who[0] = rs.getString(2); who[1] = rs.getString(3); }
                    }, u, p);
            if (staffId[0] == 0) {
                lblMessage.setText("Invalid user name or password.");
                txtPass.setText("");
                return;
            }
            AppUser.set(staffId[0], who[0], who[1]);
            new Dashboard(who[0], who[1]).setVisible(true);  
            dispose();                                        
        } catch (SQLException e) {
            lblMessage.setText("<html>" + Util.friendly(e).replace("\n", "<br>") + "</html>");
        }
    }//GEN-LAST:event_btnLoginActionPerformed

    public static void main(String[] args) {
        Theme.install();
        EventQueue.invokeLater(() -> new Login().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLogin;
    private javax.swing.JCheckBox chkShow;
    private javax.swing.Box.Filler filler1;
    private javax.swing.Box.Filler filler2;
    private javax.swing.Box.Filler filler3;
    private javax.swing.Box.Filler filler4;
    private javax.swing.Box.Filler filler5;
    private javax.swing.Box.Filler filler6;
    private javax.swing.JLabel lblMessage;
    private javax.swing.JLabel lblPass;
    private javax.swing.JLabel lblSignIn;
    private javax.swing.JLabel lblUser;
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JPanel pnlBrand;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlPassCell;
    private javax.swing.JPanel pnlRoot;
    private javax.swing.JPanel pnlUserCell;
    private javax.swing.JPasswordField txtPass;
    private javax.swing.JTextField txtUser;
    // End of variables declaration//GEN-END:variables
}
