package com.cityinventory.dao;

import com.cityinventory.db.Db;
import com.cityinventory.model.Warehouse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WarehouseDao {
    private static final Logger logger = LoggerFactory.getLogger(WarehouseDao.class);

    public List<Warehouse> getAllWarehouses() throws SQLException {
        List<Warehouse> warehouses = new ArrayList<>();
        String sql = "SELECT id, code, name, area_id, address, grid_row, grid_col FROM Warehouse";
        
        try (Connection conn = Db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Warehouse warehouse = new Warehouse(
                    rs.getInt("id"),
                    rs.getString("code"),
                    rs.getString("name"),
                    rs.getInt("area_id"),
                    rs.getString("address"),
                    rs.getInt("grid_row"),
                    rs.getInt("grid_col")
                );
                warehouses.add(warehouse);
            }
        }
        
        logger.debug("Retrieved {} warehouses", warehouses.size());
        return warehouses;
    }

    public Warehouse getWarehouseById(int id) throws SQLException {
        String sql = "SELECT id, code, name, area_id, address, grid_row, grid_col FROM Warehouse WHERE id = ?";
        
        try (Connection conn = Db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Warehouse(
                        rs.getInt("id"),
                        rs.getString("code"),
                        rs.getString("name"),
                        rs.getInt("area_id"),
                        rs.getString("address"),
                        rs.getInt("grid_row"),
                        rs.getInt("grid_col")
                    );
                }
            }
        }
        
        return null;
    }
}
