package com.cityinventory.model;

public class Item {
    private int id;
    private String sku;
    private String name;
    private String unit;
    private int reorderPoint;
    private int reorderQty;

    public Item() {}

    public Item(int id, String sku, String name, String unit, int reorderPoint, int reorderQty) {
        this.id = id;
        this.sku = sku;
        this.name = name;
        this.unit = unit;
        this.reorderPoint = reorderPoint;
        this.reorderQty = reorderQty;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public int getReorderPoint() {
        return reorderPoint;
    }

    public void setReorderPoint(int reorderPoint) {
        this.reorderPoint = reorderPoint;
    }

    public int getReorderQty() {
        return reorderQty;
    }

    public void setReorderQty(int reorderQty) {
        this.reorderQty = reorderQty;
    }

    @Override
    public String toString() {
        return name + " (" + sku + ")";
    }
}
