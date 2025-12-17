package com.cityinventory.ui;

import com.cityinventory.dao.ItemDao;
import com.cityinventory.dao.WarehouseStockDao;
import com.cityinventory.model.House;
import com.cityinventory.model.Item;
import com.cityinventory.model.WarehouseStock;
import com.cityinventory.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Dialog for placing orders from a house
 */
public class HouseDialog extends JDialog {
    private static final Logger logger = LoggerFactory.getLogger(HouseDialog.class);
    
    private final House house;
    private final ItemDao itemDao;
    private final WarehouseStockDao stockDao;
    private final OrderService orderService;
    
    private JComboBox<ItemWrapper> itemComboBox;
    private JSpinner quantitySpinner;
    private JTable cartTable;
    private DefaultTableModel cartModel;
    private JLabel totalLabel;
    
    private Map<Integer, Integer> cart; // itemId -> quantity

    public HouseDialog(Frame parent, House house) {
        super(parent, house.getName(), true);
        this.house = house;
        this.itemDao = new ItemDao();
        this.stockDao = new WarehouseStockDao();
        this.orderService = new OrderService();
        this.cart = new HashMap<>();
        
        initializeUI();
        loadItems();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        
        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel titleLabel = new JLabel(house.getName());
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        headerPanel.add(titleLabel, BorderLayout.NORTH);
        
        JLabel infoLabel = new JLabel("<html><b>Code:</b> " + house.getCode() + 
                                      " | <b>Address:</b> " + house.getAddress() + "</html>");
        headerPanel.add(infoLabel, BorderLayout.CENTER);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Main panel with split layout
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setResizeWeight(0.4);
        
        // Top: Item selection
        splitPane.setTopComponent(createSelectionPanel());
        
        // Bottom: Cart
        splitPane.setBottomComponent(createCartPanel());
        
        add(splitPane, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        JButton placeOrderButton = new JButton("Place Order");
        placeOrderButton.addActionListener(e -> placeOrder());
        buttonPanel.add(placeOrderButton);
        
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
        
        setSize(700, 600);
        setLocationRelativeTo(getParent());
    }

    private JPanel createSelectionPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Select Items"));
        
        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Item selection
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Item:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        itemComboBox = new JComboBox<>();
        itemComboBox.setPreferredSize(new Dimension(300, 25));
        formPanel.add(itemComboBox, gbc);
        
        // Quantity
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Quantity:"), gbc);
        
        gbc.gridx = 1;
        quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10000, 1));
        quantitySpinner.setPreferredSize(new Dimension(100, 25));
        formPanel.add(quantitySpinner, gbc);
        
        // Add to cart button
        gbc.gridx = 2;
        JButton addButton = new JButton("Add to Cart");
        addButton.addActionListener(e -> addToCart());
        formPanel.add(addButton, gbc);
        
        panel.add(formPanel, BorderLayout.NORTH);
        
        // Available stock info
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoPanel.add(new JLabel("Select items from your assigned warehouse's available stock"));
        panel.add(infoPanel, BorderLayout.SOUTH);
        
        return panel;
    }

    private JPanel createCartPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Shopping Cart"));
        
        // Cart table
        String[] columns = {"Item", "Quantity", "Action"};
        cartModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 2; // Only action column is editable
            }
        };
        
        cartTable = new JTable(cartModel);
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        cartTable.getTableHeader().setReorderingAllowed(false);
        
        // Add remove button column
        cartTable.getColumn("Action").setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {
            JButton button = new JButton("Remove");
            return button;
        });
        
        cartTable.getColumn("Action").setCellEditor(new ButtonEditor(new JCheckBox()));
        
        JScrollPane scrollPane = new JScrollPane(cartTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Total panel
        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalPanel.add(new JLabel("Total Items:"));
        totalLabel = new JLabel("0");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 14));
        totalPanel.add(totalLabel);
        
        panel.add(totalPanel, BorderLayout.SOUTH);
        
        return panel;
    }

    private void loadItems() {
        try {
            List<Item> items = itemDao.getAllItems();
            List<WarehouseStock> stocks = stockDao.getStockByWarehouse(house.getWarehouseId());
            
            itemComboBox.removeAllItems();
            
            for (Item item : items) {
                // Find stock for this item
                WarehouseStock stock = stocks.stream()
                    .filter(s -> s.getItemId() == item.getId())
                    .findFirst()
                    .orElse(null);
                
                if (stock != null && stock.getAvailable() > 0) {
                    itemComboBox.addItem(new ItemWrapper(item, stock.getAvailable()));
                }
            }
            
            logger.debug("Loaded {} available items", itemComboBox.getItemCount());
        } catch (SQLException e) {
            logger.error("Error loading items", e);
            JOptionPane.showMessageDialog(this, 
                "Error loading items: " + e.getMessage(),
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addToCart() {
        ItemWrapper selectedItem = (ItemWrapper) itemComboBox.getSelectedItem();
        if (selectedItem == null) {
            JOptionPane.showMessageDialog(this, 
                "Please select an item",
                "No Item Selected", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int quantity = (Integer) quantitySpinner.getValue();
        int itemId = selectedItem.getItem().getId();
        
        // Check if quantity exceeds available stock
        if (quantity > selectedItem.getAvailableStock()) {
            JOptionPane.showMessageDialog(this, 
                "Requested quantity exceeds available stock (" + selectedItem.getAvailableStock() + ")",
                "Insufficient Stock", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Add to cart or update existing quantity
        cart.put(itemId, cart.getOrDefault(itemId, 0) + quantity);
        
        updateCartDisplay();
        quantitySpinner.setValue(1); // Reset quantity
        
        logger.debug("Added {} units of item {} to cart", quantity, itemId);
    }

    private void updateCartDisplay() {
        cartModel.setRowCount(0);
        int totalQty = 0;
        
        try {
            List<Item> items = itemDao.getAllItems();
            
            for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
                int itemId = entry.getKey();
                int quantity = entry.getValue();
                
                Item item = items.stream()
                    .filter(i -> i.getId() == itemId)
                    .findFirst()
                    .orElse(null);
                
                if (item != null) {
                    cartModel.addRow(new Object[]{
                        item.getName() + " (" + item.getSku() + ")",
                        quantity,
                        "Remove"
                    });
                    totalQty += quantity;
                }
            }
            
            totalLabel.setText(String.valueOf(totalQty));
        } catch (SQLException e) {
            logger.error("Error updating cart display", e);
        }
    }

    private void removeFromCart(int row) {
        try {
            List<Item> items = itemDao.getAllItems();
            int index = 0;
            
            for (Integer itemId : cart.keySet()) {
                if (index == row) {
                    cart.remove(itemId);
                    updateCartDisplay();
                    logger.debug("Removed item {} from cart", itemId);
                    break;
                }
                index++;
            }
        } catch (SQLException e) {
            logger.error("Error removing from cart", e);
        }
    }

    private void placeOrder() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Cart is empty. Please add items before placing an order.",
                "Empty Cart", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Place order with " + cart.size() + " item(s)?",
            "Confirm Order", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int orderId = orderService.placeOrder(house.getId(), cart, null);
                
                JOptionPane.showMessageDialog(this, 
                    "Order #" + orderId + " placed successfully!",
                    "Order Placed", 
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Clear cart and refresh
                cart.clear();
                updateCartDisplay();
                loadItems(); // Refresh available stock
                
                logger.info("Order {} placed successfully from house {}", orderId, house.getId());
            } catch (IllegalStateException e) {
                logger.error("Insufficient stock", e);
                JOptionPane.showMessageDialog(this, 
                    e.getMessage(),
                    "Insufficient Stock", 
                    JOptionPane.ERROR_MESSAGE);
            } catch (SQLException e) {
                logger.error("Error placing order", e);
                JOptionPane.showMessageDialog(this, 
                    "Error placing order: " + e.getMessage(),
                    "Database Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Wrapper class for items with available stock info
     */
    private static class ItemWrapper {
        private final Item item;
        private final int availableStock;

        public ItemWrapper(Item item, int availableStock) {
            this.item = item;
            this.availableStock = availableStock;
        }

        public Item getItem() {
            return item;
        }

        public int getAvailableStock() {
            return availableStock;
        }

        @Override
        public String toString() {
            return item.getName() + " (" + item.getSku() + ") - Available: " + availableStock;
        }
    }

    /**
     * Button editor for table cells
     */
    private class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private int row;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton("Remove");
            button.addActionListener(e -> {
                fireEditingStopped();
                removeFromCart(row);
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            this.row = row;
            return button;
        }
    }
}
