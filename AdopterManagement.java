import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AdopterManagement {

    public static void show(JPanel panel, JFrame frame)
            throws SQLException {

        panel.removeAll();

        // Create adopter table
        DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Phone", "Address"}, 0
        ) {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        // Retrieve adopter records
        try (Connection c = Database.connect();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(
                 "SELECT * FROM adopters ORDER BY adopter_id")) {

            while (r.next()) {
                model.addRow(new Object[]{
                    r.getInt("adopter_id"),
                    r.getString("name"),
                    r.getString("phone"),
                    r.getString("address")
                });
            }
        }

        JTable table = new JTable(model);
        panel.add(new JScrollPane(table));

        // Create management buttons
        JButton add = Theme.button("Register adopter");
        JButton edit = Theme.button("Edit adopter");
        JButton delete = Theme.button("Delete adopter");

        JPanel bar = Theme.panel(new FlowLayout());

        bar.add(add);
        bar.add(edit);
        bar.add(delete);

        panel.add(bar, BorderLayout.NORTH);

        // Register and edit operations
        add.addActionListener(e ->
            save(panel, frame, table, false)
        );

        edit.addActionListener(e ->
            save(panel, frame, table, true)
        );

        // Delete adopter
        delete.addActionListener(e -> {

            int row = table.getSelectedRow();

            if (row < 0)
                return;

            int id = Integer.parseInt(
                table.getValueAt(row, 0).toString()
            );

            int choice = JOptionPane.showConfirmDialog(
                frame,
                "Delete adopter?",
                "Confirm",
                JOptionPane.YES_NO_OPTION
            );

            if (choice != JOptionPane.YES_OPTION)
                return;

            try (Connection c = Database.connect();
                 PreparedStatement ps = c.prepareStatement(
                     "DELETE FROM adopters WHERE adopter_id=?")) {

                ps.setInt(1, id);
                ps.executeUpdate();

                show(panel, frame);

            } catch (Exception ex) {
                Theme.error(frame, ex);
            }
        });

        panel.revalidate();
        panel.repaint();
    }

    // Register or update adopter details
    private static void save(
            JPanel panel, JFrame frame,
            JTable table, boolean editing) {

        int row = table.getSelectedRow();

        if (editing && row < 0)
            return;

        JTextField name = new JTextField();
        JTextField phone = new JTextField();
        JTextField address = new JTextField();

        // Load existing details when editing
        if (editing) {

            name.setText(table.getValueAt(row, 1).toString());
            phone.setText(table.getValueAt(row, 2).toString());
            address.setText(table.getValueAt(row, 3).toString());
        }

        JPanel fields = new JPanel(new GridLayout(0, 2));

        fields.add(new JLabel("Name"));
        fields.add(name);

        fields.add(new JLabel("Phone"));
        fields.add(phone);

        fields.add(new JLabel("Address"));
        fields.add(address);

        int choice = JOptionPane.showConfirmDialog(
            frame,
            fields,
            "Adopter details",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (choice != JOptionPane.OK_OPTION)
            return;

        try {

            // Validate adopter information
            if (name.getText().trim().isEmpty() ||
                address.getText().trim().isEmpty() ||
                !phone.getText().trim().matches("[+0-9 ()-]{7,20}") ||
                phone.getText().replaceAll("[^0-9]", "").length() < 7) {

                throw new IllegalArgumentException(
                    "Enter name, valid phone and address."
                );
            }

            String sql;

            if (editing) {
                sql = "UPDATE adopters SET name=?, phone=?, " +
                      "address=? WHERE adopter_id=?";
            } else {
                sql = "INSERT INTO adopters(name,phone,address) " +
                      "VALUES(?,?,?)";
            }

            try (Connection c = Database.connect();
                 PreparedStatement ps = c.prepareStatement(sql)) {

                ps.setString(1, name.getText().trim());
                ps.setString(2, phone.getText().trim());
                ps.setString(3, address.getText().trim());

                if (editing) {
                    ps.setInt(4, Integer.parseInt(
                        table.getValueAt(row, 0).toString()
                    ));
                }

                ps.executeUpdate();
            }

            // Refresh adopter records
            show(panel, frame);

        } catch (Exception ex) {
            Theme.error(frame, ex);
        }
    }
}