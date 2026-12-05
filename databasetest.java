import java.sql.Connection;
import java.sql.DriverManager;

public class databasetest {
    public static void main(String[] args) {
        String url = "jdbc:sqlite:foreverhome.db";

        try {
            Class.forName("org.sqlite.JDBC");

            try (Connection conn = DriverManager.getConnection(url)) {
                System.out.println("Database connected successfully!");
                conn.createStatement().executeQuery("SELECT * FROM pets");
                conn.createStatement().executeQuery("SELECT * FROM adoptions");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}