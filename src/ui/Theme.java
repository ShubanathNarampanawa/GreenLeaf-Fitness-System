package ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;

/**
 * Colours, fonts and look-and-feel setup (FitFlow style: dark + orange).
 */
public final class Theme {

    public static final Color BG = new Color(0x1A1C23);
    public static final Color SIDEBAR = new Color(0x15171C);
    public static final Color CARD = new Color(0x23262F);
    public static final Color CARD_ALT = new Color(0x2B2E39);
    public static final Color BORDER = new Color(0x363A47);
    public static final Color TEXT = new Color(0xECEEF3);
    public static final Color MUTED = new Color(0x8B90A0);

    public static final Color GREEN = new Color(0x22C55E);
    public static final Color GREEN_DARK = new Color(0x15803D);

    public static final Color RED = new Color(0xF2555A);
    public static final Color YELLOW = new Color(0xF5B93B);
    public static final Color BLUE = new Color(0x3B82F6);
    
    public static final Color ORANGE = new Color(0xFF6A13);

    private static String family = "SansSerif";

    private Theme() {
    }

    public static Font font(int style, float size) {
        return new Font(family, style, 1).deriveFont(style, size);
    }

    public static void install() {
        String[] pref = {"Segoe UI", "Inter", "Helvetica Neue", "Noto Sans", "DejaVu Sans"};
        java.util.List<String> have = Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String p : pref) {
            if (have.contains(p)) {
                family = p;
                break;
            }
        }

        boolean flat = false;
        try {   // FlatLaf is optional: used when flatlaf.jar is on the classpath
            Class<?> flatLaf = Class.forName("com.formdev.flatlaf.FlatLaf");
            Map<String, String> extra = new HashMap<>();
            extra.put("@accentColor", "#FF6A13");
            flatLaf.getMethod("setGlobalExtraDefaults", Map.class).invoke(null, extra);
            Class.forName("com.formdev.flatlaf.FlatDarkLaf").getMethod("setup").invoke(null);
            flat = true;
        } catch (Throwable t) {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignore) {
            }
        }

        for (Object k : UIManager.getDefaults().keySet().toArray()) {
            Object v = UIManager.get(k);
            if (v instanceof FontUIResource) {
                Font f = (FontUIResource) v;
                UIManager.put(k, new FontUIResource(font(f.getStyle(), 13f)));
            }
        }
        ColorUIResource bg = new ColorUIResource(BG), card = new ColorUIResource(CARD),
                txt = new ColorUIResource(TEXT), sel = new ColorUIResource(GREEN);
        String[] bgKeys = {"Panel.background", "OptionPane.background", "ScrollPane.background", "Viewport.background",
            "TabbedPane.background", "SplitPane.background", "Dialog.background", "RootPane.background"};
        for (String k : bgKeys) {
            UIManager.put(k, bg);
        }
        String[] cardKeys = {"TextField.background", "PasswordField.background", "TextArea.background",
            "ComboBox.background", "FormattedTextField.background", "Spinner.background", "List.background",
            "Table.background", "PopupMenu.background", "Menu.background", "MenuItem.background",
            "ToolTip.background", "ComboBox.buttonBackground", "TextField.inactiveBackground"};
        for (String k : cardKeys) {
            UIManager.put(k, card);
        }
        String[] txtKeys = {"Label.foreground", "TextField.foreground", "PasswordField.foreground",
            "TextArea.foreground", "ComboBox.foreground", "List.foreground", "Table.foreground",
            "OptionPane.messageForeground", "OptionPane.foreground", "Button.foreground", "CheckBox.foreground",
            "TextField.caretForeground", "PasswordField.caretForeground", "FormattedTextField.foreground",
            "TextField.inactiveForeground", "ToolTip.foreground", "MenuItem.foreground", "Menu.foreground",
            "TabbedPane.foreground", "TitledBorder.titleColor", "TextField.selectionForeground"};
        for (String k : txtKeys) {
            UIManager.put(k, txt);
        }
        String[] selKeys = {"TextField.selectionBackground", "PasswordField.selectionBackground",
            "ComboBox.selectionBackground", "List.selectionBackground", "Table.selectionBackground",
            "TextArea.selectionBackground", "MenuItem.selectionBackground", "Menu.selectionBackground"};
        for (String k : selKeys) {
            UIManager.put(k, sel);
        }
        UIManager.put("ComboBox.selectionForeground", new ColorUIResource(Color.WHITE));
        UIManager.put("List.selectionForeground", new ColorUIResource(Color.WHITE));
        UIManager.put("Table.selectionForeground", new ColorUIResource(Color.WHITE));
        UIManager.put("Button.background", new ColorUIResource(CARD_ALT));
        UIManager.put("OptionPane.buttonAreaBorder", new EmptyBorder(8, 8, 8, 8));
        UIManager.put("Component.arc", 12);
        UIManager.put("Button.arc", 12);
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("Component.focusColor", GREEN);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.trackArc", 999);
        UIManager.put("Table.showHorizontalLines", Boolean.FALSE);
        UIManager.put("Table.showVerticalLines", Boolean.FALSE);
        UIManager.put("TabbedPane.selectedBackground", CARD);
        UIManager.put("TabbedPane.underlineColor", GREEN);
        UIManager.put("TabbedPane.contentAreaColor", BG);
        UIManager.put("TabbedPane.focus", BG);
        UIManager.put("TabbedPane.selected", CARD);
        UIManager.put("TabbedPane.contentBorderInsets", new java.awt.Insets(0, 0, 0, 0));
        UIManager.put("TabbedPane.tabAreaInsets", new java.awt.Insets(0, 0, 4, 0));
        UIManager.put("Flat.installed", flat);
    }

    /**
     * Returns the colour mixed with the background (for soft pill backgrounds).
     */
    public static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
    }
}
