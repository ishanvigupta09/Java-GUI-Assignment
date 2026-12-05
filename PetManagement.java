import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.sql.*;

public class PetManagement {

    private final JFrame frame;
    private final JTextField nameField = new JTextField(15);
    private final JTextField breedField = new JTextField(15);
    private final JTextField ageField = new JTextField(15);
    private final JTextField searchField = new JTextField(12);

    private final JComboBox<String> animalBox =
        new JComboBox<>(new String[]{"Dog", "Cat", "Rabbit", "Bird", "Other"});

    private final JComboBox<String> genderBox =
        new JComboBox<>(new String[]{"Male", "Female"});

    private final JComboBox<String> statusBox =
        new JComboBox<>(new String[]{"Available", "Adopted"});

    private final JLabel totalLabel;

    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "Name", "Type", "Breed", "Age", "Gender", "Status"}, 0) {
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final JLabel preview = new JLabel(
        "Select a pet to see its photo", SwingConstants.CENTER);

    // Constructor
    public PetManagement(JFrame frame, JLabel totalLabel) {
        this.frame = frame;
        this.totalLabel = totalLabel;
    }

    // Provide pet records to the adoption module
    public DefaultTableModel getModel() {
        return model;
    }

    // Create the complete pet management page
    public JPanel createPanel() {
        JPanel page = Theme.panel(new BorderLayout());
        page.add(createForm(), BorderLayout.WEST);
        page.add(createTable(), BorderLayout.CENTER);
        loadPets();
        return page;
    }

    // Pet registration form
    private JPanel createForm() {
        JPanel form = new JPanel();
        form.setBackground(Theme.CREAM);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(330, 0));
        form.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel heading = new JLabel("Pet Registration");
        heading.setFont(new Font("Georgia", Font.BOLD, 22));
        heading.setForeground(Theme.BROWN);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(heading);
        form.add(Box.createVerticalStrut(20));

        JPanel inputs = Theme.panel(new GridLayout(6, 2, 10, 15));
        inputs.setAlignmentX(Component.LEFT_ALIGNMENT);
        inputs.setMaximumSize(new Dimension(Integer.MAX_VALUE, 250));

        addField(inputs, "Pet Name:", nameField);
        addField(inputs, "Animal Type:", animalBox);
        addField(inputs, "Breed:", breedField);
        addField(inputs, "Age (years):", ageField);
        addField(inputs, "Gender:", genderBox);
        addField(inputs, "Status:", statusBox);

        form.add(inputs);
        form.add(Box.createVerticalStrut(20));

        // Create CRUD buttons
        JButton add = Theme.button("Add Pet");
        JButton clear = Theme.button("Clear");
        JButton update = Theme.button("Update");
        JButton delete = Theme.button("Delete");

        add.setBackground(Theme.GREEN);
        clear.setBackground(Theme.LAVENDER);
        update.setBackground(Theme.PINK);
        delete.setBackground(new Color(250, 190, 190));

        JButton[] buttons = {add, clear, update, delete};

        for (JButton button : buttons) {
            button.setFont(new Font("SansSerif", Font.BOLD, 14));
            button.setOpaque(true);
            button.setContentAreaFilled(true);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        JPanel buttonPanel = Theme.panel(new GridLayout(2, 2, 10, 10));
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        for (JButton button : buttons) {
            buttonPanel.add(button);
        }

        form.add(buttonPanel);

        // Event handling
        add.addActionListener(e -> savePet(false));
        update.addActionListener(e -> savePet(true));
        clear.addActionListener(e -> clearForm());
        delete.addActionListener(e -> deletePet());

        return form;
    }

    // Add a label and its input component
    private void addField(JPanel panel, String text, Component field) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.PLAIN, 15));
        panel.add(label);
        panel.add(field);
    }

    // Create pet table
    private JPanel createTable() {
        JPanel panel = Theme.panel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 20));

        JLabel heading = new JLabel("Registered Pets");
        heading.setFont(new Font("Georgia", Font.BOLD, 22));
        heading.setForeground(Theme.BROWN);

        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setRowHeight(32);
        table.setBackground(Color.WHITE);
        table.setForeground(Theme.BROWN);
        table.setGridColor(Theme.PINK);
        table.setSelectionBackground(Theme.LAVENDER);
        table.setSelectionForeground(Theme.BROWN);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.getTableHeader().setBackground(Theme.PINK);
        table.getTableHeader().setForeground(Theme.BROWN);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        table.getTableHeader().setReorderingAllowed(false);

        JPanel top = Theme.panel(new BorderLayout());
        top.add(heading, BorderLayout.NORTH);
        top.add(createSearch(), BorderLayout.CENTER);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(createPhotoPanel(), BorderLayout.SOUTH);

        // Load selected pet details
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectPet();
                showPhoto();
            }
        });

        return panel;
    }

    // Search and filter pets
    private JPanel createSearch() {
        JPanel search = Theme.panel(new FlowLayout());
        JButton find = new JButton("Search");
        JButton reset = Theme.button("Reset");

        JComboBox<String> type = new JComboBox<>(new String[]{
            "All types", "Dog", "Cat", "Rabbit", "Bird", "Other"
        });

        JComboBox<String> status = new JComboBox<>(new String[]{
            "All statuses", "Available", "Adopted"
        });

        search.add(new JLabel("Search Pet:"));
        search.add(searchField);
        search.add(find);
        search.add(type);
        search.add(status);
        search.add(reset);

        TableRowSorter<DefaultTableModel> sorter =
            new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        Runnable filter = () -> {
            String q = searchField.getText().trim()
                .toLowerCase(java.util.Locale.ROOT);

            sorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
                public boolean include(
                    Entry<? extends DefaultTableModel, ? extends Integer> e) {

                    String text = (e.getStringValue(1) + " " +
                        e.getStringValue(2) + " " + e.getStringValue(3))
                        .toLowerCase(java.util.Locale.ROOT);

                    return text.contains(q) &&
                        (type.getSelectedIndex() == 0 ||
                         type.getSelectedItem().equals(e.getStringValue(2))) &&
                        (status.getSelectedIndex() == 0 ||
                         status.getSelectedItem().equals(e.getStringValue(6)));
                }
            });
        };

        find.addActionListener(e -> filter.run());
        searchField.addActionListener(e -> filter.run());
        type.addActionListener(e -> filter.run());
        status.addActionListener(e -> filter.run());

        reset.addActionListener(e -> {
            searchField.setText("");
            type.setSelectedIndex(0);
            status.setSelectedIndex(0);
            filter.run();
        });

        return search;
    }

    // Read pet records from database
    private void loadPets() {
        model.setRowCount(0);

        try (Connection c = Database.connect();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT * FROM pets")) {

            while (r.next()) {
                model.addRow(new Object[]{
                    r.getInt("pet_id"),
                    r.getString("name"),
                    r.getString("animal_type"),
                    r.getString("breed"),
                    r.getInt("age"),
                    r.getString("gender"),
                    r.getString("status")
                });
            }

            totalLabel.setText("Total Pets: " + model.getRowCount());
        } catch (SQLException ex) {
            Theme.error(frame, ex);
        }
    }

    // Add and update pet records
    private void savePet(boolean editing) {
        int id = selectedId();

        if (editing && id < 0) {
            JOptionPane.showMessageDialog(frame, "Please select a pet to update!");
            return;
        }

        String name = nameField.getText().trim();
        String breed = breedField.getText().trim();
        String ageText = ageField.getText().trim();

        // Validate required fields
        if (name.isEmpty() || breed.isEmpty() || ageText.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Please fill in all required fields!");
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageText);

            if (age < 0) {
                JOptionPane.showMessageDialog(frame, "Age cannot be negative!");
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "Please enter a valid numeric age!");
            return;
        }

        // Select INSERT or UPDATE query
        String sql;
        if (editing) {
            sql = "UPDATE pets SET name=?, animal_type=?, " +
                  "breed=?, age=?, gender=?, status=? WHERE pet_id=?";
        } else {
            sql = "INSERT INTO pets " +
                  "(name,animal_type,breed,age,gender,status) " +
                  "VALUES (?,?,?,?,?,?)";
        }

        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, (String) animalBox.getSelectedItem());
            ps.setString(3, breed);
            ps.setInt(4, age);
            ps.setString(5, (String) genderBox.getSelectedItem());
            ps.setString(6, (String) statusBox.getSelectedItem());

            if (editing) {
                ps.setInt(7, id);
            }

            if (ps.executeUpdate() == 0) {
                JOptionPane.showMessageDialog(frame, "Pet not found!");
                return;
            }
        } catch (SQLException ex) {
            Theme.error(frame, ex);
            return;
        }

        loadPets();
        clearForm();

        JOptionPane.showMessageDialog(frame,
            editing ? "Pet details updated successfully!"
                    : "Pet added successfully!");
    }

    // Delete selected pet
    private void deletePet() {
        int id = selectedId();

        if (id < 0) {
            JOptionPane.showMessageDialog(frame, "Please select a pet to delete!");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(frame,
            "Are you sure you want to delete this pet?",
            "Confirm Deletion", JOptionPane.YES_NO_OPTION);

        if (choice != JOptionPane.YES_OPTION)
            return;

        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(
                 "DELETE FROM pets WHERE pet_id=?")) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException ex) {
            Theme.error(frame, ex);
            return;
        }

        loadPets();
        clearForm();
        JOptionPane.showMessageDialog(frame, "Pet deleted successfully!");
    }

    // Retrieve selected pet ID
    private int selectedId() {
        int row = table.getSelectedRow();

        if (row < 0)
            return -1;

        return Integer.parseInt(table.getValueAt(row, 0).toString());
    }

    // Display selected pet details in form
    private void selectPet() {
        int row = table.getSelectedRow();

        if (row < 0)
            return;

        row = table.convertRowIndexToModel(row);

        nameField.setText(model.getValueAt(row, 1).toString());
        animalBox.setSelectedItem(model.getValueAt(row, 2));
        breedField.setText(model.getValueAt(row, 3).toString());
        ageField.setText(model.getValueAt(row, 4).toString());
        genderBox.setSelectedItem(model.getValueAt(row, 5));
        statusBox.setSelectedItem(model.getValueAt(row, 6));
    }

    // Clear registration form
    private void clearForm() {
        nameField.setText("");
        breedField.setText("");
        ageField.setText("");

        animalBox.setSelectedIndex(0);
        genderBox.setSelectedIndex(0);
        statusBox.setSelectedIndex(0);

        table.clearSelection();
        nameField.requestFocusInWindow();
    }

    // Pet photo management
    private JPanel createPhotoPanel() {
        preview.setPreferredSize(new Dimension(180, 100));
        JButton upload = Theme.button("Upload photo");

        JPanel panel = Theme.panel(new BorderLayout());
        panel.add(preview, BorderLayout.CENTER);
        panel.add(upload, BorderLayout.SOUTH);

        upload.addActionListener(e -> {
            int id = selectedId();

            if (id < 0) {
                JOptionPane.showMessageDialog(frame, "Select a saved pet first.");
                return;
            }

            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter(
                "Images (JPG, PNG)", "jpg", "jpeg", "png"));

            if (chooser.showOpenDialog(frame) != JFileChooser.APPROVE_OPTION)
                return;

            try {
                PetPhoto.savePhoto(id, chooser.getSelectedFile());
                showPhoto();
            } catch (Exception ex) {
                Theme.error(frame, ex);
            }
        });

        return panel;
    }

    // Display selected pet photograph
    private void showPhoto() {
        try {
            int id = selectedId();
            ImageIcon image = id < 0 ? null : PetPhoto.photo(id, 180, 100);

            preview.setIcon(image);
            preview.setText(image == null ? "No pet photo selected" : "");

        } catch (Exception ex) {
            Theme.error(frame, ex);
        }
    }
}