package com.cityinventory.dao;

import com.cityinventory.db.Db;
import com.cityinventory.model.Event;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EventDao {
    private static final Logger logger = LoggerFactory.getLogger(EventDao.class);

    public List<Event> getEventsByArea(int areaId) throws SQLException {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT id, name, area_id, start_date, end_date, multiplier_min, multiplier_max " +
                    "FROM Event WHERE area_id = ? ORDER BY start_date";
        
        try (Connection conn = Db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, areaId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Event event = new Event(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("area_id"),
                        rs.getDate("start_date").toLocalDate(),
                        rs.getDate("end_date").toLocalDate(),
                        rs.getDouble("multiplier_min"),
                        rs.getDouble("multiplier_max")
                    );
                    events.add(event);
                }
            }
        }
        
        logger.debug("Retrieved {} events for area {}", events.size(), areaId);
        return events;
    }

    public Event getEventForDate(int areaId, LocalDate date) throws SQLException {
        String sql = "SELECT id, name, area_id, start_date, end_date, multiplier_min, multiplier_max " +
                    "FROM Event WHERE area_id = ? AND ? BETWEEN start_date AND end_date LIMIT 1";
        
        try (Connection conn = Db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, areaId);
            stmt.setDate(2, Date.valueOf(date));
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Event(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("area_id"),
                        rs.getDate("start_date").toLocalDate(),
                        rs.getDate("end_date").toLocalDate(),
                        rs.getDouble("multiplier_min"),
                        rs.getDouble("multiplier_max")
                    );
                }
            }
        }
        
        return null;
    }

    public void createEvent(Event event) throws SQLException {
        String sql = "INSERT INTO Event (name, area_id, start_date, end_date, multiplier_min, multiplier_max) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = Db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, event.getName());
            stmt.setInt(2, event.getAreaId());
            stmt.setDate(3, Date.valueOf(event.getStartDate()));
            stmt.setDate(4, Date.valueOf(event.getEndDate()));
            stmt.setDouble(5, event.getMultiplierMin());
            stmt.setDouble(6, event.getMultiplierMax());
            
            stmt.executeUpdate();
            logger.info("Created event: {}", event.getName());
        }
    }
}
