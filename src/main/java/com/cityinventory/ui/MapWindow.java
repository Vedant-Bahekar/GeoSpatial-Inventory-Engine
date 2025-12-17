package com.cityinventory.ui;

import com.cityinventory.dao.HouseDao;
import com.cityinventory.dao.WarehouseDao;
import com.cityinventory.db.Db;
import com.cityinventory.model.House;
import com.cityinventory.model.Warehouse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Main map window displaying the grid of houses and warehouses
 */
public class MapWindow extends JFrame {
    private static final Logger logger = LoggerFactory.getLogger(MapWindow.class);

    private static final int CELL_SIZE = 60;
    private static final Color WAREHOUSE_COLOR = new Color(52, 152, 219); // Blue
    private static final Color HOUSE_COLOR = new Color(46, 204, 113); // Green
    private static final Color EMPTY_COLOR = new Color(236, 240, 241); // Light gray

    private final int rows;
    private final int cols;
    private final WarehouseDao warehouseDao;
    private final HouseDao houseDao;

    private JPanel mapPanel;
    private JTextField searchField;
    private JComboBox<String> filterCombo;
    private GridCell[][] gridCells;

    public MapWindow() {
        this.rows = Db.getIntProperty("app.map.rows", 12);
        this.cols = Db.getIntProperty("app.map.cols", 18);
        this.warehouseDao = new WarehouseDao();
        this.houseDao = new HouseDao();
        this.gridCells = new GridCell[rows][cols];

        initializeUI();
        loadMapData();
    }

    private void initializeUI() {
        setTitle("City Inventory Map");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Menu bar
        createMenuBar();

        // Top panel with search and filter
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        topPanel.add(new JLabel("Search:"));
        searchField = new JTextField(20);
        searchField.addActionListener(e -> applyFilter());
        topPanel.add(searchField);

        topPanel.add(new JLabel("Filter:"));
        filterCombo = new JComboBox<>(new String[] { "All", "Houses", "Warehouses" });
        filterCombo.addActionListener(e -> applyFilter());
        topPanel.add(filterCombo);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadMapData());
        topPanel.add(refreshButton);

        add(topPanel, BorderLayout.NORTH);

        // Map panel with grid
        mapPanel = new JPanel(new GridLayout(rows, cols, 2, 2));
        mapPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mapPanel.setBackground(Color.WHITE);

        // Initialize grid cells
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                GridCell cell = new GridCell(row, col);
                gridCells[row][col] = cell;
                mapPanel.add(cell);
            }
        }

        JScrollPane scrollPane = new JScrollPane(mapPanel);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom panel with legend
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        bottomPanel.add(createLegendItem("Warehouse", WAREHOUSE_COLOR));
        bottomPanel.add(createLegendItem("House", HOUSE_COLOR));
        bottomPanel.add(createLegendItem("Empty", EMPTY_COLOR));
        add(bottomPanel, BorderLayout.SOUTH);

        setSize(cols * CELL_SIZE + 100, rows * CELL_SIZE + 200);
        setLocationRelativeTo(null);
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // File menu
        JMenu fileMenu = new JMenu("File");

        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);

        // Analytics menu
        JMenu analyticsMenu = new JMenu("Analytics");

        JMenuItem exportCSVItem = new JMenuItem("Export CSV Data");
        exportCSVItem.addActionListener(e -> runPythonExport());
        analyticsMenu.add(exportCSVItem);

        JMenuItem generatePlotsItem = new JMenuItem("Generate Plots");
        generatePlotsItem.addActionListener(e -> runPythonPlots());
        analyticsMenu.add(generatePlotsItem);

        analyticsMenu.addSeparator();

        JMenuItem runAllItem = new JMenuItem("Export & Generate All");
        runAllItem.addActionListener(e -> runPythonAll());
        analyticsMenu.add(runAllItem);

        analyticsMenu.addSeparator();

        JMenuItem viewPlotsItem = new JMenuItem("View Plots Dashboard");
        viewPlotsItem.addActionListener(e -> openPlotsViewer());
        analyticsMenu.add(viewPlotsItem);

        analyticsMenu.addSeparator();

        JMenuItem openExportsItem = new JMenuItem("Open Exports Folder");
        openExportsItem.addActionListener(e -> openFolder("python/exports"));
        analyticsMenu.add(openExportsItem);

        JMenuItem openPlotsItem = new JMenuItem("Open Plots Folder");
        openPlotsItem.addActionListener(e -> openFolder("python/plots"));
        analyticsMenu.add(openPlotsItem);

        // Help menu
        JMenu helpMenu = new JMenu("Help");

        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(analyticsMenu);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    private void runPythonExport() {
        runPythonScript("export_csv.py", "CSV Export", "Exporting data to CSV files...");
    }

    private void runPythonPlots() {
        runPythonScript("generate_plots.py", "Generate Plots", "Generating visualization plots...");
    }

    private void runPythonAll() {
        runPythonScript("run_all.py", "Export & Generate All", "Exporting CSV and generating plots...");
    }

    private void runPythonScript(String scriptName, String title, String message) {
        // Show progress dialog
        JDialog progressDialog = new JDialog(this, title, true);
        progressDialog.setLayout(new BorderLayout(10, 10));
        progressDialog.setSize(400, 150);
        progressDialog.setLocationRelativeTo(this);

        JLabel messageLabel = new JLabel(message, SwingConstants.CENTER);
        messageLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        progressDialog.add(messageLabel, BorderLayout.CENTER);

        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        progressDialog.add(progressBar, BorderLayout.SOUTH);

        // Run Python script in background thread
        SwingWorker<Integer, Void> worker = new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws Exception {
                try {
                    String pythonCmd = "python";
                    // Try python3 if python doesn't work
                    try {
                        String[] command = {"python", "--version"};
                        Process testProcess = Runtime.getRuntime().exec(command);
                        testProcess.waitFor();
                        if (testProcess.exitValue() != 0) {
                            pythonCmd = "python3";
                        }
                    } catch (Exception e) {
                        pythonCmd = "python3";
                    }

                    String[] command = { pythonCmd, "python/" + scriptName };
                    ProcessBuilder pb = new ProcessBuilder(command);
                    pb.directory(new java.io.File(System.getProperty("user.dir")));
                    pb.redirectErrorStream(true);
                    Process process = pb.start();

                    // Capture output for logging
                    java.io.BufferedReader reader = new java.io.BufferedReader(
                            new java.io.InputStreamReader(process.getInputStream()));
                    String line;
                    StringBuilder output = new StringBuilder();
                    while ((line = reader.readLine()) != null) {
                        output.append(line).append("\n");
                        logger.info("Python: {}", line);
                    }

                    // Wait for completion
                    int exitCode = process.waitFor();
                    if (exitCode != 0) {
                        logger.error("Python script failed with exit code: {}\nOutput:\n{}", exitCode, output);
                    }
                    return exitCode;
                } catch (Exception e) {
                    logger.error("Error running Python script", e);
                    throw e;
                }
            }

            @Override
            protected void done() {
                progressDialog.dispose();
                try {
                    int exitCode = get();
                    if (exitCode == 0) {
                        // Check if this was a plot generation script
                        boolean isPlotsScript = scriptName.contains("plot") || scriptName.contains("run_all");
                        
                        if (isPlotsScript) {
                            int choice = JOptionPane.showConfirmDialog(MapWindow.this,
                                    "Analytics completed successfully!\n\n" +
                                            "CSV files: python/exports/\n" +
                                            "Plots: python/plots/\n\n" +
                                            "Would you like to view the plots dashboard?",
                                    "Success",
                                    JOptionPane.YES_NO_OPTION,
                                    JOptionPane.INFORMATION_MESSAGE);
                            
                            if (choice == JOptionPane.YES_OPTION) {
                                openPlotsViewer();
                            }
                        } else {
                            JOptionPane.showMessageDialog(MapWindow.this,
                                    "Analytics completed successfully!\n\n" +
                                            "CSV files: python/exports/",
                                    "Success",
                                    JOptionPane.INFORMATION_MESSAGE);
                        }
                    } else {
                        JOptionPane.showMessageDialog(MapWindow.this,
                                "Python script completed with errors.\n" +
                                        "Exit code: " + exitCode + "\n\n" +
                                        "Please check:\n" +
                                        "1. Python is installed\n" +
                                        "2. Dependencies are installed (pip install -r requirements.txt)\n" +
                                        "3. Database password is correct in python/config.py",
                                "Warning",
                                JOptionPane.WARNING_MESSAGE);
                    }
                } catch (Exception e) {
                    logger.error("Error in Python script execution", e);
                    JOptionPane.showMessageDialog(MapWindow.this,
                            "Error running Python script:\n" + e.getMessage() + "\n\n" +
                                    "Please ensure:\n" +
                                    "1. Python is installed and in PATH\n" +
                                    "2. Run: pip install -r python/requirements.txt\n" +
                                    "3. Update password in python/config.py",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };

        worker.execute();
        progressDialog.setVisible(true);
    }

    private void openFolder(String folderPath) {
        try {
            java.io.File folder = new java.io.File(folderPath);
            if (!folder.exists()) {
                folder.mkdirs();
            }

            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(folder);
            } else {
                // Fallback for systems without Desktop support
                String os = System.getProperty("os.name").toLowerCase();
                if (os.contains("win")) {
                    String[] command = { "explorer", folder.getAbsolutePath() };
                    Runtime.getRuntime().exec(command);
                } else if (os.contains("mac")) {
                    Runtime.getRuntime().exec("open " + folder.getAbsolutePath());
                } else {
                    Runtime.getRuntime().exec("xdg-open " + folder.getAbsolutePath());
                }
            }
        } catch (Exception e) {
            logger.error("Error opening folder", e);
            JOptionPane.showMessageDialog(this,
                    "Could not open folder: " + folderPath + "\n" +
                            "Please navigate manually.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAboutDialog() {
        String message = "<html><body style='width: 300px; padding: 10px;'>" +
                "<h2>City Inventory Map</h2>" +
                "<p><b>Version:</b> 1.0.0</p>" +
                "<p><b>Description:</b> Desktop application for warehouse and house " +
                "inventory management with intelligent demand forecasting.</p>" +
                "<br>" +
                "<p><b>Features:</b></p>" +
                "<ul>" +
                "<li>Interactive map visualization</li>" +
                "<li>Warehouse inventory management</li>" +
                "<li>House ordering system</li>" +
                "<li>Demand forecasting</li>" +
                "<li>CSV export & data visualization</li>" +
                "</ul>" +
                "<br>" +
                "<p><b>Technology:</b> Java 17, Swing, MySQL, Python</p>" +
                "</body></html>";

        JOptionPane.showMessageDialog(this,
                message,
                "About City Inventory Map",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private JPanel createLegendItem(String label, Color color) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        JPanel colorBox = new JPanel();
        colorBox.setPreferredSize(new Dimension(20, 20));
        colorBox.setBackground(color);
        colorBox.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        panel.add(colorBox);
        panel.add(new JLabel(label));
        return panel;
    }

    private void loadMapData() {
        try {
            // Clear existing data
            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    gridCells[row][col].clear();
                }
            }

            // Load warehouses
            List<Warehouse> warehouses = warehouseDao.getAllWarehouses();
            for (Warehouse warehouse : warehouses) {
                int row = warehouse.getGridRow();
                int col = warehouse.getGridCol();
                if (row >= 0 && row < rows && col >= 0 && col < cols) {
                    gridCells[row][col].setWarehouse(warehouse);
                }
            }

            // Load houses
            List<House> houses = houseDao.getAllHouses();
            for (House house : houses) {
                int row = house.getGridRow();
                int col = house.getGridCol();
                if (row >= 0 && row < rows && col >= 0 && col < cols) {
                    gridCells[row][col].setHouse(house);
                }
            }

            mapPanel.revalidate();
            mapPanel.repaint();

            logger.info("Loaded {} warehouses and {} houses", warehouses.size(), houses.size());
        } catch (SQLException e) {
            logger.error("Error loading map data", e);
            JOptionPane.showMessageDialog(this,
                    "Error loading map data: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void applyFilter() {
        String searchText = searchField.getText().toLowerCase().trim();
        String filter = (String) filterCombo.getSelectedItem();

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                GridCell cell = gridCells[row][col];
                boolean visible = true;

                // Apply type filter
                if ("Houses".equals(filter) && !cell.isHouse()) {
                    visible = false;
                } else if ("Warehouses".equals(filter) && !cell.isWarehouse()) {
                    visible = false;
                }

                // Apply search filter
                if (visible && !searchText.isEmpty()) {
                    String cellText = cell.getDisplayText().toLowerCase();
                    if (!cellText.contains(searchText)) {
                        visible = false;
                    }
                }

                cell.setVisible(visible);
            }
        }

        mapPanel.revalidate();
        mapPanel.repaint();
    }

    /**
     * Grid cell representing a location on the map
     */
    private class GridCell extends JPanel {
        private final int row;
        private final int col;
        private Warehouse warehouse;
        private House house;

        public GridCell(int row, int col) {
            this.row = row;
            this.col = col;

            setPreferredSize(new Dimension(CELL_SIZE, CELL_SIZE));
            setBorder(BorderFactory.createLineBorder(Color.GRAY));
            setBackground(EMPTY_COLOR);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    handleClick();
                }
            });
        }

        public void setWarehouse(Warehouse warehouse) {
            this.warehouse = warehouse;
            this.house = null;
            setBackground(WAREHOUSE_COLOR);
            setToolTipText("<html><b>" + warehouse.getName() + "</b><br>" +
                    warehouse.getCode() + "<br>" +
                    warehouse.getAddress() + "</html>");
            repaint();
        }

        public void setHouse(House house) {
            this.house = house;
            this.warehouse = null;
            setBackground(HOUSE_COLOR);
            setToolTipText("<html><b>" + house.getName() + "</b><br>" +
                    house.getCode() + "<br>" +
                    house.getAddress() + "</html>");
            repaint();
        }

        public void clear() {
            this.warehouse = null;
            this.house = null;
            setBackground(EMPTY_COLOR);
            setToolTipText(null);
            repaint();
        }

        public boolean isWarehouse() {
            return warehouse != null;
        }

        public boolean isHouse() {
            return house != null;
        }

        public String getDisplayText() {
            if (warehouse != null) {
                return warehouse.getName() + " " + warehouse.getCode();
            } else if (house != null) {
                return house.getName() + " " + house.getCode();
            }
            return "";
        }

        private void handleClick() {
            if (warehouse != null) {
                openWarehouseDialog(warehouse);
            } else if (house != null) {
                openHouseDialog(house);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (warehouse != null) {
                // Draw warehouse icon
                g2d.setColor(Color.WHITE);
                int iconSize = 30;
                int x = (getWidth() - iconSize) / 2;
                int y = (getHeight() - iconSize) / 2 - 5;
                g2d.fillRect(x, y, iconSize, iconSize);
                g2d.setColor(Color.BLACK);
                g2d.drawRect(x, y, iconSize, iconSize);

                // Draw label
                g2d.setFont(new Font("Arial", Font.BOLD, 10));
                String code = warehouse.getCode().substring(0, Math.min(6, warehouse.getCode().length()));
                FontMetrics fm = g2d.getFontMetrics();
                int textWidth = fm.stringWidth(code);
                g2d.drawString(code, (getWidth() - textWidth) / 2, getHeight() - 10);
            } else if (house != null) {
                // Draw house icon
                g2d.setColor(Color.WHITE);
                int iconSize = 25;
                int x = (getWidth() - iconSize) / 2;
                int y = (getHeight() - iconSize) / 2 - 5;

                // Simple house shape
                int[] xPoints = { x, x + iconSize / 2, x + iconSize };
                int[] yPoints = { y + iconSize / 3, y, y + iconSize / 3 };
                g2d.fillPolygon(xPoints, yPoints, 3);
                g2d.fillRect(x, y + iconSize / 3, iconSize, iconSize * 2 / 3);

                g2d.setColor(Color.BLACK);
                g2d.drawPolygon(xPoints, yPoints, 3);
                g2d.drawRect(x, y + iconSize / 3, iconSize, iconSize * 2 / 3);

                // Draw label
                g2d.setFont(new Font("Arial", Font.PLAIN, 9));
                String code = house.getCode().substring(0, Math.min(6, house.getCode().length()));
                FontMetrics fm = g2d.getFontMetrics();
                int textWidth = fm.stringWidth(code);
                g2d.drawString(code, (getWidth() - textWidth) / 2, getHeight() - 8);
            }
        }
    }

    private void openWarehouseDialog(Warehouse warehouse) {
        SwingUtilities.invokeLater(() -> {
            WarehouseDialog dialog = new WarehouseDialog(this, warehouse);
            dialog.setVisible(true);
        });
    }

    private void openHouseDialog(House house) {
        SwingUtilities.invokeLater(() -> {
            HouseDialog dialog = new HouseDialog(this, house);
            dialog.setVisible(true);
        });
    }

    private void openPlotsViewer() {
        SwingUtilities.invokeLater(() -> {
            PlotsViewerDialog dialog = new PlotsViewerDialog(this);
            dialog.setVisible(true);
        });
    }
}
