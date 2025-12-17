package com.cityinventory.dao;

import com.cityinventory.db.Db;
import com.cityinventory.model.Order;
import com.cityinventory.model.OrderItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
// import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderDao {
    private static final Logger logger = LoggerFactory.getLogger(OrderDao.class);

    public List<Order> getOrdersByWarehouse(int warehouseId) throws SQLException {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT id, house_id, warehouse_id, order_date, status, event_tag, total_qty " +
                "FROM Orders WHERE warehouse_id = ? ORDER BY order_date DESC";

        try (Connection conn = Db.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, warehouseId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Order order = new Order(
                            rs.getInt("id"),
                            rs.getInt("house_id"),
                            rs.getInt("warehouse_id"),
                            rs.getTimestamp("order_date").toLocalDateTime(),
                            rs.getString("status"),
                            rs.getString("event_tag"),
                            rs.getInt("total_qty"));
                    orders.add(order);
                }
            }
        }

        logger.debug("Retrieved {} orders for warehouse {}", orders.size(), warehouseId);
        return orders;
    }

    public int createOrder(Order order) throws SQLException {
        String sql = "INSERT INTO Orders (house_id, warehouse_id, order_date, status, event_tag, total_qty) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = Db.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, order.getHouseId());
            stmt.setInt(2, order.getWarehouseId());
            stmt.setTimestamp(3, Timestamp.valueOf(order.getOrderDate()));
            stmt.setString(4, order.getStatus());
            stmt.setString(5, order.getEventTag());
            stmt.setInt(6, order.getTotalQty());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int orderId = generatedKeys.getInt(1);
                        logger.info("Created order with ID: {}", orderId);
                        return orderId;
                    }
                }
            }
        }

        throw new SQLException("Failed to create order, no ID obtained");
    }

    public void createOrderItem(OrderItem orderItem) throws SQLException {
        String sql = "INSERT INTO OrderItems (order_id, item_id, quantity) VALUES (?, ?, ?)";

        try (Connection conn = Db.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, orderItem.getOrderId());
            stmt.setInt(2, orderItem.getItemId());
            stmt.setInt(3, orderItem.getQuantity());

            stmt.executeUpdate();
            logger.debug("Created order item for order {}", orderItem.getOrderId());
        }
    }

    public List<OrderItem> getOrderItems(int orderId) throws SQLException {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT id, order_id, item_id, quantity FROM OrderItems WHERE order_id = ?";

        try (Connection conn = Db.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, orderId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem(
                            rs.getInt("id"),
                            rs.getInt("order_id"),
                            rs.getInt("item_id"),
                            rs.getInt("quantity"));
                    items.add(item);
                }
            }
        }

        return items;
    }
}
