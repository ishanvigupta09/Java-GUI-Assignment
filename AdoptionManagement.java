import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AdoptionManagement {

    // Retrieve records from the database
    private static DefaultTableModel read(
            String sql, String... headers) throws SQLException {

        DefaultTableModel model = new DefaultTableModel(headers, 0) {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        try (Connection c = Database.connect();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {

            while (r.next()) {

                Object[] data = new Object[headers.length];

                for (int i = 0; i < data.length; i++) {
                    data[i] = r.getObject(i + 1);
                }

                model.addRow(data);
            }
        }

        return model;
    }

    // Display adoption records
    public static void show(
            JPanel panel, JFrame frame,
            DefaultTableModel pets) throws SQLException {

        panel.removeAll();

        String sql =
            "SELECT a.adoption_id, p.name, d.name, " +
            "d.phone, a.adopted_on FROM adoptions a " +
            "JOIN pets p ON p.pet_id=a.pet_id " +
            "JOIN adopters d ON d.adopter_id=a.adopter_id " +
            "ORDER BY a.adoption_id DESC";

        JTable table = new JTable(read(
            sql, "Receipt ID", "Pet", "Adopter",
            "Phone", "Date (UTC)"
        ));

        panel.add(new JScrollPane(table));

        // Create action buttons
        JButton approve = Theme.button("Approve adoption");
        JButton receipt = Theme.button("Print receipt");

        JPanel bar = Theme.panel(new FlowLayout());

        bar.add(approve);
        bar.add(receipt);

        panel.add(bar, BorderLayout.NORTH);

        // Approve adoption
        approve.addActionListener(e ->
            approveAdoption(panel, frame, pets)
        );

        // Generate receipt
        receipt.addActionListener(e ->
            Receipt.print(frame, table)
        );

        panel.revalidate();
        panel.repaint();
    }

    // Process a new adoption
    private static void approveAdoption(
            JPanel panel, JFrame frame,
            DefaultTableModel pets) {

        try {

            // Retrieve available pets
            DefaultTableModel pm = read(
                "SELECT pet_id,name FROM pets " +
                "WHERE status='Available'",
                "ID", "Name"
            );

            // Retrieve registered adopters
            DefaultTableModel am = read(
                "SELECT adopter_id,name FROM adopters",
                "ID", "Name"
            );

            if (pm.getRowCount() == 0 ||
                am.getRowCount() == 0) {

                JOptionPane.showMessageDialog(
                    frame,
                    "Register an adopter and an available pet first."
                );

                return;
            }

            JComboBox<String> pc = new JComboBox<>();
            JComboBox<String> ac = new JComboBox<>();

            // Populate pet dropdown
            for (int i = 0; i < pm.getRowCount(); i++) {

                pc.addItem(
                    pm.getValueAt(i, 0) + " - " +
                    pm.getValueAt(i, 1)
                );
            }

            // Populate adopter dropdown
            for (int i = 0; i < am.getRowCount(); i++) {

                ac.addItem(
                    am.getValueAt(i, 0) + " - " +
                    am.getValueAt(i, 1)
                );
            }

            JPanel fields = new JPanel(new GridLayout(0, 2));

            fields.add(new JLabel("Pet"));
            fields.add(pc);

            fields.add(new JLabel("Adopter"));
            fields.add(ac);

            int choice = JOptionPane.showConfirmDialog(
                frame,
                fields,
                "Approve adoption",
                JOptionPane.OK_CANCEL_OPTION
            );

            if (choice != JOptionPane.OK_OPTION)
                return;

            int pid = Integer.parseInt(
                pm.getValueAt(pc.getSelectedIndex(), 0).toString()
            );

            int aid = Integer.parseInt(
                am.getValueAt(ac.getSelectedIndex(), 0).toString()
            );

            // Database transaction
            try (Connection c = Database.connect()) {

                c.setAutoCommit(false);

                String update =
                    "UPDATE pets SET status='Adopted' " +
                    "WHERE pet_id=? AND status='Available'";

                String insert =
                    "INSERT INTO adoptions(pet_id,adopter_id) " +
                    "VALUES(?,?)";

                try (PreparedStatement u = c.prepareStatement(update);
                     PreparedStatement ins = c.prepareStatement(insert)) {

                    // Update pet status
                    u.setInt(1, pid);

                    if (u.executeUpdate() != 1) {
                        throw new SQLException(
                            "Pet is no longer available"
                        );
                    }

                    // Save adoption record
                    ins.setInt(1, pid);
                    ins.setInt(2, aid);
                    ins.executeUpdate();

                    // Save both operations
                    c.commit();

                } catch (SQLException ex) {

                    // Undo changes if an operation fails
                    c.rollback();
                    throw ex;
                }
            }

            // Refresh pet status in the GUI
            for (int i = 0; i < pets.getRowCount(); i++) {

                if (Integer.parseInt(
                    pets.getValueAt(i, 0).toString()) == pid) {

                    pets.setValueAt("Adopted", i, 6);
                }
            }

            // Refresh adoption records
            show(panel, frame, pets);

            JOptionPane.showMessageDialog(
                frame,
                "Adoption approved!"
            );

        } catch (Exception ex) {
            Theme.error(frame, ex);
        }
    }
}