package ui;

import database.ImageStore;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Round photo preview with "Choose photo" / "Remove" buttons, used in the Add / Edit forms. */
public class ImagePicker extends JPanel {

    private byte[] data;
    private BufferedImage img;
    private final JPanel preview;

    public ImagePicker() {
        super(new BorderLayout(16, 0));
        setOpaque(false);

        preview = new JPanel() {
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                Widgets.aa(g);
                int w = getWidth(), h = getHeight();
                if (img != null) {
                    BufferedImage c = Painters.cover(img, w, h);
                    g.setPaint(new TexturePaint(c, new Rectangle(0, 0, w, h)));
                    g.fillOval(0, 0, w, h);
                } else {
                    g.setColor(Theme.CARD_ALT);
                    g.fillOval(0, 0, w, h);
                    g.setColor(Theme.MUTED);
                    g.setFont(Theme.font(Font.PLAIN, 12f));
                    FontMetrics fm = g.getFontMetrics();
                    String t = "No photo";
                    g.drawString(t, (w - fm.stringWidth(t)) / 2, h / 2 + fm.getAscent() / 2 - 2);
                }
                g.setColor(Theme.BORDER);
                g.drawOval(0, 0, w - 1, h - 1);
                g.dispose();
            }
        };
        preview.setOpaque(false);
        preview.setPreferredSize(new Dimension(96, 96));

        Widgets.Btn choose = Widgets.ghost("Choose photo...");
        Widgets.Btn remove = Widgets.ghost("Remove");
        choose.addActionListener(e -> choose());
        remove.addActionListener(e -> setBytes(null));

        JPanel btns = Widgets.transparent(new GridLayout(2, 1, 0, 8));
        btns.add(choose);
        btns.add(remove);
        JPanel wrap = Widgets.transparent(new GridBagLayout());
        wrap.add(btns);

        add(preview, BorderLayout.WEST);
        add(wrap, BorderLayout.CENTER);
    }

    private void choose() {
        JFileChooser fc = new JFileChooser();
        gui.GreenOptionPane.style(fc);
        fc.setDialogTitle("Choose a photo");
        fc.setFileFilter(new FileNameExtensionFilter("Pictures (jpg, png, gif, bmp)", "jpg", "jpeg", "png", "gif", "bmp"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        try {
            setBytes(ImageStore.fromFile(f));
        } catch (Exception ex) {
            gui.GreenOptionPane.apply();
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Photo", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** null = no photo. */
    public void setBytes(byte[] b) {
        data = (b == null || b.length == 0) ? null : b;
        img = ImageStore.decode(data);
        if (img == null) data = null;
        preview.repaint();
    }

    public byte[] getBytes() { return data; }
}
