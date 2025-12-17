package com.cityinventory.dao;

import com.cityinventory.db.Db;
import com.cityinventory.model.WarehouseStock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WarehouseStockDao {
    private static final Logger logger = LoggerFactory.getLogger(WarehouseStockDao.class);

    public List<WarehouseStock> getStockByWarehouse(int warehouseId) throws SQLException {
        List<WarehouseStock> stocks = new ArrayList<>();
        String sql = "SELECT warehouse_id, item_id, on_hand, reserved FROM WarehouseStock WHERE warehouse_id = ?";
        
        try (Connection conn = Db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, warehouseId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    WarehouseStock stock = new WarehouseStock(
                        rs.getInt("warehouse_id"),
                        rs.getInt("item_id"),
                        rs.getInt("on_hand"),
                        rs.getInt("reserved")
                    );
                    stocks.add(stock);
                }
            }
        }
        
        logger.debug("Retrieved {} stock items for warehouse {}", stocks.size(), warehouseId);
        return stocks;
    }

    public WarehouseStock getStock(int warehouseId, int itemId) throws SQLException {
        String sql = "SELECT warehouse_id, item_id, on_hand, reserved FROM WarehouseStock WHERE warehouse_id = ? AND item_id = ?";
        
        try (Connection conn = Db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, warehouseId);
            stmt.setInt(2, itemId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new WarehouseStock(
                        rs.getInt("warehouse_id"),
                        rs.getInt("item_id"),
                        rs.getInt("on_hand"),
                        rs.getInt("reserved")
                    );
                }
            }
        }
        
        return null;
    }

    public boolean updateStock(int warehouseId, int itemId, int onHand, int reserved) throws SQLException {
        String sql = "UPDATE WarehouseStock SET on_hand = ?, reserved = ? WHERE warehouse_id = ? AND item_id = ?";
        
        try (Connection conn = Db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, onHand);
            stmt.setInt(2, reserved);
            stmt.setInt(3, warehouseId);
            stmt.setInt(4, itemId);
            
            int rowsAffected = stmt.executeUpdate();
            logger.debug("Updated stock for warehouse {} item {}: {} rows affected", warehouseId, itemId, rowsAffected);
            return rowsAffected > 0;
        }
    }

    public boolean decrementStock(int warehouseId, int itemId, int quantity) throws SQLException {
        String sql = "UPDATE WarehouseStock SET on_hand = on_hand - ? WHERE warehouse_id = ? AND item_id = ? AND on_hand >= ?";
        
        try (Connection conn = Db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, quantity);
            stmt.setInt(2, warehouseId);
            stmt.setInt(3, itemId);
            stmt.setInt(4, quantity);
            
            int rowsAffected = stmt.executeUpdate();
            logger.debug("Decremented stock for warehouse {} item {} by {}: {} rows affected", 
                        warehouseId, itemId, quantity, rowsAffected);
            return rowsAffected > 0;
        }
    }
}
