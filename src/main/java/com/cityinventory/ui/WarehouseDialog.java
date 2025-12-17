package com.cityinventory.ui;

import com.cityinventory.dao.*;
import com.cityinventory.model.*;
import com.cityinventory.service.ForecastService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Dialog showing warehouse inventory, orders, and forecast
 */
public class WarehouseDialog extends JDialog {
    private static final Logger logger = LoggerFactory.getLogger(WarehouseDialog.class);
    
    private final Warehouse warehouse;
    private final WarehouseStockDao stockDao;
    private final ItemDao itemDao;
    private final OrderDao orderDao;
    private final ForecastService forecastService;
    
    private JTabbedPane tabbedPane;
    private JComboBox<String> weekTypeComboBox;

    public WarehouseDialog(Frame parent, Warehouse warehouse) {
        super(parent, warehouse.getName(), true);
        this.warehouse = warehouse;
        this.stockDao = new WarehouseStockDao();
        this.itemDao = new ItemDao();
        this.orderDao = new OrderDao();
        this.forecastService = new ForecastService();
        
        initializeUI();
        loadData();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        
        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel titleLabel = new JLabel(warehouse.getName());
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        headerPanel.add(titleLabel, BorderLayout.NORTH);
        
        JLabel infoLabel = new JLabel("<html><b>Code:</b> " + warehouse.getCode() + 
                                      " | <b>Address:</b> " + warehouse.getAddress() + "</html>");
        headerPanel.add(infoLabel, BorderLayout.CENTER);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Tabbed pane
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Inventory", createInventoryPanel());
        tabbedPane.addTab("Orders", createOrdersPanel());
        tabbedPane.addTab("Forecast", createForecastPanel());
        
        add(tabbedPane, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
        
        setSize(900, 600);
        setLocationRelativeTo(getParent());
    }

    private JPanel createInventoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Table
        String[] columns = {"SKU", "Item Name", "Unit", "On Hand", "Reserved", "Available", "Reorder Point"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Store table for later use
        panel.putClientProperty("table", table);
        panel.putClientProperty("model", model);
        
        return panel;
    }

    private JPanel createOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Table
        String[] columns = {"Order ID", "House ID", "Order Date", "Status", "Event Tag", "Total Qty"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Store table for later use
        panel.putClientProperty("table", table);
        panel.putClientProperty("model", model);
        
        return panel;
    }

    private JPanel createForecastPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Top panel with info and week type selector
        JPanel topPanel = new JPanel(new BorderLayout());
        
        // Info panel
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoPanel.add(new JLabel("Forecast for next 7 days based on historical demand and events"));
        topPanel.add(infoPanel, BorderLayout.WEST);
        
        // Week type selector panel
        JPanel weekTypePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        weekTypePanel.add(new JLabel("Week Type:"));
        weekTypeComboBox = new JComboBox<>(new String[]{"Normal", "Festival"});
        weekTypeComboBox.addActionListener(e -> loadForecast());
        weekTypePanel.add(weekTypeComboBox);
        topPanel.add(weekTypePanel, BorderLayout.EAST);
        
        panel.add(topPanel, BorderLayout.NORTH);
        
        // Table
        String[] columns = {"Date", "Item", "Base Demand", "Multiplier", "Forecasted", "Event"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Store table for later use
        panel.putClientProperty("table", table);
        panel.putClientProperty("model", model);
        
        return panel;
    }

    private void loadData() {
        loadInventory();
        loadOrders();
        loadForecast();
    }

    private void loadInventory() {
        try {
            JPanel inventoryPanel = (JPanel) tabbedPane.getComponentAt(0);
            DefaultTableModel model = (DefaultTableModel) inventoryPanel.getClientProperty("model");
            model.setRowCount(0);
            
            List<WarehouseStock> stocks = stockDao.getStockByWarehouse(warehouse.getId());
            List<Item> items = itemDao.getAllItems();
            
            for (WarehouseStock stock : stocks) {
                Item item = items.stream()
                    .filter(i -> i.getId() == stock.getItemId())
                    .findFirst()
                    .orElse(null);
                
                if (item != null) {
                    model.addRow(new Object[]{
                        item.getSku(),
                        item.getName(),
                        item.getUnit(),
                        stock.getOnHand(),
                        stock.getReserved(),
                        stock.getAvailable(),
                        item.getReorderPoint()
                    });
                }
            }
            
            logger.debug("Loaded {} inventory items", stocks.size());
        } catch (SQLException e) {
            logger.error("Error loading inventory", e);
            JOptionPane.showMessageDialog(this, 
                "Error loading inventory: " + e.getMessage(),
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadOrders() {
        try {
            JPanel ordersPanel = (JPanel) tabbedPane.getComponentAt(1);
            DefaultTableModel model = (DefaultTableModel) ordersPanel.getClientProperty("model");
            model.setRowCount(0);
            
            List<Order> orders = orderDao.getOrdersByWarehouse(warehouse.getId());
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            
            for (Order order : orders) {
                model.addRow(new Object[]{
                    order.getId(),
                    order.getHouseId(),
                    order.getOrderDate().format(formatter),
                    order.getStatus(),
                    order.getEventTag() != null ? order.getEventTag() : "-",
                    order.getTotalQty()
                });
            }
            
            logger.debug("Loaded {} orders", orders.size());
        } catch (SQLException e) {
            logger.error("Error loading orders", e);
            JOptionPane.showMessageDialog(this, 
                "Error loading orders: " + e.getMessage(),
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadForecast() {
        try {
            JPanel forecastPanel = (JPanel) tabbedPane.getComponentAt(2);
            DefaultTableModel model = (DefaultTableModel) forecastPanel.getClientProperty("model");
            model.setRowCount(0);
            
            int forecastDays = forecastService.getForecastDays();
            int historyDays = forecastService.getHistoryDays();
            
            // Get selected week type
            String weekType = (String) weekTypeComboBox.getSelectedItem();
            if (weekType == null) {
                weekType = "Normal";
            }
            
            List<ForecastResult> forecasts = forecastService.generateForecast(
                warehouse.getAreaId(), forecastDays, historyDays, weekType);
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            
            for (ForecastResult forecast : forecasts) {
                model.addRow(new Object[]{
                    forecast.getDate().format(formatter),
                    forecast.getItemName(),
                    forecast.getBaseDemand(),
                    String.format("%.2f", forecast.getMultiplier()),
                    forecast.getForecastedDemand(),
                    forecast.isEventDay() ? forecast.getEventName() : "-"
                });
            }
            
            logger.debug("Loaded {} forecast entries", forecasts.size());
        } catch (SQLException e) {
            logger.error("Error loading forecast", e);
            JOptionPane.showMessageDialog(this, 
                "Error loading forecast: " + e.getMessage(),
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
}
