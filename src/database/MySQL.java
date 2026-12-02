package database;

import java.io.FileInputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Database connection. Defaults match the original project; you can override
 * them without recompiling by creating a "db.properties" file next to the
 * program with:  url=...   user=...   password=...
 */
public class MySQL {

    private static String url =
            "jdbc:mysql://localhost:3306/greenleaf?useSSL=false&allowPublicKeyRetrieval=true";
    private static String user = "root";
    private static String password = "migara2003##abc26@@";

    static {
        try (FileInputStream in = new FileInputStream("db.properties")) {
            Properties p = new Properties();
            p.load(in);
            url = p.getProperty("url", url);
            user = p.getProperty("user", user);
            password = p.getProperty("password", password);
        } catch (Exception ignored) {
            // no override file - use defaults
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
