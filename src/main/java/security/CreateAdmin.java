package security;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Arrays;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Local, one-time setup utility. Not part of the normal sign-in flow. */
public final class CreateAdmin {
    private CreateAdmin() {}

    public static void main(String[] args) throws Exception {
        final String[] id = new String[1];
        final char[][] secrets = new char[2][];
        SwingUtilities.invokeAndWait(() -> {
            JTextField username = new JTextField(20);
            JPasswordField password = new JPasswordField(20);
            JPasswordField confirm = new JPasswordField(20);
            int choice = JOptionPane.showConfirmDialog(null,
                new Object[]{new JLabel("Administrator ID"), username,
                    new JLabel("Password (12-64 characters)"), password,
                    new JLabel("Confirm password"), confirm},
                "CampusOS - First administrator", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
            if (choice == JOptionPane.OK_OPTION) {
                id[0] = username.getText().trim();
                secrets[0] = password.getPassword();
                secrets[1] = confirm.getPassword();
            }
            password.setText("");
            confirm.setText("");
        });
        if (id[0] == null) {
            System.out.println("Administrator setup cancelled.");
            return;
        }
        try {
            if (id[0].isEmpty() || id[0].length() > 50)
                throw new IllegalArgumentException("Administrator ID must contain 1-50 characters.");
            Passwords.validateNew(secrets[0], id[0]);
            if (!Arrays.equals(secrets[0], secrets[1]))
                throw new IllegalArgumentException("Passwords do not match.");
            try (Connection c = Accounts.db()) {
                try (PreparedStatement p = c.prepareStatement("SELECT COUNT(*) FROM addmin");
                     ResultSet r = p.executeQuery()) {
                    if (r.next() && r.getInt(1) > 0) {
                        System.out.println("Administrator already exists. No changes made.");
                        return;
                    }
                }
                try (PreparedStatement p = c.prepareStatement("INSERT INTO addmin (id, password) VALUES (?, ?)")) {
                    p.setString(1, id[0]);
                    p.setString(2, Passwords.hash(secrets[0]));
                    if (p.executeUpdate() != 1)
                        throw new IllegalStateException("Administrator creation failed.");
                }
            }
            System.out.println("Administrator created successfully.");
        } finally {
            Arrays.fill(secrets[0], '\0');
            Arrays.fill(secrets[1], '\0');
        }
    }
}
