import com.formdev.flatlaf.FlatLightLaf;
import database.DatabaseConnection;
import gui.MainDashboard;

import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        // 1. Initialize FlatLaf Look and Feel for modern UI styling
        try {
            FlatLightLaf.setup();
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("ProgressBar.arc", 10);
            UIManager.put("TextComponent.arc", 10);
        } catch (Exception e) {
            System.err.println("Failed to initialize FlatLaf look and feel: " + e.getMessage());
        }

        // 2. Test JDBC Connection to MySQL Database
        boolean dbConnected = DatabaseConnection.testConnection();
        if (!dbConnected) {
            System.err.println("Warning: MySQL connection could not be established. Ensure XAMPP MySQL is active.");
        }

        // 3. Launch Main Application Window on Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            MainDashboard dashboard = new MainDashboard();
            dashboard.setVisible(true);
        });
    }
}
