package gui;

import database.Db;
import database.Util;
import java.awt.Dialog;
import java.awt.Window;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashSet;
import java.util.Set;
import javax.swing.JOptionPane;
import ui.Charts;
import ui.DataTable;
import ui.Painters;
import ui.Theme;
import ui.Widgets;


public class TrainerDetails extends javax.swing.JDialog {

    private final int trainerId;

    public TrainerDetails(Window owner, int trainerId) {
        super(owner, "Trainer details", Dialog.ModalityType.APPLICATION_MODAL);
        this.trainerId = trainerId;
        initComponents();
         GreenOptionPane.apply();
        calendar.setOnChange(m -> loadMarks());

        String name = "", field = "", phone = "", status = "";
        double fee = 0;
        long members = 0, sessions = 0;
        try {
            Object[] r = new Object[5];
            Db.query("SELECT t.trainer_name, sp.field, t.contact_number, st.status, t.session_fee FROM trainer t "
                    + "JOIN specalization sp ON sp.specalization_id=t.specalization_specalization_id "
                    + "JOIN trainer_active_status st ON st.trainer_active_status_id=t.trainer_active_status_trainer_active_status_id "
                    + "WHERE t.trainer_id=?", rs -> {
                        if (rs.next()) for (int i = 0; i < 5; i++) r[i] = rs.getObject(i + 1);
                    }, trainerId);
            name = String.valueOf(r[0]); field = String.valueOf(r[1]); phone = String.valueOf(r[2]);
            status = String.valueOf(r[3]); fee = r[4] instanceof Number ? ((Number) r[4]).doubleValue() : 0;
            members = (long) Db.number("SELECT COUNT(*) FROM trainer_has_member WHERE trainer_trainer_id=?", trainerId);
            sessions = (long) Db.number("SELECT COUNT(*) FROM session WHERE trainer_trainer_id=?", trainerId);
        } catch (SQLException e) {
            GreenOptionPane.apply();
            JOptionPane.showMessageDialog(owner, Util.friendly(e), "Error", JOptionPane.ERROR_MESSAGE);
        }
        ((Painters.CoachAvatar) pnlAvatar).setInitials(initials(name));
        ((Painters.CoachAvatar) pnlAvatar).setImage(database.ImageStore.loadTrainer(trainerId));
        lblName.setText(name);
        lblField.setText(field + " Coach");
        lblStatMembers.setText(String.valueOf(members));
        lblStatSessions.setText(String.valueOf(sessions));
        lblStatFee.setText(String.format("%,.0f", fee));
        lblPhone.setText(phone);
        lblStatus.setText(status);
        lblStatus.setForeground("Active".equals(status) ? Theme.GREEN : Theme.YELLOW);

        loadActivity(lineActivity);
        lblSchedule.setText(first(name) + "'s schedule");
        try {
            Db.query("SELECT s.session_id AS ID, s.session_date AS Date, m.name AS Member, st.type AS Type FROM session s "
                    + "JOIN member m ON m.member_id=s.member_member_id JOIN session_type st ON st.session_type_id=s.session_type_session_type_id "
                    + "WHERE s.trainer_trainer_id=? AND s.session_date >= CURDATE() - INTERVAL 3 DAY ORDER BY s.session_date LIMIT 12",
                    rs -> DataTable.load(tblSchedule, rs), trainerId);
        } catch (SQLException e) {}

        pack();
        setLocationRelativeTo(owner);
        loadMarks();
    }

    private void loadMarks() {
        YearMonth m = calendar.getMonth();
        Set<Integer> days = new HashSet<>();
        try {
            Db.query("SELECT DISTINCT DAY(session_date) FROM session WHERE trainer_trainer_id=? AND YEAR(session_date)=? AND MONTH(session_date)=?",
                    rs -> { while (rs.next()) days.add(rs.getInt(1)); }, trainerId, m.getYear(), m.getMonthValue());
        } catch (SQLException e) {}
        calendar.setMarked(days);
    }

    private void loadActivity(Charts.Line line) {
        String[] labels = new String[12];
        double[] vals = new double[12];
        LocalDate start = LocalDate.now().minusDays(11);
        try {
            for (int i = 0; i < 12; i++) {
                LocalDate d = start.plusDays(i);
                labels[i] = String.valueOf(d.getDayOfMonth());
                vals[i] = Db.number("SELECT COUNT(*) FROM session WHERE trainer_trainer_id=? AND session_date=?", trainerId, java.sql.Date.valueOf(d));
            }
        } catch (SQLException e) { }
        line.setData(labels, vals);
    }

    private static String initials(String n) {
        StringBuilder sb = new StringBuilder();
        for (String p : n.trim().split("\\s+")) if (!p.isEmpty() && sb.length() < 2) sb.append(Character.toUpperCase(p.charAt(0)));
        return sb.toString();
    }

    private static String first(String n) { int i = n.indexOf(' '); return i > 0 ? n.substring(0, i) : n; }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        java.awt.GridBagConstraints gridBagConstraints;

        pnlRoot = new javax.swing.JPanel();
        pnlProfile = new Widgets.Card();
        pnlAvatar = new ui.Painters.CoachAvatar();
        filler1 = new javax.swing.Box.Filler(new java.awt.Dimension(1, 10), new java.awt.Dimension(1, 10), new java.awt.Dimension(1, 10));
        lblName = new javax.swing.JLabel();
        lblField = new javax.swing.JLabel();
        filler2 = new javax.swing.Box.Filler(new java.awt.Dimension(1, 14), new java.awt.Dimension(1, 14), new java.awt.Dimension(1, 14));
        pnlStats = new javax.swing.JPanel();
        cardStatMembers = new Widgets.Card(12, Theme.CARD_ALT);
        lblStatMembers = new javax.swing.JLabel();
        lblCapMembers = new javax.swing.JLabel();
        cardStatSessions = new Widgets.Card(12, Theme.CARD_ALT);
        lblStatSessions = new javax.swing.JLabel();
        lblCapSessions = new javax.swing.JLabel();
        cardStatFee = new Widgets.Card(12, Theme.CARD_ALT);
        lblStatFee = new javax.swing.JLabel();
        lblCapFee = new javax.swing.JLabel();
        filler3 = new javax.swing.Box.Filler(new java.awt.Dimension(1, 16), new java.awt.Dimension(1, 16), new java.awt.Dimension(1, 16));
        lblContact = new javax.swing.JLabel();
        filler4 = new javax.swing.Box.Filler(new java.awt.Dimension(1, 6), new java.awt.Dimension(1, 6), new java.awt.Dimension(1, 6));
        lblPhoneCaption = new javax.swing.JLabel();
        lblPhone = new javax.swing.JLabel();
        filler5 = new javax.swing.Box.Filler(new java.awt.Dimension(1, 8), new java.awt.Dimension(1, 8), new java.awt.Dimension(1, 8));
        lblStatusCaption = new javax.swing.JLabel();
        lblStatus = new javax.swing.JLabel();
        filler6 = new javax.swing.Box.Filler(new java.awt.Dimension(0, 0), new java.awt.Dimension(0, 0), new java.awt.Dimension(0, 32767));
        pnlRight = new javax.swing.JPanel();
        pnlActivity = new Widgets.Card();
        lblActivity = new javax.swing.JLabel();
        lineActivity = new ui.Charts.Line();
        pnlCalendar = new Widgets.Card();
        calendar = new ui.MonthView();
        pnlSchedule = new Widgets.Card();
        lblSchedule = new javax.swing.JLabel();
        scrSchedule = Widgets.scroll(null);
        tblSchedule = DataTable.create();
        pnlFoot = new javax.swing.JPanel();
        btnClose = new Widgets.Btn("Close", Widgets.Kind.GHOST);

        setMinimumSize(new java.awt.Dimension(960, 640));

        pnlRoot.setBackground(new java.awt.Color(26, 28, 35));
        pnlRoot.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 20, 18, 20));
        pnlRoot.setLayout(new java.awt.BorderLayout(14, 14));
        pnlProfile.setPreferredSize(new java.awt.Dimension(260, 420));
        pnlProfile.setLayout(new javax.swing.BoxLayout(pnlProfile, javax.swing.BoxLayout.Y_AXIS));
        pnlAvatar.setPreferredSize(new java.awt.Dimension(96, 96));
        pnlAvatar.setMaximumSize(new java.awt.Dimension(96, 96));
        pnlAvatar.setAlignmentX(0.5f);
        pnlAvatar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 5, 5));
        pnlProfile.add(pnlAvatar);
        pnlProfile.add(filler1);
        lblName.setText("Name");
        lblName.setFont(Theme.font(java.awt.Font.BOLD, 17f));
        lblName.setForeground(new java.awt.Color(255, 106, 19));
        lblName.setAlignmentX(0.5f);
        pnlProfile.add(lblName);
        lblField.setText("Field Coach");
        lblField.setFont(Theme.font(java.awt.Font.PLAIN, 12.5f));
        lblField.setForeground(new java.awt.Color(139, 144, 160));
        lblField.setAlignmentX(0.5f);
        pnlProfile.add(lblField);
        pnlProfile.add(filler2);
        pnlStats.setOpaque(false);
        pnlStats.setMaximumSize(new java.awt.Dimension(2147483647, 64));
        pnlStats.setLayout(new java.awt.GridLayout(1, 3, 6, 0));
        cardStatMembers.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 6, 8, 6));
        cardStatMembers.setLayout(new java.awt.GridLayout(2, 1, 0, 0));
        lblStatMembers.setText("0");
        lblStatMembers.setFont(Theme.font(java.awt.Font.BOLD, 14f));
        lblStatMembers.setForeground(new java.awt.Color(236, 238, 243));
        lblStatMembers.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        cardStatMembers.add(lblStatMembers);
        lblCapMembers.setText("Members");
        lblCapMembers.setFont(Theme.font(java.awt.Font.PLAIN, 11f));
        lblCapMembers.setForeground(new java.awt.Color(139, 144, 160));
        lblCapMembers.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        cardStatMembers.add(lblCapMembers);
        pnlStats.add(cardStatMembers);
        cardStatSessions.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 6, 8, 6));
        cardStatSessions.setLayout(new java.awt.GridLayout(2, 1, 0, 0));
        lblStatSessions.setText("0");
        lblStatSessions.setFont(Theme.font(java.awt.Font.BOLD, 14f));
        lblStatSessions.setForeground(new java.awt.Color(236, 238, 243));
        lblStatSessions.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        cardStatSessions.add(lblStatSessions);
        lblCapSessions.setText("Sessions");
        lblCapSessions.setFont(Theme.font(java.awt.Font.PLAIN, 11f));
        lblCapSessions.setForeground(new java.awt.Color(139, 144, 160));
        lblCapSessions.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        cardStatSessions.add(lblCapSessions);
        pnlStats.add(cardStatSessions);
        cardStatFee.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 6, 8, 6));
        cardStatFee.setLayout(new java.awt.GridLayout(2, 1, 0, 0));
        lblStatFee.setText("0");
        lblStatFee.setFont(Theme.font(java.awt.Font.BOLD, 14f));
        lblStatFee.setForeground(new java.awt.Color(236, 238, 243));
        lblStatFee.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        cardStatFee.add(lblStatFee);
        lblCapFee.setText("Fee (Rs)");
        lblCapFee.setFont(Theme.font(java.awt.Font.PLAIN, 11f));
        lblCapFee.setForeground(new java.awt.Color(139, 144, 160));
        lblCapFee.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        cardStatFee.add(lblCapFee);
        pnlStats.add(cardStatFee);
        pnlProfile.add(pnlStats);
        pnlProfile.add(filler3);
        lblContact.setText("Contact");
        lblContact.setFont(Theme.font(java.awt.Font.BOLD, 14f));
        lblContact.setForeground(new java.awt.Color(236, 238, 243));
        lblContact.setAlignmentX(0.5f);
        pnlProfile.add(lblContact);
        pnlProfile.add(filler4);
        lblPhoneCaption.setText("Phone");
        lblPhoneCaption.setFont(Theme.font(java.awt.Font.PLAIN, 12.5f));
        lblPhoneCaption.setForeground(new java.awt.Color(139, 144, 160));
        lblPhoneCaption.setAlignmentX(0.5f);
        pnlProfile.add(lblPhoneCaption);
        lblPhone.setText("Phone number");
        lblPhone.setFont(Theme.font(java.awt.Font.PLAIN, 13f));
        lblPhone.setForeground(new java.awt.Color(236, 238, 243));
        lblPhone.setAlignmentX(0.5f);
        pnlProfile.add(lblPhone);
        pnlProfile.add(filler5);
        lblStatusCaption.setText("Status");
        lblStatusCaption.setFont(Theme.font(java.awt.Font.PLAIN, 12.5f));
        lblStatusCaption.setForeground(new java.awt.Color(139, 144, 160));
        lblStatusCaption.setAlignmentX(0.5f);
        pnlProfile.add(lblStatusCaption);
        lblStatus.setText("Status");
        lblStatus.setFont(Theme.font(java.awt.Font.BOLD, 13f));
        lblStatus.setForeground(new java.awt.Color(236, 238, 243));
        lblStatus.setAlignmentX(0.5f);
        pnlProfile.add(lblStatus);
        pnlProfile.add(filler6);
        pnlRoot.add(pnlProfile, java.awt.BorderLayout.WEST);
        pnlRight.setOpaque(false);
        pnlRight.setLayout(new java.awt.GridBagLayout());
        pnlActivity.setLayout(new java.awt.BorderLayout(0, 6));
        lblActivity.setText("Training activity  (sessions per day, last 12 days)");
        lblActivity.setFont(Theme.font(java.awt.Font.BOLD, 14f));
        lblActivity.setForeground(new java.awt.Color(236, 238, 243));
        pnlActivity.add(lblActivity, java.awt.BorderLayout.NORTH);
        lineActivity.setPreferredSize(new java.awt.Dimension(520, 170));
        pnlActivity.add(lineActivity, java.awt.BorderLayout.CENTER);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 0.45;
        pnlRight.add(pnlActivity, gridBagConstraints);
        pnlCalendar.setPreferredSize(new java.awt.Dimension(300, 270));
        pnlCalendar.setLayout(new java.awt.BorderLayout());
        pnlCalendar.add(calendar, java.awt.BorderLayout.CENTER);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 14);
        gridBagConstraints.weightx = 0.45;
        gridBagConstraints.weighty = 0.55;
        pnlRight.add(pnlCalendar, gridBagConstraints);
        pnlSchedule.setLayout(new java.awt.BorderLayout(0, 6));
        lblSchedule.setText("Trainer's schedule");
        lblSchedule.setFont(Theme.font(java.awt.Font.BOLD, 14f));
        lblSchedule.setForeground(new java.awt.Color(236, 238, 243));
        pnlSchedule.add(lblSchedule, java.awt.BorderLayout.NORTH);
        tblSchedule.setRowHeight(34);
        scrSchedule.setViewportView(tblSchedule);
        pnlSchedule.add(scrSchedule, java.awt.BorderLayout.CENTER);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 0.55;
        gridBagConstraints.weighty = 0.55;
        pnlRight.add(pnlSchedule, gridBagConstraints);
        pnlRoot.add(pnlRight, java.awt.BorderLayout.CENTER);
        pnlFoot.setOpaque(false);
        pnlFoot.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 0, 0));
        btnClose.setText("Close");
        btnClose.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCloseActionPerformed(evt);
            }
        });
        pnlFoot.add(btnClose);
        pnlRoot.add(pnlFoot, java.awt.BorderLayout.SOUTH);
        getContentPane().add(pnlRoot, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCloseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCloseActionPerformed
        dispose();
    }//GEN-LAST:event_btnCloseActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnClose;
    private ui.MonthView calendar;
    private javax.swing.JPanel cardStatFee;
    private javax.swing.JPanel cardStatMembers;
    private javax.swing.JPanel cardStatSessions;
    private javax.swing.Box.Filler filler1;
    private javax.swing.Box.Filler filler2;
    private javax.swing.Box.Filler filler3;
    private javax.swing.Box.Filler filler4;
    private javax.swing.Box.Filler filler5;
    private javax.swing.Box.Filler filler6;
    private javax.swing.JLabel lblActivity;
    private javax.swing.JLabel lblCapFee;
    private javax.swing.JLabel lblCapMembers;
    private javax.swing.JLabel lblCapSessions;
    private javax.swing.JLabel lblContact;
    private javax.swing.JLabel lblField;
    private javax.swing.JLabel lblName;
    private javax.swing.JLabel lblPhone;
    private javax.swing.JLabel lblPhoneCaption;
    private javax.swing.JLabel lblSchedule;
    private javax.swing.JLabel lblStatFee;
    private javax.swing.JLabel lblStatMembers;
    private javax.swing.JLabel lblStatSessions;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblStatusCaption;
    private ui.Charts.Line lineActivity;
    private javax.swing.JPanel pnlActivity;
    private javax.swing.JPanel pnlAvatar;
    private javax.swing.JPanel pnlCalendar;
    private javax.swing.JPanel pnlFoot;
    private javax.swing.JPanel pnlProfile;
    private javax.swing.JPanel pnlRight;
    private javax.swing.JPanel pnlRoot;
    private javax.swing.JPanel pnlSchedule;
    private javax.swing.JPanel pnlStats;
    private javax.swing.JScrollPane scrSchedule;
    private javax.swing.JTable tblSchedule;
    // End of variables declaration//GEN-END:variables
}
