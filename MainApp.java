import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class MainApp extends JFrame {

    JTextField websiteField, usernameField, passwordField;
    JTextArea outputArea;

    public MainApp() {
        setTitle("🔐 Password Generator System");
        setSize(550, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Panel
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Website:"));
        websiteField = new JTextField();
        panel.add(websiteField);

        panel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        panel.add(usernameField);

        panel.add(new JLabel("Generated Password:"));
        passwordField = new JTextField();
        passwordField.setEditable(false);
        panel.add(passwordField);

        JButton generateBtn = new JButton("Generate & Save");
        JButton viewBtn = new JButton("View All");
        JButton clearBtn = new JButton("Clear");

        panel.add(generateBtn);
        panel.add(viewBtn);
        panel.add(clearBtn);

        add(panel, BorderLayout.NORTH);

        // Output area
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 14)); // 👈 table alignment
        add(new JScrollPane(outputArea), BorderLayout.CENTER);

        // Generate Button
        generateBtn.addActionListener(e -> {
            String website = websiteField.getText();
            String username = usernameField.getText();

            if (website.isEmpty() || username.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields!");
                return;
            }

            String password = PasswordGenerator.generatePassword(10);
            passwordField.setText(password);

            try {
                Connection con = DBConnection.getConnection();
                String query = "INSERT INTO passwords(website, username, password) VALUES (?, ?, ?)";
                PreparedStatement ps = con.prepareStatement(query);

                ps.setString(1, website);
                ps.setString(2, username);
                ps.setString(3, password);

                ps.executeUpdate();

                outputArea.setText("✅ Password saved successfully!\n");

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // View All Button (TABLE FORMAT)
        viewBtn.addActionListener(e -> {
            try {
                Connection con = DBConnection.getConnection();
                String query = "SELECT * FROM passwords";
                PreparedStatement ps = con.prepareStatement(query);
                ResultSet rs = ps.executeQuery();

                outputArea.setText("");
                outputArea.append("📄 SAVED PASSWORDS\n");
                outputArea.append("------------------------------------------------------------\n");
                outputArea.append(String.format("%-5s %-15s %-15s %-15s\n",
                        "ID", "WEBSITE", "USERNAME", "PASSWORD"));
                outputArea.append("------------------------------------------------------------\n");

                while (rs.next()) {
                    outputArea.append(String.format("%-5d %-15s %-15s %-15s\n",
                            rs.getInt("id"),
                            rs.getString("website"),
                            rs.getString("username"),
                            rs.getString("password")
                    ));
                }

                outputArea.append("------------------------------------------------------------\n");

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // Clear Button
        clearBtn.addActionListener(e -> {
            websiteField.setText("");
            usernameField.setText("");
            passwordField.setText("");
            outputArea.setText("");
        });

        setVisible(true);
    }

    public static void main(String[] args) {
        new MainApp();
    }
}