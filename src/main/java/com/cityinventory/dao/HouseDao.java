package com.cityinventory.dao;

import com.cityinventory.db.Db;
import com.cityinventory.model.House;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HouseDao {
    private static final Logger logger = LoggerFactory.getLogger(HouseDao.class);

    public List<House> getAllHouses() throws SQLException {
        List<House> houses = new ArrayList<>();
        String sql = "SELECT id, code, name, area_id, warehouse_id, address, grid_row, grid_col FROM House";
        
        try (Connection conn = Db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                House house = new House(
                    rs.getInt("id"),
                    rs.getString("code"),
                    rs.getString("name"),
                    rs.getInt("area_id"),
                    rs.getInt("warehouse_id"),
                    rs.getString("address"),
                    rs.getInt("grid_row"),
                    rs.getInt("grid_col")
                );
                houses.add(house);
            }
        }
        
        logger.debug("Retrieved {} houses", houses.size());
        return houses;
    }

    public House getHouseById(int id) throws SQLException {
        String sql = "SELECT id, code, name, area_id, warehouse_id, address, grid_row, grid_col FROM House WHERE id = ?";
        
        try (Connection conn = Db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new House(
                        rs.getInt("id"),
                        rs.getString("code"),
                        rs.getString("name"),
                        rs.getInt("area_id"),
                        rs.getInt("warehouse_id"),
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
