package database;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import javax.imageio.ImageIO;

/**
 * Profile pictures of staff, trainers and members. The picture lives in the same row as the person
 * (staff.image, trainer.profile_img, member.member_image) so it is always found with the person's id.
 */
public final class ImageStore {

    private static final int MAX_SIDE = 400;      // pictures are shrunk to this before saving
    private static boolean checked;

    private ImageStore() { }

    /**
     * Makes sure the three picture columns exist and accept "no picture" (NULL).
     * Runs only once per program start; safe to call many times.
     */
    public static synchronized void ensureColumns() {
        if (checked) return;
        try {
            fix("staff", "image");
            fix("trainer", "profile_img");
            fix("member", "member_image");
            checked = true;
        } catch (SQLException ignored) {
            // no permission / no connection: the screens will show their own errors
        }
    }

    private static void fix(String table, String col) throws SQLException {
        Object nullable = Db.scalar("SELECT IS_NULLABLE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() "
                + "AND TABLE_NAME = ? AND COLUMN_NAME = ?", table, col);
        if (nullable == null) Db.update("ALTER TABLE `" + table + "` ADD COLUMN `" + col + "` LONGBLOB NULL");
        else if ("NO".equalsIgnoreCase(nullable.toString()))
            Db.update("ALTER TABLE `" + table + "` MODIFY COLUMN `" + col + "` LONGBLOB NULL");
    }

    /** Picture bytes of one record, found by its id (null when there is no picture). */
    public static byte[] load(String table, String idColumn, String imageColumn, int id) {
        ensureColumns();
        try {
            Object o = Db.scalar("SELECT `" + imageColumn + "` FROM `" + table + "` WHERE `" + idColumn + "` = ?", id);
            return o instanceof byte[] && ((byte[]) o).length > 0 ? (byte[]) o : null;
        } catch (SQLException e) {
            return null;
        }
    }

    public static byte[] loadStaff(int staffId) { return load("staff", "staff_id", "image", staffId); }

    public static byte[] loadTrainer(int trainerId) { return load("trainer", "trainer_id", "profile_img", trainerId); }

    public static byte[] loadMember(int memberId) { return load("member", "member_id", "member_image", memberId); }

    public static BufferedImage decode(byte[] data) {
        if (data == null || data.length == 0) return null;
        try {
            return ImageIO.read(new ByteArrayInputStream(data));
        } catch (IOException e) {
            return null;
        }
    }

    /** Reads an image file, shrinks it (max 400 px) and returns JPEG bytes ready for the database. */
    public static byte[] fromFile(File f) throws IOException {
        BufferedImage src = ImageIO.read(f);
        if (src == null) throw new IOException("This file is not a picture (use JPG or PNG).");
        double s = Math.min(1.0, (double) MAX_SIDE / Math.max(src.getWidth(), src.getHeight()));
        int w = Math.max(1, (int) Math.round(src.getWidth() * s));
        int h = Math.max(1, (int) Math.round(src.getHeight() * s));
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, w, h);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        ImageIO.write(out, "jpg", bo);
        return bo.toByteArray();
    }
}
