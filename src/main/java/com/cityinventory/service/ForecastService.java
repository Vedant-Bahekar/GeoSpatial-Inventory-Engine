package com.cityinventory.service;

import com.cityinventory.dao.DemandSignalDao;
import com.cityinventory.dao.EventDao;
import com.cityinventory.dao.ItemDao;
import com.cityinventory.db.Db;
import com.cityinventory.model.Event;
import com.cityinventory.model.ForecastResult;
import com.cityinventory.model.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Service for forecasting inventory demand using deterministic multipliers
 */
public class ForecastService {
    private static final Logger logger = LoggerFactory.getLogger(ForecastService.class);
    
    private final DemandSignalDao demandSignalDao;
    private final EventDao eventDao;
    private final ItemDao itemDao;
    
    // Default multiplier ranges
    private static final double NORMAL_MIN = 1.0;
    private static final double NORMAL_MAX = 1.2;
    private static final double EVENT_MIN = 1.5;
    private static final double EVENT_MAX = 1.8;

    public ForecastService() {
        this.demandSignalDao = new DemandSignalDao();
        this.eventDao = new EventDao();
        this.itemDao = new ItemDao();
    }

    /**
     * Generate forecast for a warehouse's area
     * 
     * @param areaId The area ID
     * @param forecastDays Number of days to forecast
     * @param historyDays Number of historical days to use for base demand
     * @return List of forecast results
     */
    public List<ForecastResult> generateForecast(int areaId, int forecastDays, int historyDays) throws SQLException {
        return generateForecast(areaId, forecastDays, historyDays, "Normal");
    }

    /**
     * Generate forecast for a warehouse's area with week type selection
     * 
     * @param areaId The area ID
     * @param forecastDays Number of days to forecast
     * @param historyDays Number of historical days to use for base demand
     * @param weekType The type of week ("Normal" or "Festival")
     * @return List of forecast results
     */
    public List<ForecastResult> generateForecast(int areaId, int forecastDays, int historyDays, String weekType) throws SQLException {
        List<ForecastResult> forecasts = new ArrayList<>();
        
        // Determine multiplier range based on week type
        double multiplierMin;
        double multiplierMax;
        
        if ("Festival".equalsIgnoreCase(weekType)) {
            multiplierMin = EVENT_MIN;
            multiplierMax = EVENT_MAX;
        } else {
            multiplierMin = NORMAL_MIN;
            multiplierMax = NORMAL_MAX;
        }
        
        // Get average historical demand per item
        Map<Integer, Double> avgDemand = demandSignalDao.getAverageDemand(areaId, historyDays);
        
        // Get all items
        List<Item> items = itemDao.getAllItems();
        
        // Generate forecast for each day
        LocalDate startDate = LocalDate.now().plusDays(1);
        for (int day = 0; day < forecastDays; day++) {
            LocalDate forecastDate = startDate.plusDays(day);
            
            // Check if there's an event on this date
            Event event = eventDao.getEventForDate(areaId, forecastDate);
            
            // Generate forecast for each item
            for (Item item : items) {
                ForecastResult result = new ForecastResult();
                result.setDate(forecastDate);
                result.setItemId(item.getId());
                result.setItemName(item.getName());
                
                // Get base demand (default to 50 if no history)
                int baseDemand = avgDemand.getOrDefault(item.getId(), 50.0).intValue();
                result.setBaseDemand(baseDemand);
                
                // Set week type
                result.setWeekType(weekType);
                
                // Calculate multiplier (deterministic based on area, item, and date)
                double multiplier;
                if (event != null) {
                    // Event day - use event multiplier range
                    multiplier = getDeterministicMultiplier(
                        areaId, item.getId(), forecastDate,
                        event.getMultiplierMin(), event.getMultiplierMax()
                    );
                    result.setEventDay(true);
                    result.setEventName(event.getName());
                } else if ("Festival".equalsIgnoreCase(weekType)) {
                    // Festival week but no specific event - use festival multipliers
                    multiplier = getDeterministicMultiplier(
                        areaId, item.getId(), forecastDate,
                        multiplierMin, multiplierMax
                    );
                    result.setEventDay(false);
                    result.setEventName("Festival Week");
                } else {
                    // Normal day - use normal multiplier range
                    multiplier = getDeterministicMultiplier(
                        areaId, item.getId(), forecastDate,
                        multiplierMin, multiplierMax
                    );
                    result.setEventDay(false);
                    result.setEventName("-");
                }
                
                result.setMultiplier(multiplier);
                result.setForecastedDemand((int) Math.round(baseDemand * multiplier));
                
                forecasts.add(result);
            }
        }
        
        logger.info("Generated {} forecast entries for area {} over {} days", 
                   forecasts.size(), areaId, forecastDays);
        return forecasts;
    }

    /**
     * Generate a deterministic multiplier based on area, item, and date
     * Uses a deterministic pseudo-random algorithm for reproducibility
     * 
     * @param areaId Area identifier
     * @param itemId Item identifier
     * @param date Forecast date
     * @param min Minimum multiplier
     * @param max Maximum multiplier
     * @return Deterministic multiplier between min and max
     */
    private double getDeterministicMultiplier(int areaId, int itemId, LocalDate date, double min, double max) {
        // Create a deterministic seed from area, item, and date
        // Using prime numbers to reduce collisions
        long seed = (long) areaId * 31557600L + (long) itemId * 97L + date.toEpochDay();
        
        // Simple LCG (Linear Congruential Generator) for deterministic pseudo-random
        // Parameters from Numerical Recipes
        long a = 1664525L;
        long c = 1013904223L;
        long m = (1L << 32);
        
        long next = (a * seed + c) % m;
        
        // Normalize to [0, 1]
        double normalized = (double) next / m;
        
        // Scale to [min, max]
        double multiplier = min + (normalized * (max - min));
        
        return Math.round(multiplier * 100.0) / 100.0; // Round to 2 decimal places
    }

    /**
     * Get forecast days from config
     */
    public int getForecastDays() {
        return Db.getIntProperty("app.forecast.days", 7);
    }

    /**
     * Get history days from config
     */
    public int getHistoryDays() {
        return Db.getIntProperty("app.forecast.history.days", 30);
    }
}
