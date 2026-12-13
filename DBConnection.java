import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = System.getenv().getOrDefault(
            "SCHEDULE_DB_URL", "jdbc:mysql://localhost:3306/schedule_optimizer");
    private static final String USER = System.getenv().getOrDefault("SCHEDULE_DB_USER", "root");
    private static final String PASSWORD = System.getenv().getOrDefault("SCHEDULE_DB_PASSWORD", "");

    private DBConnection() { }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
