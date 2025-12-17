package com.cityinventory;

import com.cityinventory.db.Db;
import com.cityinventory.ui.MapWindow;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Main application entry point
 */
public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        logger.info("Starting City Inventory Map application");

        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            logger.warn("Could not set system look and feel", e);
        }

        // Test database connection
        try {
            Connection conn = Db.getConnection();
            logger.info("Database connection successful");

            // Launch UI on Event Dispatch Thread
            SwingUtilities.invokeLater(() -> {
                try {
                    MapWindow mapWindow = new MapWindow();
                    mapWindow.setVisible(true);
                    logger.info("Application UI launched successfully");
                } catch (Exception e) {
                    logger.error("Error launching UI", e);
                    JOptionPane.showMessageDialog(null,
                            "Error launching application: " + e.getMessage(),
                            "Application Error",
                            JOptionPane.ERROR_MESSAGE);
                    System.exit(1);
                }
            });

        } catch (SQLException e) {
            logger.error("Database connection failed", e);
            JOptionPane.showMessageDialog(null,
                    "Failed to connect to database.\n\n" +
                            "Please ensure:\n" +
                            "1. MySQL is running\n" +
                            "2. Database 'city_inventory_db' exists\n" +
                            "3. Credentials in app.properties are correct\n\n" +
                            "Error: " + e.getMessage(),
                    "Database Connection Error",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // Add shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.info("Shutting down application");
            Db.closeConnection();
        }));
    }
}
