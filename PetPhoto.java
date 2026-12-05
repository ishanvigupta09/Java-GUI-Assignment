import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.io.File;
import java.nio.file.Files;
import javax.imageio.ImageIO;

public class PetPhoto {

    // Retrieve a pet photograph from the database
    public static ImageIcon photo(int id, int w, int h)
            throws SQLException {

        String sql = "SELECT photo FROM pet_photos WHERE pet_id=?";

        try (Connection c = Database.connect();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setInt(1, id);

            try (ResultSet r = p.executeQuery()) {

                if (r.next()) {

                    ImageIcon i = new ImageIcon(r.getBytes(1));

                    if (i.getIconWidth() > 0) {

                        double scale = Math.min(
                            (double) w / i.getIconWidth(),
                            (double) h / i.getIconHeight()
                        );

                        return new ImageIcon(
                            i.getImage().getScaledInstance(
                                Math.max(1, (int)(i.getIconWidth() * scale)),
                                Math.max(1, (int)(i.getIconHeight() * scale)),
                                Image.SCALE_SMOOTH
                            )
                        );
                    }
                }
            }
        }

        return null;
    }

    // Save a pet photograph in the database
    public static void savePhoto(int id, File file)
            throws Exception {

        // Validate image format and size
        if (file.length() > 10_000_000 ||
                ImageIO.read(file) == null) {

            throw new java.io.IOException(
                "Choose a valid image under 10 MB."
            );
        }

        String sql = "INSERT OR REPLACE INTO pet_photos VALUES (?,?)";

        try (Connection c = Database.connect();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setInt(1, id);
            p.setBytes(2, Files.readAllBytes(file.toPath()));
            p.executeUpdate();
        }
    }
}