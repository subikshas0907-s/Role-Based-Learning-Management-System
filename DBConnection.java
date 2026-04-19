import java.sql.*;

public class DBConnection {
    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/learning_db",
                "root",
                "Dhinesh@18"
            );

            System.out.println("Connected to MySQL!");
            return con;

        } catch (Exception e) {
            System.out.println(e);
            return null;
        }
    }
}
