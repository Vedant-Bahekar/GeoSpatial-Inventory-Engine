package com.cityinventory.model;

import java.time.LocalDateTime;

public class Order {
    private int id;
    private int houseId;
    private int warehouseId;
    private LocalDateTime orderDate;
    private String status;
    private String eventTag;
    private int totalQty;

    public Order() {}

    public Order(int id, int houseId, int warehouseId, LocalDateTime orderDate, String status, String eventTag, int totalQty) {
        this.id = id;
        this.houseId = houseId;
        this.warehouseId = warehouseId;
        this.orderDate = orderDate;
        this.status = status;
        this.eventTag = eventTag;
        this.totalQty = totalQty;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getHouseId() {
        return houseId;
    }

    public void setHouseId(int houseId) {
        this.houseId = houseId;
    }

    public int getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(int warehouseId) {
        this.warehouseId = warehouseId;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getEventTag() {
        return eventTag;
    }

    public void setEventTag(String eventTag) {
        this.eventTag = eventTag;
    }

    public int getTotalQty() {
        return totalQty;
    }

    public void setTotalQty(int totalQty) {
        this.totalQty = totalQty;
    }
}
