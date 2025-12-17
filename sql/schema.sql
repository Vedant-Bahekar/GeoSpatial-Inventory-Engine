-- City Inventory Map Database Schema

DROP DATABASE IF EXISTS city_inventory_db;
CREATE DATABASE city_inventory_db;
USE city_inventory_db;

-- Area table
CREATE TABLE Area (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL UNIQUE
);

-- Warehouse table
CREATE TABLE Warehouse (
    id INT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    area_id INT NOT NULL,
    address VARCHAR(255),
    grid_row INT NOT NULL,
    grid_col INT NOT NULL,
    FOREIGN KEY (area_id) REFERENCES Area(id)
);

-- House table
CREATE TABLE House (
    id INT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    area_id INT NOT NULL,
    warehouse_id INT NOT NULL,
    address VARCHAR(255),
    grid_row INT NOT NULL,
    grid_col INT NOT NULL,
    FOREIGN KEY (area_id) REFERENCES Area(id),
    FOREIGN KEY (warehouse_id) REFERENCES Warehouse(id)
);

-- Item table
CREATE TABLE Item (
    id INT PRIMARY KEY AUTO_INCREMENT,
    sku VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    unit VARCHAR(20) NOT NULL,
    reorder_point INT NOT NULL DEFAULT 100,
    reorder_qty INT NOT NULL DEFAULT 500
);

-- WarehouseStock table
CREATE TABLE WarehouseStock (
    warehouse_id INT NOT NULL,
    item_id INT NOT NULL,
    on_hand INT NOT NULL DEFAULT 0,
    reserved INT NOT NULL DEFAULT 0,
    PRIMARY KEY (warehouse_id, item_id),
    FOREIGN KEY (warehouse_id) REFERENCES Warehouse(id),
    FOREIGN KEY (item_id) REFERENCES Item(id)
);

-- Orders table
CREATE TABLE Orders (
    id INT PRIMARY KEY AUTO_INCREMENT,
    house_id INT NOT NULL,
    warehouse_id INT NOT NULL,
    order_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    event_tag VARCHAR(50),
    total_qty INT NOT NULL,
    FOREIGN KEY (house_id) REFERENCES House(id),
    FOREIGN KEY (warehouse_id) REFERENCES Warehouse(id)
);

-- OrderItems table
CREATE TABLE OrderItems (
    id INT PRIMARY KEY AUTO_INCREMENT,
    order_id INT NOT NULL,
    item_id INT NOT NULL,
    quantity INT NOT NULL,
    FOREIGN KEY (order_id) REFERENCES Orders(id),
    FOREIGN KEY (item_id) REFERENCES Item(id)
);

-- Event table
CREATE TABLE Event (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    area_id INT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    multiplier_min DOUBLE NOT NULL DEFAULT 1.5,
    multiplier_max DOUBLE NOT NULL DEFAULT 1.8,
    FOREIGN KEY (area_id) REFERENCES Area(id)
);

-- DemandSignal table
CREATE TABLE DemandSignal (
    area_id INT NOT NULL,
    date DATE NOT NULL,
    item_id INT NOT NULL,
    qty INT NOT NULL,
    PRIMARY KEY (area_id, date, item_id),
    FOREIGN KEY (area_id) REFERENCES Area(id),
    FOREIGN KEY (item_id) REFERENCES Item(id)
);

-- Config table
CREATE TABLE Config (
    config_key VARCHAR(100) PRIMARY KEY,
    config_value VARCHAR(255) NOT NULL
);

-- Create indexes for better performance
CREATE INDEX idx_orders_warehouse ON Orders(warehouse_id);
CREATE INDEX idx_orders_house ON Orders(house_id);
CREATE INDEX idx_orders_date ON Orders(order_date);
CREATE INDEX idx_event_dates ON Event(area_id, start_date, end_date);
CREATE INDEX idx_demand_date ON DemandSignal(area_id, date);
