package com.cityinventory.model;

public class Warehouse {
    private int id;
    private String code;
    private String name;
    private int areaId;
    private String address;
    private int gridRow;
    private int gridCol;

    public Warehouse() {}

    public Warehouse(int id, String code, String name, int areaId, String address, int gridRow, int gridCol) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.areaId = areaId;
        this.address = address;
        this.gridRow = gridRow;
        this.gridCol = gridCol;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public int getGridRow() {
        return gridRow;
    }

    public void setGridRow(int gridRow) {
        this.gridRow = gridRow;
    }

    public int getGridCol() {
        return gridCol;
    }

    public void setGridCol(int gridCol) {
        this.gridCol = gridCol;
    }

    @Override
    public String toString() {
        return name + " (" + code + ")";
    }
}
