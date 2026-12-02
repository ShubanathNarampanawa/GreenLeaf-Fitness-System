package database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Small JDBC helpers so the screens stay short. */
public final class Db {

    private Db() { }

    /** id + label pair used by combo boxes. */
    public static final class Item {
        public final int id;
        public final String label;
        public Item(int id, String label) { this.id = id; this.label = label; }
        @Override public String toString() { return label; }
        @Override public boolean equals(Object o) { return o instanceof Item && ((Item) o).id == id; }
        @Override public int hashCode() { return id; }
    }

    private static void bind(PreparedStatement ps, Object... p) throws SQLException {
        for (int i = 0; i < p.length; i++) ps.setObject(i + 1, p[i]);
    }

    /** SELECT id, label FROM ... */
    public static List<Item> items(String sql, Object... p) throws SQLException {
        List<Item> list = new ArrayList<>();
        try (Connection c = MySQL.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, p);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(new Item(rs.getInt(1), rs.getString(2)));
            }
        }
        return list;
    }

    public static Object scalar(String sql, Object... p) throws SQLException {
        try (Connection c = MySQL.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, p);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getObject(1) : null;
            }
        }
    }

    public static double number(String sql, Object... p) throws SQLException {
        Object o = scalar(sql, p);
        return o instanceof Number ? ((Number) o).doubleValue() : 0;
    }

    public static int update(String sql, Object... p) throws SQLException {
        try (Connection c = MySQL.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, p);
            return ps.executeUpdate();
        }
    }

    public static void query(String sql, ResultHandler h, Object... p) throws SQLException {
        try (Connection c = MySQL.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, p);
            try (ResultSet rs = ps.executeQuery()) {
                h.handle(rs);
            }
        }
    }

    public interface ResultHandler {
        void handle(ResultSet rs) throws SQLException;
    }
}
