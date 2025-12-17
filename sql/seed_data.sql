-- Seed Data for City Inventory Map

USE city_inventory_db;

-- Insert Areas
INSERT INTO Area (name) VALUES 
('North District'),
('South District'),
('East District'),
('West District');

-- Insert Items
INSERT INTO Item (sku, name, unit, reorder_point, reorder_qty) VALUES
('RICE-001', 'Basmati Rice', 'kg', 500, 2000),
('WHEAT-001', 'Wheat Flour', 'kg', 400, 1500),
('SUGAR-001', 'White Sugar', 'kg', 300, 1000),
('OIL-001', 'Cooking Oil', 'liter', 200, 800),
('PULSE-001', 'Red Lentils', 'kg', 250, 1000),
('PULSE-002', 'Chickpeas', 'kg', 200, 800),
('SALT-001', 'Iodized Salt', 'kg', 150, 600),
('TEA-001', 'Black Tea', 'kg', 100, 400),
('MILK-001', 'Powdered Milk', 'kg', 180, 700),
('SPICE-001', 'Turmeric Powder', 'kg', 80, 300);

-- Insert Warehouses (strategically placed on grid)
INSERT INTO Warehouse (code, name, area_id, address, grid_row, grid_col) VALUES
('WH-N01', 'North Central Warehouse', 1, '123 North Ave', 2, 8),
('WH-S01', 'South Main Warehouse', 2, '456 South St', 9, 8),
('WH-E01', 'East Hub Warehouse', 3, '789 East Blvd', 5, 15),
('WH-W01', 'West Side Warehouse', 4, '321 West Rd', 5, 2);

-- Insert WarehouseStock (initial inventory)
INSERT INTO WarehouseStock (warehouse_id, item_id, on_hand, reserved) 
SELECT w.id, i.id, 5000 + (RAND() * 3000), 0
FROM Warehouse w
CROSS JOIN Item i;

-- Insert Houses (distributed across the grid)
INSERT INTO House (code, name, area_id, warehouse_id, address, grid_row, grid_col) VALUES
-- North District Houses (assigned to WH-N01, id=1)
('H-N001', 'Maple House', 1, 1, '10 Maple St', 0, 5),
('H-N002', 'Oak House', 1, 1, '12 Oak Ave', 1, 6),
('H-N003', 'Pine House', 1, 1, '14 Pine Rd', 1, 10),
('H-N004', 'Birch House', 1, 1, '16 Birch Ln', 2, 4),
('H-N005', 'Cedar House', 1, 1, '18 Cedar Dr', 3, 7),
('H-N006', 'Elm House', 1, 1, '20 Elm St', 3, 11),

-- South District Houses (assigned to WH-S01, id=2)
('H-S001', 'Rose House', 2, 2, '22 Rose Ave', 8, 5),
('H-S002', 'Lily House', 2, 2, '24 Lily Rd', 8, 10),
('H-S003', 'Daisy House', 2, 2, '26 Daisy Ln', 9, 4),
('H-S004', 'Tulip House', 2, 2, '28 Tulip Dr', 10, 7),
('H-S005', 'Orchid House', 2, 2, '30 Orchid St', 10, 11),
('H-S006', 'Jasmine House', 2, 2, '32 Jasmine Ave', 11, 8),

-- East District Houses (assigned to WH-E01, id=3)
('H-E001', 'Sunrise House', 3, 3, '34 Sunrise Blvd', 3, 14),
('H-E002', 'Dawn House', 3, 3, '36 Dawn St', 4, 16),
('H-E003', 'Morning House', 3, 3, '38 Morning Ave', 5, 17),
('H-E004', 'Horizon House', 3, 3, '40 Horizon Rd', 6, 14),
('H-E005', 'Aurora House', 3, 3, '42 Aurora Ln', 7, 16),
('H-E006', 'Daybreak House', 3, 3, '44 Daybreak Dr', 8, 15),

-- West District Houses (assigned to WH-W01, id=4)
('H-W001', 'Sunset House', 4, 4, '46 Sunset Blvd', 3, 1),
('H-W002', 'Dusk House', 4, 4, '48 Dusk St', 4, 0),
('H-W003', 'Evening House', 4, 4, '50 Evening Ave', 5, 3),
('H-W004', 'Twilight House', 4, 4, '52 Twilight Rd', 6, 1),
('H-W005', 'Moonlight House', 4, 4, '54 Moonlight Ln', 7, 2),
('H-W006', 'Starlight House', 4, 4, '56 Starlight Dr', 8, 0),

-- Additional scattered houses
('H-C001', 'Central Plaza House', 1, 1, '100 Central Plaza', 5, 8),
('H-C002', 'Market Square House', 2, 2, '102 Market Sq', 6, 9),
('H-C003', 'Town Center House', 3, 3, '104 Town Center', 7, 10),
('H-C004', 'City Hall House', 4, 4, '106 City Hall Ave', 4, 7);

-- Insert sample Events (festivals)
INSERT INTO Event (name, area_id, start_date, end_date, multiplier_min, multiplier_max) VALUES
('Diwali Festival', 1, DATE_ADD(CURDATE(), INTERVAL 1 DAY), DATE_ADD(CURDATE(), INTERVAL 3 DAY), 1.5, 1.8),
('Harvest Festival', 2, DATE_ADD(CURDATE(), INTERVAL 2 DAY), DATE_ADD(CURDATE(), INTERVAL 23 DAY), 1.6, 1.9),
('New Year Celebration', 3, DATE_ADD(CURDATE(), INTERVAL 3 DAY), DATE_ADD(CURDATE(), INTERVAL 4 DAY), 1.7, 2.0);

-- Insert historical DemandSignal data (last 30 days)
INSERT INTO DemandSignal (area_id, date, item_id, qty)
SELECT 
    a.id as area_id,
    DATE_SUB(CURDATE(), INTERVAL seq DAY) as date,
    i.id as item_id,
    FLOOR(50 + (RAND() * 150)) as qty
FROM 
    Area a
    CROSS JOIN Item i
    CROSS JOIN (
        SELECT 0 as seq UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION 
        SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION
        SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION
        SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION
        SELECT 20 UNION SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24 UNION
        SELECT 25 UNION SELECT 26 UNION SELECT 27 UNION SELECT 28 UNION SELECT 29
    ) seq;

-- Insert sample past orders
INSERT INTO Orders (house_id, warehouse_id, order_date, status, event_tag, total_qty)
SELECT 
    h.id,
    h.warehouse_id,
    DATE_SUB(NOW(), INTERVAL FLOOR(RAND() * 30) DAY),
    'COMPLETED',
    NULL,
    FLOOR(50 + (RAND() * 200))
FROM House h
LIMIT 50;

-- Insert order items for the orders
INSERT INTO OrderItems (order_id, item_id, quantity)
SELECT 
    o.id,
    FLOOR(1 + (RAND() * 10)),
    FLOOR(10 + (RAND() * 50))
FROM Orders o
CROSS JOIN (SELECT 1 UNION SELECT 2 UNION SELECT 3) items
LIMIT 150;

-- Insert Config values
INSERT INTO Config (config_key, config_value) VALUES
('forecast_days', '7'),
('history_days', '30'),
('normal_multiplier_min', '1.0'),
('normal_multiplier_max', '1.2'),
('event_multiplier_min', '1.5'),
('event_multiplier_max', '1.8');
