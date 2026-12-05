import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class Main {

    // Application entry point
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> createGUI());
    }

    public static void createGUI() {

        // Initialize database
        try {
            Database.init();
        } catch (SQLException ex) {
            Theme.error(null, ex);
            return;
        }

        // Create main application window
        JFrame frame = new JFrame(
            "Forever Home | Pet Adoption System"
        );

        frame.setSize(1250, 780);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(10, 10));

        frame.getContentPane().setBackground(Theme.CREAM);

        // ==========================================
        // HEADER
        // ==========================================

        JPanel header = new JPanel();

        header.setBackground(Theme.PINK);
        header.setLayout(
            new BoxLayout(header, BoxLayout.Y_AXIS)
        );

        header.setBorder(
            BorderFactory.createEmptyBorder(20, 10, 20, 10)
        );

        JLabel heading = new JLabel("Forever Home");

        heading.setFont(new Font("Georgia", Font.BOLD, 36));
        heading.setForeground(Theme.BROWN);
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tagline = new JLabel(
            "Every paw deserves a place to call home"
        );

        tagline.setFont(new Font("Georgia", Font.ITALIC, 16));
        tagline.setForeground(Theme.BROWN);
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(heading);
        header.add(Box.createVerticalStrut(8));
        header.add(tagline);

        frame.add(header, BorderLayout.NORTH);

        // ==========================================
        // FOOTER
        // ==========================================

        JPanel footer = new JPanel();
        footer.setBackground(Theme.PINK);

        JLabel totalLabel = new JLabel("Total Pets: 0");

        totalLabel.setFont(
            new Font("SansSerif", Font.PLAIN, 15)
        );

        totalLabel.setForeground(Theme.BROWN);

        footer.add(totalLabel);
        frame.add(footer, BorderLayout.SOUTH);

        // ==========================================
        // APPLICATION MODULES
        // ==========================================

        CardLayout layout = new CardLayout();

        JPanel pages = Theme.panel(layout);

        JPanel dashboard = Theme.panel(
            new BorderLayout(10, 10)
        );

        JPanel adopters = Theme.panel(new BorderLayout());
        JPanel adoptions = Theme.panel(new BorderLayout());

        // Create Pet Management object
        PetManagement petManagement =
            new PetManagement(frame, totalLabel);

        JPanel pets = petManagement.createPanel();

        // Register application pages
        pages.add(dashboard, "Dashboard");
        pages.add(pets, "Pets");
        pages.add(adopters, "Adopters");
        pages.add(adoptions, "Adoptions");

        // ==========================================
        // NAVIGATION SIDEBAR
        // ==========================================

        JPanel sidebar = Theme.panel(
            new GridLayout(0, 1, 5, 12)
        );

        sidebar.setBackground(Theme.PINK);

        sidebar.setBorder(
            BorderFactory.createEmptyBorder(15, 8, 15, 8)
        );

        String[] modules = {
            "Dashboard",
            "Pets",
            "Adopters",
            "Adoptions"
        };

        for (String name : modules) {

            JButton button = Theme.button(name);

            sidebar.add(button);

            button.addActionListener(e -> {

                try {

                    switch (name) {

                        case "Dashboard":
                            Dashboard.show(dashboard);
                            break;

                        case "Adopters":
                            AdopterManagement.show(
                                adopters, frame
                            );
                            break;

                        case "Adoptions":
                            AdoptionManagement.show(
                                adoptions,
                                frame,
                                petManagement.getModel()
                            );
                            break;

                        case "Pets":
                            break;
                    }

                    // Display selected module
                    layout.show(pages, name);

                } catch (Exception ex) {
                    Theme.error(frame, ex);
                }
            });
        }

        frame.add(sidebar, BorderLayout.WEST);
        frame.add(pages, BorderLayout.CENTER);

        // Display Pets page initially
        layout.show(pages, "Pets");

        // Display application
        frame.setVisible(true);
    }
}
//     javac -cp ".;*" Main.java Database.java Theme.java PetPhoto.java Dashboard.java Receipt.java AdopterManagement.java AdoptionManagement.java PetManagement.java
//     java --enable-native-access=ALL-UNNAMED -cp ".;*" Main