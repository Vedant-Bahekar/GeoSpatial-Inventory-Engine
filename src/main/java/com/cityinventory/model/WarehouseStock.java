package com.cityinventory.model;

public class WarehouseStock {
    private int warehouseId;
    private int itemId;
    private int onHand;
    private int reserved;

    public WarehouseStock() {}

    public WarehouseStock(int warehouseId, int itemId, int onHand, int reserved) {
        this.warehouseId = warehouseId;
        this.itemId = itemId;
        this.onHand = onHand;
        this.reserved = reserved;
    }

    public int getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(int warehouseId) {
        this.warehouseId = warehouseId;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public int getOnHand() {
        return onHand;
    }

    public void setOnHand(int onHand) {
        this.onHand = onHand;
    }

    public int getReserved() {
        return reserved;
    }

    public void setReserved(int reserved) {
        this.reserved = reserved;
    }

    public int getAvailable() {
        return onHand - reserved;
    }
}
