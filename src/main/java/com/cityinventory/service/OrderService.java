package com.cityinventory.service;

import com.cityinventory.dao.*;
import com.cityinventory.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Service for handling order operations
 */
public class OrderService {
    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);
    
    private final OrderDao orderDao;
    private final WarehouseStockDao stockDao;
    private final DemandSignalDao demandSignalDao;
    private final HouseDao houseDao;

    public OrderService() {
        this.orderDao = new OrderDao();
        this.stockDao = new WarehouseStockDao();
        this.demandSignalDao = new DemandSignalDao();
        this.houseDao = new HouseDao();
    }

    /**
     * Place an order from a house
     * 
     * @param houseId House placing the order
     * @param items Map of item ID to quantity
     * @param eventTag Optional event tag
     * @return Order ID if successful
     * @throws SQLException If database error occurs
     * @throws IllegalStateException If insufficient stock
     */
    public int placeOrder(int houseId, Map<Integer, Integer> items, String eventTag) throws SQLException {
        // Get house to find warehouse
        House house = houseDao.getHouseById(houseId);
        if (house == null) {
            throw new IllegalArgumentException("House not found: " + houseId);
        }
        
        int warehouseId = house.getWarehouseId();
        int areaId = house.getAreaId();
        
        // Validate stock availability
        int totalQty = 0;
        for (Map.Entry<Integer, Integer> entry : items.entrySet()) {
            int itemId = entry.getKey();
            int quantity = entry.getValue();
            totalQty += quantity;
            
            WarehouseStock stock = stockDao.getStock(warehouseId, itemId);
            if (stock == null || stock.getAvailable() < quantity) {
                throw new IllegalStateException(
                    "Insufficient stock for item " + itemId + 
                    ". Available: " + (stock != null ? stock.getAvailable() : 0) + 
                    ", Requested: " + quantity
                );
            }
        }
        
        // Create order
        Order order = new Order();
        order.setHouseId(houseId);
        order.setWarehouseId(warehouseId);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("COMPLETED");
        order.setEventTag(eventTag);
        order.setTotalQty(totalQty);
        
        int orderId = orderDao.createOrder(order);
        
        // Create order items and update stock
        for (Map.Entry<Integer, Integer> entry : items.entrySet()) {
            int itemId = entry.getKey();
            int quantity = entry.getValue();
            
            // Create order item
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(orderId);
            orderItem.setItemId(itemId);
            orderItem.setQuantity(quantity);
            orderDao.createOrderItem(orderItem);
            
            // Decrement warehouse stock
            boolean updated = stockDao.decrementStock(warehouseId, itemId, quantity);
            if (!updated) {
                throw new SQLException("Failed to update stock for item " + itemId);
            }
            
            // Record demand signal
            demandSignalDao.recordDemand(areaId, LocalDateTime.now().toLocalDate(), itemId, quantity);
        }
        
        logger.info("Order {} placed successfully for house {} with {} items", orderId, houseId, items.size());
        return orderId;
    }

    /**
     * Get orders for a warehouse
     */
    public List<Order> getWarehouseOrders(int warehouseId) throws SQLException {
        return orderDao.getOrdersByWarehouse(warehouseId);
    }

    /**
     * Get items for an order
     */
    public List<OrderItem> getOrderItems(int orderId) throws SQLException {
        return orderDao.getOrderItems(orderId);
    }
}
