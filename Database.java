import java.sql.*;

public class Database {

    private static final String URL =
        "jdbc:sqlite:foreverhome.db";

    // Establish database connection
    public static Connection connect() throws SQLException {
        Connection c = DriverManager.getConnection(URL);

        try (Statement st = c.createStatement()) {
            st.execute("PRAGMA foreign_keys=ON");
        }

        return c;
    }

    // Initialize database tables
    public static void init() throws SQLException {

        try (Connection c = connect();
             Statement s = c.createStatement()) {

            // Pets table
            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS pets (" +
                "pet_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "animal_type TEXT NOT NULL, " +
                "breed TEXT NOT NULL, " +
                "age INTEGER NOT NULL, " +
                "gender TEXT NOT NULL, " +
                "status TEXT NOT NULL)"
            );

            // Pet photographs table
            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS pet_photos (" +
                "pet_id INTEGER PRIMARY KEY " +
                "REFERENCES pets(pet_id) ON DELETE CASCADE, " +
                "photo BLOB NOT NULL)"
            );

            // Adopters table
            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS adopters (" +
                "adopter_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "phone TEXT NOT NULL, " +
                "address TEXT NOT NULL)"
            );

            // Adoptions table
            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS adoptions (" +
                "adoption_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "pet_id INTEGER NOT NULL UNIQUE " +
                "REFERENCES pets(pet_id), " +
                "adopter_id INTEGER NOT NULL " +
                "REFERENCES adopters(adopter_id), " +
                "adopted_on TEXT NOT NULL " +
                "DEFAULT CURRENT_TIMESTAMP)"
            );

            // Protect approved adoption records
            s.executeUpdate(
                "CREATE TRIGGER IF NOT EXISTS protect_adopted_status " +
                "BEFORE UPDATE OF status ON pets " +
                "WHEN NEW.status <> 'Adopted' AND EXISTS " +
                "(SELECT 1 FROM adoptions WHERE pet_id=OLD.pet_id) " +
                "BEGIN SELECT RAISE(ABORT, " +
                "'Pet has an approved adoption'); END"
            );
        }
    }
}