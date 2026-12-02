package gui;

import javax.swing.*;
import javax.swing.plaf.ColorUIResource;
import java.awt.*;

public class GreenOptionPane {

    private static final Color GREEN = new Color(46, 125, 50);
    private static final Color WHITE = Color.WHITE;

    public static void apply() {

        UIManager.put("OptionPane.buttonBackground",
                new ColorUIResource(GREEN));

        UIManager.put("OptionPane.buttonForeground",
                new ColorUIResource(WHITE));

        UIManager.put("Button.background",
                new ColorUIResource(GREEN));

        UIManager.put("Button.foreground",
                new ColorUIResource(WHITE));

        UIManager.put("Button.focus",
                new ColorUIResource(GREEN));

        UIManager.put("Button.select",
                new ColorUIResource(new Color(27, 94, 32)));

        // default (first) button of a dialog + hover/press states; the FlatLaf theme paints these orange otherwise
        Color dark = new Color(27, 94, 32), hover = new Color(56, 142, 60);
        UIManager.put("Button.default.background", new ColorUIResource(GREEN));
        UIManager.put("Button.default.foreground", new ColorUIResource(WHITE));
        UIManager.put("Button.default.focusedBackground", new ColorUIResource(GREEN));
        UIManager.put("Button.default.hoverBackground", new ColorUIResource(hover));
        UIManager.put("Button.default.pressedBackground", new ColorUIResource(dark));
        UIManager.put("Button.default.borderColor", new ColorUIResource(GREEN));
        UIManager.put("Button.default.focusColor", new ColorUIResource(GREEN));
        UIManager.put("Button.focusedBackground", new ColorUIResource(GREEN));
        UIManager.put("Button.hoverBackground", new ColorUIResource(hover));
        UIManager.put("Button.pressedBackground", new ColorUIResource(dark));
        UIManager.put("Button.borderColor", new ColorUIResource(GREEN));
        UIManager.put("Button.focusedBorderColor", new ColorUIResource(GREEN));

        UIManager.put("Button.font",
                new Font("Segoe UI", Font.BOLD, 13));
    }

    /** Makes the Open / Save / Cancel buttons of a file chooser green (call right after creating it). */
    public static void style(JFileChooser fc) {
        paint(fc);
    }

    private static void paint(Container c) {
        for (Component k : c.getComponents()) {
            if (k instanceof JButton) {
                JButton b = (JButton) k;
                String t = b.getText();
                if (t != null && !t.trim().isEmpty()) {
                    b.setBackground(GREEN);     // a plain (non-UIResource) colour also switches off the Metal gradient
                    b.setForeground(WHITE);
                    b.setOpaque(true);
                    b.setContentAreaFilled(true);
                    b.setFocusPainted(false);
                    b.setBorder(BorderFactory.createEmptyBorder(6, 18, 6, 18));
                }
            }
            if (k instanceof Container) paint((Container) k);
        }
    }
}
