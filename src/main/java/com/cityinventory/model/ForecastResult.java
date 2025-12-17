package com.cityinventory.model;

import java.time.LocalDate;

public class ForecastResult {
    private LocalDate date;
    private int itemId;
    private String itemName;
    private int baseDemand;
    private double multiplier;
    private int forecastedDemand;
    private boolean isEventDay;
    private String eventName;
    private String weekType; // "Normal" or "Festival"

    public ForecastResult() {}

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public int getBaseDemand() {
        return baseDemand;
    }

    public void setBaseDemand(int baseDemand) {
        this.baseDemand = baseDemand;
    }

    public double getMultiplier() {
        return multiplier;
    }

    public void setMultiplier(double multiplier) {
        this.multiplier = multiplier;
    }

    public int getForecastedDemand() {
        return forecastedDemand;
    }

    public void setForecastedDemand(int forecastedDemand) {
        this.forecastedDemand = forecastedDemand;
    }

    public boolean isEventDay() {
        return isEventDay;
    }

    public void setEventDay(boolean eventDay) {
        isEventDay = eventDay;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public String getWeekType() {
        return weekType;
    }

    public void setWeekType(String weekType) {
        this.weekType = weekType;
    }
}
