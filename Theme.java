import javax.swing.*;
import java.awt.*;

public class Theme {

    // Pastel colour theme
    public static final Color PINK = new Color(243, 205, 212);
    public static final Color CREAM = new Color(255, 248, 241);
    public static final Color BROWN = new Color(105, 76, 64);
    public static final Color LAVENDER = new Color(229, 221, 245);
    public static final Color GREEN = new Color(205, 227, 205);

    // Create styled buttons
    public static JButton button(String text) {
        JButton b = new JButton(text);
        b.setBackground(PINK);
        b.setForeground(BROWN);
        b.setFocusPainted(false);
        return b;
    }

    // Create styled panels
    public static JPanel panel(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(CREAM);
        return p;
    }

    // Display error messages
    public static void error(Component parent, Exception e) {
        JOptionPane.showMessageDialog(
            parent,
            e.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
