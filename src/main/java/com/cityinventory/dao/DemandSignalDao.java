package com.cityinventory.dao;

import com.cityinventory.db.Db;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class DemandSignalDao {
    private static final Logger logger = LoggerFactory.getLogger(DemandSignalDao.class);

    public Map<Integer, Double> getAverageDemand(int areaId, int historyDays) throws SQLException {
        Map<Integer, Double> avgDemand = new HashMap<>();
        String sql = "SELECT item_id, AVG(qty) as avg_qty " +
                    "FROM DemandSignal " +
                    "WHERE area_id = ? AND date >= DATE_SUB(CURDATE(), INTERVAL ? DAY) " +
                    "GROUP BY item_id";
        
        try (Connection conn = Db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, areaId);
            stmt.setInt(2, historyDays);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    avgDemand.put(rs.getInt("item_id"), rs.getDouble("avg_qty"));
                }
            }
        }
        
        logger.debug("Retrieved average demand for {} items in area {}", avgDemand.size(), areaId);
        return avgDemand;
    }

    public void recordDemand(int areaId, LocalDate date, int itemId, int quantity) throws SQLException {
        String sql = "INSERT INTO DemandSignal (area_id, date, item_id, qty) " +
                    "VALUES (?, ?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE qty = qty + ?";
        
        try (Connection conn = Db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, areaId);
            stmt.setDate(2, Date.valueOf(date));
            stmt.setInt(3, itemId);
            stmt.setInt(4, quantity);
            stmt.setInt(5, quantity);
            
            stmt.executeUpdate();
            logger.debug("Recorded demand signal for area {} item {} on {}: {}", areaId, itemId, date, quantity);
        }
    }
}
