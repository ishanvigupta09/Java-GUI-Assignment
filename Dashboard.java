import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class Dashboard {

    public static void show(JPanel p) throws SQLException {
        p.removeAll();

        DefaultTableModel m = new DefaultTableModel(
            new String[]{"ID", "Name", "Type", "Breed", "Status"}, 0);

        // Retrieve registered pets
        try (Connection c = Database.connect();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(
                 "SELECT pet_id,name,animal_type,breed,status " +
                 "FROM pets ORDER BY pet_id")) {

            while (r.next()) {
                m.addRow(new Object[]{
                    r.getInt(1), r.getString(2), r.getString(3),
                    r.getString(4), r.getString(5)
                });
            }
        }

        // Calculate pet statistics
        int available = 0;
        int adopted = 0;

        for (int i = 0; i < m.getRowCount(); i++) {
            if ("Available".equals(m.getValueAt(i, 4)))
                available++;
            if ("Adopted".equals(m.getValueAt(i, 4)))
                adopted++;
        }

        // Statistics panel
        JPanel stats = Theme.panel(new GridLayout(1, 3, 12, 12));

        String[] labels = {
            "Total pets: " + m.getRowCount(),
            "Available: " + available,
            "Adopted: " + adopted
        };

        for (String text : labels) {
            JLabel l = new JLabel(text, SwingConstants.CENTER);
            l.setOpaque(true);
            l.setBackground(Theme.PINK);
            l.setForeground(Theme.BROWN);
            l.setFont(new Font("Georgia", Font.BOLD, 22));
            l.setPreferredSize(new Dimension(180, 90));
            stats.add(l);
        }

        p.add(stats, BorderLayout.NORTH);

        // Create individual pet cards
        JPanel cards = Theme.panel(new GridLayout(0, 3, 12, 12));

        for (int i = 0; i < m.getRowCount(); i++) {
            JPanel card = Theme.panel(new BorderLayout());
            card.setBorder(BorderFactory.createLineBorder(Theme.PINK, 3));

            JLabel image = new JLabel("No photo", SwingConstants.CENTER);
            int id = Integer.parseInt(m.getValueAt(i, 0).toString());
            ImageIcon icon = PetPhoto.photo(id, 180, 120);

            if (icon != null) {
                image.setIcon(icon);
                image.setText("");
            }

            image.setPreferredSize(new Dimension(180, 130));
            card.add(image);

            // Display pet details
            JPanel details = Theme.panel(new GridLayout(0, 1));

            for (int col = 1; col <= 4; col++) {
                details.add(new JLabel(
                    m.getValueAt(i, col).toString(), SwingConstants.CENTER));
            }

            card.add(details, BorderLayout.SOUTH);
            cards.add(card);
        }

        JPanel wrap = Theme.panel(new BorderLayout());
        wrap.add(cards, BorderLayout.NORTH);
        p.add(new JScrollPane(wrap));

        p.revalidate();
        p.repaint();
    }
}
