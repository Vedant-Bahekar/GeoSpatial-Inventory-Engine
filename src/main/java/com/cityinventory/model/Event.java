package com.cityinventory.model;

import java.time.LocalDate;

public class Event {
    private int id;
    private String name;
    private int areaId;
    private LocalDate startDate;
    private LocalDate endDate;
    private double multiplierMin;
    private double multiplierMax;

    public Event() {}

    public Event(int id, String name, int areaId, LocalDate startDate, LocalDate endDate, double multiplierMin, double multiplierMax) {
        this.id = id;
        this.name = name;
        this.areaId = areaId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.multiplierMin = multiplierMin;
        this.multiplierMax = multiplierMax;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAreaId() {
        return areaId;
    }

    public void setAreaId(int areaId) {
        this.areaId = areaId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public double getMultiplierMin() {
        return multiplierMin;
    }

    public void setMultiplierMin(double multiplierMin) {
        this.multiplierMin = multiplierMin;
    }

    public double getMultiplierMax() {
        return multiplierMax;
    }

    public void setMultiplierMax(double multiplierMax) {
        this.multiplierMax = multiplierMax;
    }
}
