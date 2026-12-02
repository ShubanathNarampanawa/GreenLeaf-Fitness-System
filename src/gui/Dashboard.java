package gui;

import database.AppUser;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;
import ui.DataTable;
import ui.Theme;
import ui.Widgets;
import javax.swing.*;
import java.awt.*;

public class Dashboard extends javax.swing.JFrame {

    private final Map<String, Widgets.Btn> buttons = new LinkedHashMap<>();
    private final Timer clock;

    public Dashboard(String staffName, String position) {
        AppUser.name = staffName;
        AppUser.position = position;
        initComponents();
        
         setIconImage(new ImageIcon(getClass().getResource("/images/logo.jpeg")).getImage());
        
         GreenOptionPane.apply();

 
        lblSideName.setText(staffName);
        lblSidePos.setText(position);
        lblTopName.setText(AppUser.name);
        lblTopPos.setText(AppUser.position);
        ((ui.Painters.Avatar) pnlAvatar).setInitial(AppUser.name);
        refreshAvatar();

      
        buttons.put("home", (Widgets.Btn) btnHome);
      
        String[] keys = {"members", "trainers", "sessions", "equipment", "payments", "staff"};
        JButton[] btns = {btnMembers, btnTrainers, btnSessions, btnEquipment, btnPayments, btnStaff};
        for (int i = 0; i < keys.length; i++) {
            if (AppUser.canOpen(keys[i])) {
                buttons.put(keys[i], (Widgets.Btn) btns[i]);
            } else {
                pnlMenu.remove(btns[i]);
            }
        }

        clock = new Timer(1000, e -> lblClock.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy   HH:mm:ss", Locale.ENGLISH))));
        clock.setInitialDelay(0);
        clock.start();
        show("home");
    }


    public void refreshAvatar() {
        ((ui.Painters.Avatar) pnlAvatar).setImage(database.ImageStore.loadStaff(AppUser.staffId));
    }


    public void show(String key) {
        if (!AppUser.canOpen(key)) {
            GreenOptionPane.apply();
            JOptionPane.showMessageDialog(this, "Your role (" + AppUser.position + ") cannot open this page.", "Access denied", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JPanel p;
        String label;
        switch (key) {
            case "members":
                p = new MemberReg();
                label = "Members";
                break;
            case "trainers":
                p = new TrainerMetrix();
                label = "Trainers";
                break;
            case "sessions":
                p = new LiveSessions();
                label = "Live Sessions";
                break;
            case "equipment":
                p = new Assert();
                label = "Equipment";
                break;
            case "payments":
                p = new Payments();
                label = "Payments";
                break;
            case "staff":
                p = new StaffHub();
                label = "Staff Hub";
                break;
            default:
                p = new Main(this);
                label = "Dashboard";
                key = "home";
        }
        pnlContent.removeAll();
        pnlContent.add(p, java.awt.BorderLayout.CENTER);
        pnlContent.revalidate();
        pnlContent.repaint();
        lblPageTitle.setText(label);
        for (Map.Entry<String, Widgets.Btn> e : buttons.entrySet()) {
            e.getValue().setActive(e.getKey().equals(key));
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlRoot = new javax.swing.JPanel();
        pnlSidebar = new javax.swing.JPanel();
        pnlBrand = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        lblSub = new javax.swing.JLabel();
        pnlMenuWrap = new javax.swing.JPanel();
        pnlMenu = new javax.swing.JPanel();
        btnHome = new Widgets.Btn("Dashboard", Widgets.Kind.SIDEBAR);
        btnMembers = new Widgets.Btn("Members", Widgets.Kind.SIDEBAR);
        btnTrainers = new Widgets.Btn("Trainers", Widgets.Kind.SIDEBAR);
        btnSessions = new Widgets.Btn("Live Sessions", Widgets.Kind.SIDEBAR);
        btnEquipment = new Widgets.Btn("Equipment", Widgets.Kind.SIDEBAR);
        btnPayments = new Widgets.Btn("Payments", Widgets.Kind.SIDEBAR);
        btnStaff = new Widgets.Btn("Staff Hub", Widgets.Kind.SIDEBAR);
        pnlUser = new Widgets.Card(14, Theme.CARD);
        pnlWho = new javax.swing.JPanel();
        lblSideName = new javax.swing.JLabel();
        lblSidePos = new javax.swing.JLabel();
        btnLogout = new Widgets.Btn("Log Out", Widgets.Kind.DANGER);
        pnlRight = new javax.swing.JPanel();
        pnlTopBar = new Widgets.Card(14, Theme.CARD);
        lblPageTitle = new javax.swing.JLabel();
        pnlEast = new javax.swing.JPanel();
        lblClock = new javax.swing.JLabel();
        pnlAvatar = new ui.Painters.Avatar();
        pnlTopWho = new javax.swing.JPanel();
        lblTopName = new javax.swing.JLabel();
        lblTopPos = new javax.swing.JLabel();
        pnlContent = new javax.swing.JPanel();

        setTitle("GreenLeaf Fitness Center");
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(1180, 720));

        pnlRoot.setBackground(new java.awt.Color(26, 28, 35));
        pnlRoot.setPreferredSize(new java.awt.Dimension(1360, 820));
        pnlRoot.setLayout(new java.awt.BorderLayout());
        pnlSidebar.setBackground(new java.awt.Color(21, 23, 28));
        pnlSidebar.setPreferredSize(new java.awt.Dimension(236, 0));
        pnlSidebar.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 16, 18, 16));
        pnlSidebar.setLayout(new java.awt.BorderLayout());
        pnlBrand.setOpaque(false);
        pnlBrand.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 6, 22, 0));
        pnlBrand.setLayout(new java.awt.GridLayout(2, 1, 0, 0));
        lblLogo.setText("GreenLeaf");
        lblLogo.setFont(Theme.font(java.awt.Font.BOLD, 22f));
        lblLogo.setForeground(new java.awt.Color(236, 238, 243));
        pnlBrand.add(lblLogo);
        lblSub.setText("FITNESS CENTER");
        lblSub.setFont(Theme.font(java.awt.Font.BOLD, 10.5f));
        lblSub.setForeground(new java.awt.Color(255, 106, 19));
        pnlBrand.add(lblSub);
        pnlSidebar.add(pnlBrand, java.awt.BorderLayout.NORTH);
        pnlMenuWrap.setOpaque(false);
        pnlMenuWrap.setLayout(new java.awt.BorderLayout());
        pnlMenu.setOpaque(false);
        pnlMenu.setLayout(new java.awt.GridLayout(0, 1, 0, 6));
        btnHome.setText("Dashboard");
        btnHome.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHomeActionPerformed(evt);
            }
        });
        pnlMenu.add(btnHome);
        btnMembers.setText("Members");
        btnMembers.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMembersActionPerformed(evt);
            }
        });
        pnlMenu.add(btnMembers);
        btnTrainers.setText("Trainers");
        btnTrainers.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTrainersActionPerformed(evt);
            }
        });
        pnlMenu.add(btnTrainers);
        btnSessions.setText("Live Sessions");
        btnSessions.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSessionsActionPerformed(evt);
            }
        });
        pnlMenu.add(btnSessions);
        btnEquipment.setText("Equipment");
        btnEquipment.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEquipmentActionPerformed(evt);
            }
        });
        pnlMenu.add(btnEquipment);
        btnPayments.setText("Payments");
        btnPayments.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPaymentsActionPerformed(evt);
            }
        });
        pnlMenu.add(btnPayments);
        btnStaff.setText("Staff Hub");
        btnStaff.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnStaffActionPerformed(evt);
            }
        });
        pnlMenu.add(btnStaff);
        pnlMenuWrap.add(pnlMenu, java.awt.BorderLayout.NORTH);
        pnlSidebar.add(pnlMenuWrap, java.awt.BorderLayout.CENTER);
        pnlUser.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        pnlUser.setLayout(new java.awt.BorderLayout(0, 10));
        pnlWho.setOpaque(false);
        pnlWho.setLayout(new java.awt.GridLayout(2, 1, 0, 0));
        lblSideName.setText("Name");
        lblSideName.setFont(Theme.font(java.awt.Font.BOLD, 13.5f));
        lblSideName.setForeground(new java.awt.Color(236, 238, 243));
        pnlWho.add(lblSideName);
        lblSidePos.setText("Position");
        lblSidePos.setFont(Theme.font(java.awt.Font.PLAIN, 11.5f));
        lblSidePos.setForeground(new java.awt.Color(139, 144, 160));
        pnlWho.add(lblSidePos);
        pnlUser.add(pnlWho, java.awt.BorderLayout.NORTH);
        btnLogout.setText("Log Out");
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });
        pnlUser.add(btnLogout, java.awt.BorderLayout.SOUTH);
        pnlSidebar.add(pnlUser, java.awt.BorderLayout.SOUTH);
        pnlRoot.add(pnlSidebar, java.awt.BorderLayout.WEST);
        pnlRight.setBackground(new java.awt.Color(26, 28, 35));
        pnlRight.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 10, 14));
        pnlRight.setLayout(new java.awt.BorderLayout(0, 8));
        pnlTopBar.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 18, 10, 18));
        pnlTopBar.setLayout(new java.awt.BorderLayout());
        lblPageTitle.setText("Dashboard");
        lblPageTitle.setFont(Theme.font(java.awt.Font.BOLD, 15f));
        lblPageTitle.setForeground(new java.awt.Color(236, 238, 243));
        pnlTopBar.add(lblPageTitle, java.awt.BorderLayout.WEST);
        pnlEast.setOpaque(false);
        pnlEast.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 14, 0));
        lblClock.setText("");
        lblClock.setFont(Theme.font(java.awt.Font.PLAIN, 12.5f));
        lblClock.setForeground(new java.awt.Color(139, 144, 160));
        pnlEast.add(lblClock);
        pnlAvatar.setPreferredSize(new java.awt.Dimension(36, 36));
        pnlAvatar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 5, 5));
        pnlEast.add(pnlAvatar);
        pnlTopWho.setOpaque(false);
        pnlTopWho.setLayout(new java.awt.GridLayout(2, 1, 0, 0));
        lblTopName.setText("Name");
        lblTopName.setFont(Theme.font(java.awt.Font.BOLD, 13f));
        lblTopName.setForeground(new java.awt.Color(236, 238, 243));
        pnlTopWho.add(lblTopName);
        lblTopPos.setText("Position");
        lblTopPos.setFont(Theme.font(java.awt.Font.PLAIN, 11.5f));
        lblTopPos.setForeground(new java.awt.Color(139, 144, 160));
        pnlTopWho.add(lblTopPos);
        pnlEast.add(pnlTopWho);
        pnlTopBar.add(pnlEast, java.awt.BorderLayout.EAST);
        pnlRight.add(pnlTopBar, java.awt.BorderLayout.NORTH);
        pnlContent.setBackground(new java.awt.Color(26, 28, 35));
        pnlContent.setLayout(new java.awt.BorderLayout());
        pnlRight.add(pnlContent, java.awt.BorderLayout.CENTER);
        pnlRoot.add(pnlRight, java.awt.BorderLayout.CENTER);
        getContentPane().add(pnlRoot, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnHomeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHomeActionPerformed
        show("home");
    }//GEN-LAST:event_btnHomeActionPerformed

    private void btnMembersActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMembersActionPerformed
        show("members");
    }//GEN-LAST:event_btnMembersActionPerformed

    private void btnTrainersActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTrainersActionPerformed
        show("trainers");
    }//GEN-LAST:event_btnTrainersActionPerformed

    private void btnSessionsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSessionsActionPerformed
        show("sessions");
    }//GEN-LAST:event_btnSessionsActionPerformed

    private void btnEquipmentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEquipmentActionPerformed
        show("equipment");
    }//GEN-LAST:event_btnEquipmentActionPerformed

    private void btnPaymentsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPaymentsActionPerformed
        show("payments");
    }//GEN-LAST:event_btnPaymentsActionPerformed

    private void btnStaffActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffActionPerformed
        show("staff");
    }//GEN-LAST:event_btnStaffActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        UIManager.put("Button.background", new Color(46, 204, 113));
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.border", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(46, 204, 113), 1, true),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));
        UIManager.put("Button.focus", new Color(46, 204, 113));

        int ok = JOptionPane.showConfirmDialog(
                this,
                "Log out of GreenLeaf?",
                "Log out",
                JOptionPane.YES_NO_OPTION
        );

        if (ok != JOptionPane.YES_OPTION) {
            return;
        }

        clock.stop();
        AppUser.set(0, "", "");
        dispose();
        new Login().setVisible(true);
    }//GEN-LAST:event_btnLogoutActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEquipment;
    private javax.swing.JButton btnHome;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnMembers;
    private javax.swing.JButton btnPayments;
    private javax.swing.JButton btnSessions;
    private javax.swing.JButton btnStaff;
    private javax.swing.JButton btnTrainers;
    private javax.swing.JLabel lblClock;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblPageTitle;
    private javax.swing.JLabel lblSideName;
    private javax.swing.JLabel lblSidePos;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTopName;
    private javax.swing.JLabel lblTopPos;
    private javax.swing.JPanel pnlAvatar;
    private javax.swing.JPanel pnlBrand;
    private javax.swing.JPanel pnlContent;
    private javax.swing.JPanel pnlEast;
    private javax.swing.JPanel pnlMenu;
    private javax.swing.JPanel pnlMenuWrap;
    private javax.swing.JPanel pnlRight;
    private javax.swing.JPanel pnlRoot;
    private javax.swing.JPanel pnlSidebar;
    private javax.swing.JPanel pnlTopBar;
    private javax.swing.JPanel pnlTopWho;
    private javax.swing.JPanel pnlUser;
    private javax.swing.JPanel pnlWho;
    // End of variables declaration//GEN-END:variables
}
