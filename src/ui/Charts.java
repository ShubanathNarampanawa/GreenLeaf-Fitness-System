package ui;

import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;

/** Tiny self-painted charts (no external chart library needed). */
public final class Charts {

    private Charts() { }

    // ------------------------------------------------------------------ bar chart
    public static class Bar extends JComponent {
        private String[] labels = new String[0];
        private double[] values = new double[0];
        private String unit = "";

        public Bar() {
            setOpaque(false);
            setPreferredSize(new Dimension(300, 220));
        }

        public void setData(String[] l, double[] v, String unit) {
            labels = l;
            values = v;
            this.unit = unit;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Widgets.aa(g);

            int w = getWidth(), h = getHeight();
            int left = 52, bottom = 26, top = 10;

            double max = 1;
            for (double v : values) max = Math.max(max, v);
            max = niceMax(max);

            g.setFont(Theme.font(Font.PLAIN, 11f));
            FontMetrics fm = g.getFontMetrics();

            for (int i = 0; i <= 4; i++) {
                int y = top + (h - top - bottom) * i / 4;

                g.setColor(Theme.alpha(Theme.BORDER, 150));
                g.drawLine(left, y, w - 4, y);

                g.setColor(Theme.MUTED);
                String s = compact(max * (4 - i) / 4) + unit;
                g.drawString(s, left - 8 - fm.stringWidth(s), y + 4);
            }

            int n = Math.max(1, values.length);
            int slot = (w - left - 8) / n;
            int bw = Math.min(34, slot * 6 / 10);

            for (int i = 0; i < values.length; i++) {
                int bh = (int) ((h - top - bottom) * (values[i] / max));
                int x = left + slot * i + (slot - bw) / 2;
                int y = h - bottom - bh;

                g.setPaint(new GradientPaint(
                    0, y,
                    Theme.GREEN,
                    0, h - bottom,
                    Theme.alpha(Theme.GREEN_DARK, 120)
                ));

                g.fill(new RoundRectangle2D.Double(
                    x, y, bw, Math.max(bh, 3), 8, 8
                ));

                g.setColor(Theme.MUTED);
                g.drawString(
                    labels[i],
                    x + (bw - fm.stringWidth(labels[i])) / 2,
                    h - 8
                );
            }

            g.dispose();
        }
    }

    // ------------------------------------------------------------------ line chart
    public static class Line extends JComponent {
        private String[] labels = new String[0];
        private double[] values = new double[0];

        public Line() {
            setOpaque(false);
            setPreferredSize(new Dimension(300, 220));
        }

        public void setData(String[] l, double[] v) {
            labels = l;
            values = v;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Widgets.aa(g);

            int w = getWidth(), h = getHeight();
            int left = 40, bottom = 26, top = 10;

            double max = 4;
            for (double v : values) max = Math.max(max, v);
            max = niceMax(max);

            g.setFont(Theme.font(Font.PLAIN, 11f));
            FontMetrics fm = g.getFontMetrics();

            for (int i = 0; i <= 4; i++) {
                int y = top + (h - top - bottom) * i / 4;

                g.setColor(Theme.alpha(Theme.BORDER, 150));
                g.setStroke(new BasicStroke(
                    1f,
                    BasicStroke.CAP_BUTT,
                    BasicStroke.JOIN_MITER,
                    10f,
                    new float[]{4f, 4f},
                    0
                ));

                g.drawLine(left, y, w - 6, y);

                g.setColor(Theme.MUTED);
                String s = compact(max * (4 - i) / 4);
                g.drawString(s, left - 8 - fm.stringWidth(s), y + 4);
            }

            if (values.length < 2) {
                g.dispose();
                return;
            }

            double step = (w - left - 20) / (double) (values.length - 1);

            Path2D line = new Path2D.Double();
            Path2D area = new Path2D.Double();

            for (int i = 0; i < values.length; i++) {
                double x = left + 8 + step * i;
                double y = top + (h - top - bottom) * (1 - values[i] / max);

                if (i == 0) {
                    line.moveTo(x, y);
                    area.moveTo(x, h - bottom);
                    area.lineTo(x, y);
                } else {
                    line.lineTo(x, y);
                    area.lineTo(x, y);
                }

                g.setColor(Theme.MUTED);
                g.drawString(
                    labels[i],
                    (int) x - fm.stringWidth(labels[i]) / 2,
                    h - 8
                );
            }

            area.lineTo(
                left + 8 + step * (values.length - 1),
                h - bottom
            );
            area.closePath();

            g.setPaint(new GradientPaint(
                0, top,
                Theme.alpha(Theme.GREEN, 70),
                0, h - bottom,
                Theme.alpha(Theme.GREEN, 0)
            ));

            g.fill(area);

            g.setStroke(new BasicStroke(
                2.6f,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
            ));

            g.setColor(Theme.GREEN);
            g.draw(line);

            for (int i = 0; i < values.length; i++) {
                double x = left + 8 + step * i;
                double y = top + (h - top - bottom) * (1 - values[i] / max);

                g.setColor(Theme.CARD);
                g.fillOval((int) x - 5, (int) y - 5, 10, 10);

                g.setColor(Theme.GREEN);
                g.setStroke(new BasicStroke(2f));
                g.drawOval((int) x - 5, (int) y - 5, 10, 10);
            }

            g.dispose();
        }
    }

    // ------------------------------------------------------------------ donut chart
    public static class Donut extends JComponent {
        private String[] labels = new String[0];
        private double[] values = new double[0];

        // Basic = Green, Standard = Yellow, Premium = Orange
        private static final Color[] COLORS = {
            Theme.GREEN,
            Theme.YELLOW,
            Theme.ORANGE,
            Theme.BLUE,
            new Color(0xA78BFA)
        };

        public Donut() {
            setOpaque(false);
            setPreferredSize(new Dimension(300, 200));
        }

        public void setData(String[] l, double[] v) {
            labels = l;
            values = v;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Widgets.aa(g);

            double total = 0;
            for (double v : values) total += v;

            int w = getWidth(), h = getHeight();
            int size = Math.min(h - 8, w / 2);

            int x0 = 10;
            int y0 = (h - size) / 2;

            if (total <= 0) {
                g.setColor(Theme.BORDER);
                g.setStroke(new BasicStroke(size * 0.18f));

                g.drawOval(
                    x0 + size / 10,
                    y0 + size / 10,
                    size - size / 5,
                    size - size / 5
                );

            } else {
                double start = 90;
                float th = size * 0.2f;

                g.setStroke(new BasicStroke(
                    th,
                    BasicStroke.CAP_BUTT,
                    BasicStroke.JOIN_ROUND
                ));

                for (int i = 0; i < values.length; i++) {
                    double ext = -360.0 * values[i] / total;

                    g.setColor(COLORS[i % COLORS.length]);

                    g.draw(new Arc2D.Double(
                        x0 + th / 2,
                        y0 + th / 2,
                        size - th,
                        size - th,
                        start,
                        ext - (values.length > 1 ? 2 : 0),
                        Arc2D.OPEN
                    ));

                    start += ext;
                }
            }

            // Center total
            g.setColor(Theme.TEXT);
            g.setFont(Theme.font(Font.BOLD, 22f));

            String t = String.valueOf((int) total);
            FontMetrics fm = g.getFontMetrics();

            g.drawString(
                t,
                x0 + (size - fm.stringWidth(t)) / 2,
                y0 + size / 2 + 4
            );

            // Center caption
            g.setColor(Theme.MUTED);
            g.setFont(Theme.font(Font.PLAIN, 11f));

            fm = g.getFontMetrics();

            g.drawString(
                "members",
                x0 + (size - fm.stringWidth("members")) / 2,
                y0 + size / 2 + 20
            );

            // Legend
            int lx = x0 + size + 24;
            int ly = Math.max(20, h / 2 - labels.length * 14);

            for (int i = 0; i < labels.length; i++) {

                // Colored legend dot
                g.setColor(COLORS[i % COLORS.length]);

                g.fillOval(
                    lx,
                    ly + i * 28 - 8,
                    10,
                    10
                );

                // All membership names remain WHITE
                g.setColor(Theme.TEXT);
                g.setFont(Theme.font(Font.PLAIN, 13f));

                g.drawString(
                    labels[i] + "  -  " + (int) values[i],
                    lx + 18,
                    ly + i * 28 + 2
                );
            }

            g.dispose();
        }
    }

    // ------------------------------------------------------------------ gauge
    public static class Gauge extends JComponent {
        private double percent;
        private String caption = "";

        public Gauge() {
            setOpaque(false);
            setPreferredSize(new Dimension(260, 170));
        }

        public void setData(double percent, String caption) {
            this.percent = Math.max(0, Math.min(100, percent));
            this.caption = caption;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Widgets.aa(g);

            int w = getWidth(), h = getHeight();

            int size = Math.min(
                w - 20,
                (int) ((h - 24) * 1.7)
            );

            int x = (w - size) / 2;
            int y = 10;

            float th = 20f;

            g.setStroke(new BasicStroke(
                th,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
            ));

            g.setColor(Theme.CARD_ALT);

            g.draw(new Arc2D.Double(
                x + th / 2,
                y + th / 2,
                size - th,
                size - th,
                200,
                -220,
                Arc2D.OPEN
            ));

            g.setPaint(new GradientPaint(
                x, y,
                Theme.YELLOW,
                x + size, y,
                Theme.GREEN
            ));

            g.draw(new Arc2D.Double(
                x + th / 2,
                y + th / 2,
                size - th,
                size - th,
                200,
                -220 * percent / 100.0,
                Arc2D.OPEN
            ));

            g.setColor(Theme.TEXT);
            g.setFont(Theme.font(Font.BOLD, 26f));

            String t = String.format("%.1f%%", percent);
            FontMetrics fm = g.getFontMetrics();

            g.drawString(
                t,
                (w - fm.stringWidth(t)) / 2,
                y + size / 2 - 6
            );

            g.setColor(Theme.MUTED);
            g.setFont(Theme.font(Font.PLAIN, 12f));

            fm = g.getFontMetrics();

            g.drawString(
                caption,
                (w - fm.stringWidth(caption)) / 2,
                y + size / 2 + 14
            );

            g.dispose();
        }
    }

    // ------------------------------------------------------------------ helpers
    static double niceMax(double v) {
        double pow = Math.pow(10, Math.floor(Math.log10(v)));
        double f = v / pow;

        double n = f <= 1 ? 1
                 : f <= 2 ? 2
                 : f <= 5 ? 5
                 : 10;

        return n * pow;
    }

    static String compact(double v) {
        if (v >= 1_000_000) {
            return trim(v / 1_000_000) + "M";
        }

        if (v >= 1_000) {
            return trim(v / 1_000) + "k";
        }

        return trim(v);
    }

    private static String trim(double v) {
        return v == Math.floor(v)
            ? String.valueOf((long) v)
            : String.format("%.1f", v);
    }
}