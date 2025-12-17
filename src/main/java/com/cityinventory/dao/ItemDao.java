package com.cityinventory.dao;

import com.cityinventory.db.Db;
import com.cityinventory.model.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ItemDao {
    private static final Logger logger = LoggerFactory.getLogger(ItemDao.class);

    public List<Item> getAllItems() throws SQLException {
        List<Item> items = new ArrayList<>();
        String sql = "SELECT id, sku, name, unit, reorder_point, reorder_qty FROM Item";
        
        try (Connection conn = Db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Item item = new Item(
                    rs.getInt("id"),
                    rs.getString("sku"),
                    rs.getString("name"),
                    rs.getString("unit"),
                    rs.getInt("reorder_point"),
                    rs.getInt("reorder_qty")
                );
                items.add(item);
            }
        }
        
        logger.debug("Retrieved {} items", items.size());
        return items;
    }

    public Item getItemById(int id) throws SQLException {
        String sql = "SELECT id, sku, name, unit, reorder_point, reorder_qty FROM Item WHERE id = ?";
        
        try (Connection conn = Db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Item(
                        rs.getInt("id"),
                        rs.getString("sku"),
                        rs.getString("name"),
                        rs.getString("unit"),
                        rs.getInt("reorder_point"),
                        rs.getInt("reorder_qty")
                    );
                }
            }
        }
        
        return null;
    }
}
