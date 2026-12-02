
package ui;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

public final class Painters {

    private Painters() { }

    // Login background image
    private static final String PHOTO = "/images/login-bg2.jpeg";

    private static BufferedImage image(String path) {
        try {
            java.net.URL url = Painters.class.getResource(path);

            if (url == null) {
                System.err.println("Image not found: " + path);
                return null;
            }

            return ImageIO.read(url);

        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    /** Scales + centre-crops a picture so it exactly fills w x h. */
    public static BufferedImage cover(BufferedImage src, int w, int h) {

        w = Math.max(1, w);
        h = Math.max(1, h);

        double s = Math.max(
                (double) w / src.getWidth(),
                (double) h / src.getHeight()
        );

        int dw = Math.max(w, (int) Math.ceil(src.getWidth() * s));
        int dh = Math.max(h, (int) Math.ceil(src.getHeight() * s));

        Image scaled = src.getScaledInstance(
                dw, dh, Image.SCALE_SMOOTH
        );

        BufferedImage out = new BufferedImage(
                w, h, BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g = out.createGraphics();

        g.drawImage(
                scaled,
                (w - dw) / 2,
                (h - dh) / 2,
                null
        );

        g.dispose();

        return out;
    }

    /** Login Brand panel with full-size background image. */
    public static class Brand extends JPanel {

        public Brand() {
            super(null);
            setBorder(null);
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics g0) {

            super.paintComponent(g0);

            Graphics2D g = (Graphics2D) g0.create();

            Widgets.aa(g);

            int w = getWidth();
            int h = getHeight();

            BufferedImage img = image(PHOTO);

            if (img == null) {

                // Fallback Green gradient
                g.setPaint(new GradientPaint(
                        0, 0,
                        new Color(0x2FA66A),
                        w, h,
                        new Color(0x1B6B45)
                ));

                g.fillRect(0, 0, w, h);

            } else {

                // Image automatically fits the entire panel
                double scale = Math.max(
                        (double) w / img.getWidth(),
                        (double) h / img.getHeight()
                );

                int cropW = (int) (w / scale);
                int cropH = (int) (h / scale);

                int sx = (img.getWidth() - cropW) / 2;
                int sy = (img.getHeight() - cropH) / 2;

                g.setRenderingHint(
                        RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BICUBIC
                );

                g.setRenderingHint(
                        RenderingHints.KEY_RENDERING,
                        RenderingHints.VALUE_RENDER_QUALITY
                );

                g.drawImage(
                        img,
                        0, 0, w, h,
                        sx, sy,
                        sx + cropW,
                        sy + cropH,
                        null
                );

                // Light green tint
                g.setColor(new Color(10, 60, 30, 18));

                g.fillRect(0, 0, w, h);
            }

            // Bottom dark fade
            g.setPaint(new GradientPaint(
                    0, h * 0.62f,
                    new Color(8, 30, 20, 0),
                    0, h * 0.92f,
                    new Color(8, 30, 20, 150)
            ));

            g.fillRect(
                    0,
                    (int) (h * 0.62f),
                    w,
                    h - (int) (h * 0.62f)
            );

            // No green border

            g.dispose();
        }
    }

    /** Welcome banner of the home dashboard. */
    public static class Banner extends JPanel {

        public Banner() {
            super(null);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g0) {

            Graphics2D g = (Graphics2D) g0.create();

            Widgets.aa(g);

            g.setPaint(new GradientPaint(
                    0, 0,
                    Theme.CARD,
                    getWidth(), getHeight(),
                    new Color(0x3A2415)
            ));

            g.fillRoundRect(
                    0, 0,
                    getWidth(), getHeight(),
                    16, 16
            );

            g.setColor(Theme.alpha(Theme.GREEN, 40));

            g.fillOval(
                    getWidth() - 260,
                    -60,
                    320, 320
            );

            g.setColor(Theme.alpha(Theme.GREEN, 70));

            g.fillOval(
                    getWidth() - 150,
                    70,
                    190, 190
            );

            g.dispose();
        }
    }

    /** Round avatar with the first letter of the logged-in user. */
    public static class Avatar extends JPanel {

        private String ini = "?";

        private BufferedImage photo, cache;

        public Avatar() {
            setOpaque(false);
        }

        public void setImage(byte[] data) {

            photo = database.ImageStore.decode(data);

            cache = null;

            repaint();
        }

        public void setInitial(String name) {

            ini = (name == null || name.isEmpty())
                    ? "?"
                    : name.substring(0, 1).toUpperCase();

            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {

            Graphics2D g = (Graphics2D) g0.create();

            Widgets.aa(g);

            if (photo != null) {

                if (cache == null
                        || cache.getWidth() != getWidth()
                        || cache.getHeight() != getHeight()) {

                    cache = cover(
                            photo,
                            getWidth(),
                            getHeight()
                    );
                }

                g.setPaint(new java.awt.TexturePaint(
                        cache,
                        new java.awt.Rectangle(
                                0, 0,
                                getWidth(),
                                getHeight()
                        )
                ));

                g.fillOval(
                        0, 0,
                        getWidth(),
                        getHeight()
                );

                g.dispose();

                return;
            }

            g.setColor(Theme.GREEN);

            g.fillOval(
                    0, 0,
                    getWidth(),
                    getHeight()
            );

            g.setColor(Color.WHITE);

            g.setFont(Theme.font(Font.BOLD, 15f));

            FontMetrics fm = g.getFontMetrics();

            g.drawString(
                    ini,
                    (getWidth() - fm.stringWidth(ini)) / 2,
                    getHeight() / 2 + fm.getAscent() / 2 - 2
            );

            g.dispose();
        }
    }

    /** Big gradient avatar with trainer initials. */
    public static class CoachAvatar extends JPanel {

        private String initials = "";

        private BufferedImage photo, cache;

        public CoachAvatar() {
            setOpaque(false);
        }

        public void setImage(byte[] data) {

            photo = database.ImageStore.decode(data);

            cache = null;

            repaint();
        }

        public void setInitials(String initials) {

            this.initials = initials == null ? "" : initials;

            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {

            Graphics2D g = (Graphics2D) g0.create();

            Widgets.aa(g);

            if (photo != null) {

                if (cache == null
                        || cache.getWidth() != getWidth()
                        || cache.getHeight() != getHeight()) {

                    cache = cover(
                            photo,
                            getWidth(),
                            getHeight()
                    );
                }

                g.setPaint(new java.awt.TexturePaint(
                        cache,
                        new java.awt.Rectangle(
                                0, 0,
                                getWidth(),
                                getHeight()
                        )
                ));

                g.fillOval(
                        0, 0,
                        getWidth(),
                        getHeight()
                );

                g.dispose();

                return;
            }

            g.setPaint(new GradientPaint(
                    0, 0,
                    Theme.GREEN,
                    getWidth(), getHeight(),
                    Theme.YELLOW
            ));

            g.fillOval(
                    0, 0,
                    getWidth(),
                    getHeight()
            );

            g.setColor(Color.WHITE);

            g.setFont(Theme.font(Font.BOLD, 30f));

            FontMetrics fm = g.getFontMetrics();

            g.drawString(
                    initials,
                    (getWidth() - fm.stringWidth(initials)) / 2,
                    getHeight() / 2 + fm.getAscent() / 2 - 3
            );

            g.dispose();
        }
    }
}
