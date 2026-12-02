package gui;

import database.AppUser;
import database.Db;
import database.Util;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JLabel;
import ui.Charts;
import ui.DataTable;
import ui.Theme;
import ui.Widgets;
import database.MySQL;
import database.Util;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;


public class Main extends javax.swing.JPanel {

    private static final int MEMBER_GOAL = 100;

    private final Dashboard nav;

    public Main(Dashboard nav) {
        this.nav = nav;
        initComponents();
        
         GreenOptionPane.apply();

        double total = 0, active = 0, newThis = 0, trainers = 0, today = 0, revenue = 0;
        String[] monthLabels = new String[6];
        java.util.Arrays.fill(monthLabels, "");
        double[] monthRevenue = new double[6], monthMembers = new double[6];
        List<String> typeNames = new ArrayList<>();
        List<Double> typeCounts = new ArrayList<>();
        String dbError = null;

        try (Connection con = MySQL.getConnection()) {

            // 1. Total Members
            String sql1 = "SELECT COUNT(*) FROM member";

            try (PreparedStatement pst = con.prepareStatement(sql1); ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {
                    total = rs.getDouble(1);
                }
            }

            // 2. Active Members
            String sql2 = "SELECT COUNT(*) FROM member m "
                    + "JOIN member_active_status s "
                    + "ON s.member_active_status_id = "
                    + "m.member_active_member_active_id "
                    + "WHERE s.status = 'Active'";

            try (PreparedStatement pst = con.prepareStatement(sql2); ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {
                    active = rs.getDouble(1);
                }
            }

            // 3. New Members This Month
            String sql3 = "SELECT COUNT(*) FROM member "
                    + "WHERE join_date >= DATE_FORMAT(CURDATE(), '%Y-%m-01')";

            try (PreparedStatement pst = con.prepareStatement(sql3); ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {
                    newThis = rs.getDouble(1);
                }
            }

            // 4. Active Trainers
            String sql4 = "SELECT COUNT(*) FROM trainer t "
                    + "JOIN trainer_active_status s "
                    + "ON s.trainer_active_status_id = "
                    + "t.trainer_active_status_trainer_active_status_id "
                    + "WHERE s.status = 'Active'";

            try (PreparedStatement pst = con.prepareStatement(sql4); ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {
                    trainers = rs.getDouble(1);
                }
            }

            // 5. Today's Sessions
            String sql5 = "SELECT COUNT(*) FROM session "
                    + "WHERE session_date = CURDATE()";

            try (PreparedStatement pst = con.prepareStatement(sql5); ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {
                    today = rs.getDouble(1);
                }
            }

            // 6. Monthly Revenue
            String sql6 = "SELECT COALESCE(SUM(total_amount), 0) "
                    + "FROM payment "
                    + "WHERE payment_date >= DATE_FORMAT(CURDATE(), '%Y-%m-01')";

            try (PreparedStatement pst = con.prepareStatement(sql6); ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {
                    revenue = rs.getDouble(1);
                }
            }

            // 7. Last 6 Months Data
            YearMonth ym = YearMonth.now().minusMonths(5);

            for (int i = 0; i < 6; i++, ym = ym.plusMonths(1)) {

                monthLabels[i] = ym.getMonth().getDisplayName(
                        TextStyle.SHORT, Locale.ENGLISH);

                // Monthly Revenue
                String sql7 = "SELECT COALESCE(SUM(total_amount), 0) "
                        + "FROM payment WHERE payment_date BETWEEN ? AND ?";

                try (PreparedStatement pst = con.prepareStatement(sql7)) {

                    pst.setDate(1, java.sql.Date.valueOf(ym.atDay(1)));
                    pst.setDate(2, java.sql.Date.valueOf(ym.atEndOfMonth()));

                    try (ResultSet rs = pst.executeQuery()) {

                        if (rs.next()) {
                            monthRevenue[i] = rs.getDouble(1);
                        }
                    }
                }

                // Monthly Members
                String sql8 = "SELECT COUNT(*) FROM member "
                        + "WHERE join_date <= ?";

                try (PreparedStatement pst = con.prepareStatement(sql8)) {

                    pst.setDate(1, java.sql.Date.valueOf(ym.atEndOfMonth()));

                    try (ResultSet rs = pst.executeQuery()) {

                        if (rs.next()) {
                            monthMembers[i] = rs.getDouble(1);
                        }
                    }
                }
            }

            // 8. Membership Type Statistics
            String sql9 = "SELECT t.type, COUNT(m.member_id) "
                    + "FROM membership_type t "
                    + "LEFT JOIN member m "
                    + "ON m.membership_type_membership_type_id = t.membership_type_id "
                    + "GROUP BY t.membership_type_id, t.type "
                    + "ORDER BY t.membership_type_id";

            try (PreparedStatement pst = con.prepareStatement(sql9); ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    typeNames.add(rs.getString(1));
                    typeCounts.add(rs.getDouble(2));

                }
            }

            // 9. Upcoming Sessions
            String sql10 = "SELECT s.session_date AS Date, "
                    + "m.name AS Member, "
                    + "t.trainer_name AS Trainer, "
                    + "st.type AS Type "
                    + "FROM session s "
                    + "JOIN member m "
                    + "ON m.member_id = s.member_member_id "
                    + "JOIN trainer t "
                    + "ON t.trainer_id = s.trainer_trainer_id "
                    + "JOIN session_type st "
                    + "ON st.session_type_id = s.session_type_session_type_id "
                    + "WHERE s.session_date >= CURDATE() "
                    + "ORDER BY s.session_date, s.session_id "
                    + "LIMIT 6";

            try (PreparedStatement pst = con.prepareStatement(sql10); ResultSet rs = pst.executeQuery()) {

                DataTable.load(tblSessions, rs);
            }

        } catch (SQLException e) {

            dbError = Util.friendly(e);

        }

        // banner
        int todaySessions = (int) today;
        lblDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.ENGLISH)));
        lblHi.setText("Welcome back, " + firstName(AppUser.name));
        lblBig.setText("<html>" + (todaySessions == 0 ? "No sessions booked today." : todaySessions + " session" + (todaySessions > 1 ? "s" : "") + " on the floor today.")
                + "<br>Ready to power up GreenLeaf?</html>");

        // gauge, stat cards, charts
        gaugeTarget.setData(active * 100.0 / MEMBER_GOAL, (int) active + " of " + MEMBER_GOAL + " active members");
        lblMembersValue.setText(String.valueOf((int) total));
        lblMembersSub.setText("+" + (int) newThis + " joined this month");
        lblTrainersValue.setText(String.valueOf((int) trainers));
        lblSessionsValue.setText(String.valueOf((int) today));
        lblSessionsSub.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.ENGLISH)));
        lblRevenueValue.setText(Util.money(revenue));
        barRevenue.setData(monthLabels, monthRevenue, "");
        lineGrowth.setData(monthLabels, monthMembers);
        double[] counts = new double[typeCounts.size()];
        for (int i = 0; i < counts.length; i++) {
            counts[i] = typeCounts.get(i);
        }
        donutMix.setData(typeNames.toArray(new String[0]), counts);

        if (dbError != null) {
            JLabel err = Widgets.label("<html>" + dbError.replace("\n", "<br>") + "</html>", 13f, true, Theme.RED);
            add(err, java.awt.BorderLayout.NORTH);
        }
    }

    private static String firstName(String n) {
        if (n == null || n.isEmpty()) {
            return "";
        }
        int i = n.indexOf(' ');
        return i > 0 ? n.substring(0, i) : n;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        scrPage = Widgets.pageScroll(null);
        pnlContent = new javax.swing.JPanel();
        pnlBanner = new ui.Painters.Banner();
        lblDate = new javax.swing.JLabel();
        lblHi = new javax.swing.JLabel();
        lblBig = new javax.swing.JLabel();
        btnNewMember = new Widgets.Btn("+  New Member", Widgets.Kind.PRIMARY);
        btnBookSession = new Widgets.Btn("Book Session", Widgets.Kind.GHOST);
        btnRecordPayment = new Widgets.Btn("Record Payment", Widgets.Kind.GHOST);
        cardGauge = new Widgets.Card();
        lblGaugeTitle = new javax.swing.JLabel();
        gaugeTarget = new ui.Charts.Gauge();
        cardStatMembers = new Widgets.Card();
        lblMembersTitle = new javax.swing.JLabel();
        fillerMembersA = new javax.swing.Box.Filler(new java.awt.Dimension(0, 6), new java.awt.Dimension(0, 6), new java.awt.Dimension(32767, 6));
        lblMembersValue = new javax.swing.JLabel();
        fillerMembersB = new javax.swing.Box.Filler(new java.awt.Dimension(0, 6), new java.awt.Dimension(0, 6), new java.awt.Dimension(32767, 6));
        lblMembersSub = new javax.swing.JLabel();
        cardStatTrainers = new Widgets.Card();
        lblTrainersTitle = new javax.swing.JLabel();
        fillerTrainersA = new javax.swing.Box.Filler(new java.awt.Dimension(0, 6), new java.awt.Dimension(0, 6), new java.awt.Dimension(32767, 6));
        lblTrainersValue = new javax.swing.JLabel();
        fillerTrainersB = new javax.swing.Box.Filler(new java.awt.Dimension(0, 6), new java.awt.Dimension(0, 6), new java.awt.Dimension(32767, 6));
        lblTrainersSub = new javax.swing.JLabel();
        cardStatSessions = new Widgets.Card();
        lblSessionsTitle = new javax.swing.JLabel();
        fillerSessionsA = new javax.swing.Box.Filler(new java.awt.Dimension(0, 6), new java.awt.Dimension(0, 6), new java.awt.Dimension(32767, 6));
        lblSessionsValue = new javax.swing.JLabel();
        fillerSessionsB = new javax.swing.Box.Filler(new java.awt.Dimension(0, 6), new java.awt.Dimension(0, 6), new java.awt.Dimension(32767, 6));
        lblSessionsSub = new javax.swing.JLabel();
        cardStatRevenue = new Widgets.Card();
        lblRevenueTitle = new javax.swing.JLabel();
        fillerRevenueA = new javax.swing.Box.Filler(new java.awt.Dimension(0, 6), new java.awt.Dimension(0, 6), new java.awt.Dimension(32767, 6));
        lblRevenueValue = new javax.swing.JLabel();
        fillerRevenueB = new javax.swing.Box.Filler(new java.awt.Dimension(0, 6), new java.awt.Dimension(0, 6), new java.awt.Dimension(32767, 6));
        lblRevenueSub = new javax.swing.JLabel();
        cardRevenue = new Widgets.Card();
        lblChartRevenue = new javax.swing.JLabel();
        barRevenue = new ui.Charts.Bar();
        cardGrowth = new Widgets.Card();
        lblChartGrowth = new javax.swing.JLabel();
        lineGrowth = new ui.Charts.Line();
        cardSessions = new Widgets.Card();
        lblChartSessions = new javax.swing.JLabel();
        scrSessions = Widgets.scroll(null);
        tblSessions = DataTable.create();
        cardMix = new Widgets.Card();
        lblChartMix = new javax.swing.JLabel();
        donutMix = new ui.Charts.Donut();

        setBackground(new java.awt.Color(26, 28, 35));
        setLayout(new java.awt.BorderLayout());

        pnlContent.setBackground(new java.awt.Color(26, 28, 35));
        pnlContent.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 4, 14, 8));
        pnlContent.setLayout(new java.awt.GridBagLayout());

        pnlBanner.setLayout(null);

        lblDate.setText("November 15, 2026");
        lblDate.setFont(Theme.font(java.awt.Font.PLAIN, 12.5f));
        lblDate.setForeground(new java.awt.Color(139, 144, 160));
        pnlBanner.add(lblDate);
        lblDate.setBounds(24, 18, 300, 20);

        lblHi.setText("Welcome back");
        lblHi.setFont(Theme.font(java.awt.Font.BOLD, 15f));
        lblHi.setForeground(new java.awt.Color(236, 238, 243));
        pnlBanner.add(lblHi);
        lblHi.setBounds(24, 40, 400, 24);

        lblBig.setText("<html>Ready to power up GreenLeaf?</html>");
        lblBig.setFont(Theme.font(java.awt.Font.BOLD, 24f));
        lblBig.setForeground(new java.awt.Color(236, 238, 243));
        pnlBanner.add(lblBig);
        lblBig.setBounds(24, 70, 560, 70);

        btnNewMember.setText("+  New Member");
        btnNewMember.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNewMemberActionPerformed(evt);
            }
        });
        pnlBanner.add(btnNewMember);
        btnNewMember.setBounds(24, 146, 140, 36);

        btnBookSession.setText("Book Session");
        btnBookSession.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBookSessionActionPerformed(evt);
            }
        });
        pnlBanner.add(btnBookSession);
        btnBookSession.setBounds(174, 146, 140, 36);

        btnRecordPayment.setText("Record Payment");
        btnRecordPayment.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRecordPaymentActionPerformed(evt);
            }
        });
        pnlBanner.add(btnRecordPayment);
        btnRecordPayment.setBounds(324, 146, 150, 36);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 14);
        pnlContent.add(pnlBanner, gridBagConstraints);

        cardGauge.setLayout(new java.awt.BorderLayout());

        lblGaugeTitle.setText("Membership Target");
        lblGaugeTitle.setFont(Theme.font(java.awt.Font.BOLD, 14f));
        lblGaugeTitle.setForeground(new java.awt.Color(236, 238, 243));
        cardGauge.add(lblGaugeTitle, java.awt.BorderLayout.NORTH);
        cardGauge.add(gaugeTarget, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlContent.add(cardGauge, gridBagConstraints);

        cardStatMembers.setLayout(new javax.swing.BoxLayout(cardStatMembers, javax.swing.BoxLayout.Y_AXIS));

        lblMembersTitle.setText("Total Members");
        lblMembersTitle.setFont(Theme.font(java.awt.Font.PLAIN, 13f));
        lblMembersTitle.setForeground(new java.awt.Color(139, 144, 160));
        cardStatMembers.add(lblMembersTitle);
        cardStatMembers.add(fillerMembersA);

        lblMembersValue.setText("0");
        lblMembersValue.setFont(Theme.font(java.awt.Font.BOLD, 26f));
        lblMembersValue.setForeground(new java.awt.Color(236, 238, 243));
        cardStatMembers.add(lblMembersValue);
        cardStatMembers.add(fillerMembersB);

        lblMembersSub.setText("+0 joined this month");
        lblMembersSub.setFont(Theme.font(java.awt.Font.BOLD, 12f));
        lblMembersSub.setForeground(new java.awt.Color(255, 106, 19));
        cardStatMembers.add(lblMembersSub);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 14);
        pnlContent.add(cardStatMembers, gridBagConstraints);

        cardStatTrainers.setLayout(new javax.swing.BoxLayout(cardStatTrainers, javax.swing.BoxLayout.Y_AXIS));

        lblTrainersTitle.setText("Active Trainers");
        lblTrainersTitle.setFont(Theme.font(java.awt.Font.PLAIN, 13f));
        lblTrainersTitle.setForeground(new java.awt.Color(139, 144, 160));
        cardStatTrainers.add(lblTrainersTitle);
        cardStatTrainers.add(fillerTrainersA);

        lblTrainersValue.setText("0");
        lblTrainersValue.setFont(Theme.font(java.awt.Font.BOLD, 26f));
        lblTrainersValue.setForeground(new java.awt.Color(236, 238, 243));
        cardStatTrainers.add(lblTrainersValue);
        cardStatTrainers.add(fillerTrainersB);

        lblTrainersSub.setText("ready to train");
        lblTrainersSub.setFont(Theme.font(java.awt.Font.BOLD, 12f));
        lblTrainersSub.setForeground(new java.awt.Color(61, 214, 140));
        cardStatTrainers.add(lblTrainersSub);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 14);
        pnlContent.add(cardStatTrainers, gridBagConstraints);

        cardStatSessions.setLayout(new javax.swing.BoxLayout(cardStatSessions, javax.swing.BoxLayout.Y_AXIS));

        lblSessionsTitle.setText("Today's Sessions");
        lblSessionsTitle.setFont(Theme.font(java.awt.Font.PLAIN, 13f));
        lblSessionsTitle.setForeground(new java.awt.Color(139, 144, 160));
        cardStatSessions.add(lblSessionsTitle);
        cardStatSessions.add(fillerSessionsA);

        lblSessionsValue.setText("0");
        lblSessionsValue.setFont(Theme.font(java.awt.Font.BOLD, 26f));
        lblSessionsValue.setForeground(new java.awt.Color(236, 238, 243));
        cardStatSessions.add(lblSessionsValue);
        cardStatSessions.add(fillerSessionsB);

        lblSessionsSub.setText("date");
        lblSessionsSub.setFont(Theme.font(java.awt.Font.BOLD, 12f));
        lblSessionsSub.setForeground(new java.awt.Color(59, 130, 246));
        cardStatSessions.add(lblSessionsSub);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 14);
        pnlContent.add(cardStatSessions, gridBagConstraints);

        cardStatRevenue.setLayout(new javax.swing.BoxLayout(cardStatRevenue, javax.swing.BoxLayout.Y_AXIS));

        lblRevenueTitle.setText("Revenue (month)");
        lblRevenueTitle.setFont(Theme.font(java.awt.Font.PLAIN, 13f));
        lblRevenueTitle.setForeground(new java.awt.Color(139, 144, 160));
        cardStatRevenue.add(lblRevenueTitle);
        cardStatRevenue.add(fillerRevenueA);

        lblRevenueValue.setText("0");
        lblRevenueValue.setFont(Theme.font(java.awt.Font.BOLD, 26f));
        lblRevenueValue.setForeground(new java.awt.Color(236, 238, 243));
        cardStatRevenue.add(lblRevenueValue);
        cardStatRevenue.add(fillerRevenueB);

        lblRevenueSub.setText("member payments");
        lblRevenueSub.setFont(Theme.font(java.awt.Font.BOLD, 12f));
        lblRevenueSub.setForeground(new java.awt.Color(245, 185, 59));
        cardStatRevenue.add(lblRevenueSub);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlContent.add(cardStatRevenue, gridBagConstraints);

        cardRevenue.setLayout(new java.awt.BorderLayout(0, 8));

        lblChartRevenue.setText("Revenue - last 6 months");
        lblChartRevenue.setFont(Theme.font(java.awt.Font.BOLD, 14f));
        lblChartRevenue.setForeground(new java.awt.Color(236, 238, 243));
        cardRevenue.add(lblChartRevenue, java.awt.BorderLayout.NORTH);
        cardRevenue.add(barRevenue, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 14);
        pnlContent.add(cardRevenue, gridBagConstraints);

        cardGrowth.setLayout(new java.awt.BorderLayout(0, 8));

        lblChartGrowth.setText("Member growth");
        lblChartGrowth.setFont(Theme.font(java.awt.Font.BOLD, 14f));
        lblChartGrowth.setForeground(new java.awt.Color(236, 238, 243));
        cardGrowth.add(lblChartGrowth, java.awt.BorderLayout.NORTH);
        cardGrowth.add(lineGrowth, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlContent.add(cardGrowth, gridBagConstraints);

        cardSessions.setLayout(new java.awt.BorderLayout(0, 8));

        lblChartSessions.setText("Upcoming sessions");
        lblChartSessions.setFont(Theme.font(java.awt.Font.BOLD, 14f));
        lblChartSessions.setForeground(new java.awt.Color(236, 238, 243));
        cardSessions.add(lblChartSessions, java.awt.BorderLayout.NORTH);

        tblSessions.setRowHeight(36);
        scrSessions.setViewportView(tblSessions);

        cardSessions.add(scrSessions, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 14);
        pnlContent.add(cardSessions, gridBagConstraints);

        cardMix.setLayout(new java.awt.BorderLayout(0, 8));

        lblChartMix.setText("Membership types");
        lblChartMix.setFont(Theme.font(java.awt.Font.BOLD, 14f));
        lblChartMix.setForeground(new java.awt.Color(236, 238, 243));
        cardMix.add(lblChartMix, java.awt.BorderLayout.NORTH);
        cardMix.add(donutMix, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlContent.add(cardMix, gridBagConstraints);

        scrPage.setViewportView(pnlContent);

        add(scrPage, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnNewMemberActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNewMemberActionPerformed
        nav.show("members");
    }//GEN-LAST:event_btnNewMemberActionPerformed

    private void btnBookSessionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBookSessionActionPerformed
        nav.show("sessions");
    }//GEN-LAST:event_btnBookSessionActionPerformed

    private void btnRecordPaymentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRecordPaymentActionPerformed
        nav.show("payments");
    }//GEN-LAST:event_btnRecordPaymentActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private ui.Charts.Bar barRevenue;
    private javax.swing.JButton btnBookSession;
    private javax.swing.JButton btnNewMember;
    private javax.swing.JButton btnRecordPayment;
    private javax.swing.JPanel cardGauge;
    private javax.swing.JPanel cardGrowth;
    private javax.swing.JPanel cardMix;
    private javax.swing.JPanel cardRevenue;
    private javax.swing.JPanel cardSessions;
    private javax.swing.JPanel cardStatMembers;
    private javax.swing.JPanel cardStatRevenue;
    private javax.swing.JPanel cardStatSessions;
    private javax.swing.JPanel cardStatTrainers;
    private ui.Charts.Donut donutMix;
    private javax.swing.Box.Filler fillerMembersA;
    private javax.swing.Box.Filler fillerMembersB;
    private javax.swing.Box.Filler fillerRevenueA;
    private javax.swing.Box.Filler fillerRevenueB;
    private javax.swing.Box.Filler fillerSessionsA;
    private javax.swing.Box.Filler fillerSessionsB;
    private javax.swing.Box.Filler fillerTrainersA;
    private javax.swing.Box.Filler fillerTrainersB;
    private ui.Charts.Gauge gaugeTarget;
    private javax.swing.JLabel lblBig;
    private javax.swing.JLabel lblChartGrowth;
    private javax.swing.JLabel lblChartMix;
    private javax.swing.JLabel lblChartRevenue;
    private javax.swing.JLabel lblChartSessions;
    private javax.swing.JLabel lblDate;
    private javax.swing.JLabel lblGaugeTitle;
    private javax.swing.JLabel lblHi;
    private javax.swing.JLabel lblMembersSub;
    private javax.swing.JLabel lblMembersTitle;
    private javax.swing.JLabel lblMembersValue;
    private javax.swing.JLabel lblRevenueSub;
    private javax.swing.JLabel lblRevenueTitle;
    private javax.swing.JLabel lblRevenueValue;
    private javax.swing.JLabel lblSessionsSub;
    private javax.swing.JLabel lblSessionsTitle;
    private javax.swing.JLabel lblSessionsValue;
    private javax.swing.JLabel lblTrainersSub;
    private javax.swing.JLabel lblTrainersTitle;
    private javax.swing.JLabel lblTrainersValue;
    private ui.Charts.Line lineGrowth;
    private javax.swing.JPanel pnlBanner;
    private javax.swing.JPanel pnlContent;
    private javax.swing.JScrollPane scrPage;
    private javax.swing.JScrollPane scrSessions;
    private javax.swing.JTable tblSessions;
    // End of variables declaration//GEN-END:variables
}
