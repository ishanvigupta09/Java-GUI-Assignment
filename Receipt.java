import javax.swing.*;

public class Receipt {

    // Generate and print an adoption receipt
    public static void print(JFrame frame, JTable table) {

        int row = table.getSelectedRow();

        // Check whether an adoption is selected
        if (row < 0) {
            JOptionPane.showMessageDialog(
                frame,
                "Select an adoption first."
            );
            return;
        }

        // Create the receipt
        JTextArea text = new JTextArea(
            "FOREVER HOME\n" +
            "Every paw deserves a place to call home\n\n" +
            "ADOPTION RECEIPT\n\n"
        );

        // Add adoption details
        for (int i = 0; i < table.getColumnCount(); i++) {

            text.append(
                table.getColumnName(i) + ": " +
                table.getValueAt(row, i) + "\n"
            );
        }

        text.append(
            "\nThank you for giving a pet a forever home!"
        );

        text.setEditable(false);

        // Display receipt preview
        int choice = JOptionPane.showConfirmDialog(
            frame,
            new JScrollPane(text),
            "Receipt preview - print?",
            JOptionPane.OK_CANCEL_OPTION
        );

        // Print after confirmation
        if (choice == JOptionPane.OK_OPTION) {

            try {
                text.print();
            } catch (Exception ex) {
                Theme.error(frame, ex);
            }
        }
    }
}