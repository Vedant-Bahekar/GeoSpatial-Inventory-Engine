package com.cityinventory.ui;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * Dialog to display generated plots in a tabbed interface
 */
public class PlotsViewerDialog extends JDialog {
    private static final Logger logger = LoggerFactory.getLogger(PlotsViewerDialog.class);
    
    private static final String PLOTS_DIR = "C:/Users/vedan/OneDrive/Desktop/ACADS-3rd sem/OOPS/windsurf/city-inventory-map/plots";
    
    // Plot definitions with titles and descriptions
    private static final PlotInfo[] PLOTS = {
        new PlotInfo("warehouse_inventory_overview.png", 
                    "Warehouse Inventory Overview",
                    "Stock levels across all warehouses"),
        new PlotInfo("item_stock_levels.png",
                    "Item Stock Levels",
                    "Available stock by item with reorder points"),
        new PlotInfo("low_stock_alert.png",
                    "Low Stock Alert",
                    "Items below reorder point requiring attention"),
        new PlotInfo("order_trends.png",
                    "Order Trends",
                    "Order patterns over the last 30 days"),
        new PlotInfo("demand_by_area.png",
                    "Demand by Area",
                    "Demand distribution across different areas"),
        new PlotInfo("top_items_demand.png",
                    "Top Items by Demand",
                    "Most demanded items in the last 30 days"),
        new PlotInfo("forecast_sample.png",
                    "Demand Forecast",
                    "Sample forecast with historical data"),
        new PlotInfo("warehouse_utilization.png",
                    "Warehouse Utilization",
                    "Capacity and utilization metrics"),
        new PlotInfo("orders_by_warehouse.png",
                    "Orders by Warehouse",
                    "Order distribution across warehouses")
    };
    
    public PlotsViewerDialog(Frame parent) {
        super(parent, "Analytics Plots Viewer", true);
        initializeUI();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setSize(1200, 800);
        setLocationRelativeTo(getParent());
        
        // Header panel
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);
        
        // Create tabbed pane for plots
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.PLAIN, 12));
        
        // Load and add each plot
        int loadedCount = 0;
        for (PlotInfo plotInfo : PLOTS) {
            File plotFile = new File(PLOTS_DIR, plotInfo.filename);
            if (plotFile.exists()) {
                try {
                    JPanel plotPanel = createPlotPanel(plotFile, plotInfo);
                    tabbedPane.addTab(plotInfo.title, plotPanel);
                    loadedCount++;
                } catch (IOException e) {
                    logger.error("Error loading plot: " + plotInfo.filename, e);
                }
            }
        }
        
        if (loadedCount == 0) {
            // No plots found
            JPanel emptyPanel = createEmptyPanel();
            add(emptyPanel, BorderLayout.CENTER);
        } else {
            add(tabbedPane, BorderLayout.CENTER);
        }
        
        // Bottom panel with buttons
        JPanel bottomPanel = createBottomPanel(loadedCount);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(new Color(52, 73, 94));
        
        // Title
        JLabel titleLabel = new JLabel("Analytics Plots Dashboard");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        
        // Subtitle
        JLabel subtitleLabel = new JLabel("Visual insights into inventory, orders, and demand patterns");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(189, 195, 199));
        
        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel);
        textPanel.add(subtitleLabel);
        
        panel.add(textPanel, BorderLayout.WEST);
        
        return panel;
    }
    
    private JPanel createPlotPanel(File plotFile, PlotInfo plotInfo) throws IOException {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(Color.WHITE);
        
        // Description panel
        JPanel descPanel = new JPanel(new BorderLayout());
        descPanel.setBackground(new Color(236, 240, 241));
        descPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel descLabel = new JLabel("<html><b>" + plotInfo.title + "</b><br>" + 
                                     plotInfo.description + "</html>");
        descLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        descPanel.add(descLabel, BorderLayout.WEST);
        
        panel.add(descPanel, BorderLayout.NORTH);
        
        // Load and display image
        BufferedImage image = ImageIO.read(plotFile);
        ImageIcon icon = new ImageIcon(image);
        
        // Scale image to fit
        Image scaledImage = icon.getImage().getScaledInstance(
            1100, -1, Image.SCALE_SMOOTH);
        icon = new ImageIcon(scaledImage);
        
        JLabel imageLabel = new JLabel(icon);
        imageLabel.setHorizontalAlignment(JLabel.CENTER);
        
        JScrollPane scrollPane = new JScrollPane(imageLabel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBackground(Color.WHITE);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createEmptyPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        
        JPanel contentPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        contentPanel.setOpaque(false);
        
        JLabel iconLabel = new JLabel("\u26A0", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Arial", Font.PLAIN, 72));
        iconLabel.setForeground(new Color(241, 196, 15));
        
        JLabel messageLabel = new JLabel("No plots found", SwingConstants.CENTER);
        messageLabel.setFont(new Font("Arial", Font.BOLD, 20));
        messageLabel.setForeground(new Color(52, 73, 94));
        
        JLabel instructionLabel = new JLabel(
            "<html><center>Please generate plots first by going to:<br>" +
            "<b>Analytics → Generate Plots</b></center></html>", 
            SwingConstants.CENTER);
        instructionLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        instructionLabel.setForeground(new Color(127, 140, 141));
        
        contentPanel.add(iconLabel);
        contentPanel.add(messageLabel);
        contentPanel.add(instructionLabel);
        
        panel.add(contentPanel);
        
        return panel;
    }
    
    private JPanel createBottomPanel(int plotCount) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));
        
        // Info label
        JLabel infoLabel = new JLabel(plotCount + " plots loaded from: " + PLOTS_DIR + "/");
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        infoLabel.setForeground(new Color(127, 140, 141));
        
        // Buttons panel
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        
        JButton openFolderButton = new JButton("Open Plots Folder");
        openFolderButton.setFont(new Font("Arial", Font.PLAIN, 12));
        openFolderButton.addActionListener(e -> openPlotsFolder());
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFont(new Font("Arial", Font.PLAIN, 12));
        refreshButton.addActionListener(e -> {
            dispose();
            new PlotsViewerDialog((Frame) getParent()).setVisible(true);
        });
        
        JButton closeButton = new JButton("Close");
        closeButton.setFont(new Font("Arial", Font.PLAIN, 12));
        closeButton.addActionListener(e -> dispose());
        
        buttonsPanel.add(openFolderButton);
        buttonsPanel.add(refreshButton);
        buttonsPanel.add(closeButton);
        
        panel.add(infoLabel, BorderLayout.WEST);
        panel.add(buttonsPanel, BorderLayout.EAST);
        
        return panel;
    }
    
    private void openPlotsFolder() {
        try {
            File folder = new File(PLOTS_DIR);
            if (!folder.exists()) {
                folder.mkdirs();
            }
            
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(folder);
            } else {
                String os = System.getProperty("os.name").toLowerCase();
                if (os.contains("win")) {
                    Runtime.getRuntime().exec(new String[]{"explorer", folder.getAbsolutePath()});
                }
            }
        } catch (Exception e) {
            logger.error("Error opening plots folder", e);
            JOptionPane.showMessageDialog(this,
                "Could not open plots folder: " + PLOTS_DIR,
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Helper class to store plot information
     */
    private static class PlotInfo {
        final String filename;
        final String title;
        final String description;
        
        PlotInfo(String filename, String title, String description) {
            this.filename = filename;
            this.title = title;
            this.description = description;
        }
    }
}
