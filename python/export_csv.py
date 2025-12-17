"""
Export inventory data to CSV files
"""

import mysql.connector
import pandas as pd
import os
import sys
from datetime import datetime
from config import DB_CONFIG, EXPORT_DIR

# Set UTF-8 encoding for Windows console
if sys.platform == 'win32':
    sys.stdout.reconfigure(encoding='utf-8')

def create_export_directory():
    """Create exports directory if it doesn't exist"""
    if not os.path.exists(EXPORT_DIR):
        os.makedirs(EXPORT_DIR)
        print(f"[OK] Created directory: {EXPORT_DIR}")

def get_database_connection():
    """Establish database connection"""
    try:
        conn = mysql.connector.connect(
            host='localhost',
            port=3306,
            database='city_inventory_db',
            user='root',
            password='vedant5334'
        )
        print("[OK] Connected to database successfully")
        return conn
    except mysql.connector.Error as e:
        print(f"[ERROR] Error connecting to database: {e}")
        raise

def export_warehouses(conn):
    """Export warehouse data"""
    query = """
    SELECT w.id, w.code, w.name, a.name as area, w.address, w.grid_row, w.grid_col
    FROM Warehouse w
    JOIN Area a ON w.area_id = a.id
    ORDER BY w.id
    """
    df = pd.read_sql(query, conn)
    filename = f"{EXPORT_DIR}/warehouses.csv"
    df.to_csv(filename, index=False)
    print(f"[OK] Exported {len(df)} warehouses to {filename}")
    return df

def export_houses(conn):
    """Export house data"""
    query = """
    SELECT h.id, h.code, h.name, a.name as area, w.name as warehouse, 
           h.address, h.grid_row, h.grid_col
    FROM House h
    JOIN Area a ON h.area_id = a.id
    JOIN Warehouse w ON h.warehouse_id = w.id
    ORDER BY h.id
    """
    df = pd.read_sql(query, conn)
    filename = f"{EXPORT_DIR}/houses.csv"
    df.to_csv(filename, index=False)
    print(f"[OK] Exported {len(df)} houses to {filename}")
    return df

def export_items(conn):
    """Export item data"""
    query = """
    SELECT id, sku, name, unit, reorder_point, reorder_qty
    FROM Item
    ORDER BY id
    """
    df = pd.read_sql(query, conn)
    filename = f"{EXPORT_DIR}/items.csv"
    df.to_csv(filename, index=False)
    print(f"[OK] Exported {len(df)} items to {filename}")
    return df

def export_warehouse_inventory(conn):
    """Export complete warehouse inventory"""
    query = """
    SELECT w.code as warehouse_code, w.name as warehouse_name,
           i.sku, i.name as item_name, i.unit,
           ws.on_hand, ws.reserved, (ws.on_hand - ws.reserved) as available,
           i.reorder_point, i.reorder_qty,
           CASE 
               WHEN (ws.on_hand - ws.reserved) < i.reorder_point THEN 'LOW STOCK'
               ELSE 'OK'
           END as stock_status
    FROM WarehouseStock ws
    JOIN Warehouse w ON ws.warehouse_id = w.id
    JOIN Item i ON ws.item_id = i.id
    ORDER BY w.id, i.id
    """
    df = pd.read_sql(query, conn)
    filename = f"{EXPORT_DIR}/warehouse_inventory.csv"
    df.to_csv(filename, index=False)
    print(f"[OK] Exported {len(df)} inventory records to {filename}")
    return df

def export_orders(conn):
    """Export order data"""
    query = """
    SELECT o.id as order_id, h.code as house_code, h.name as house_name,
           w.code as warehouse_code, w.name as warehouse_name,
           o.order_date, o.status, o.event_tag, o.total_qty
    FROM Orders o
    JOIN House h ON o.house_id = h.id
    JOIN Warehouse w ON o.warehouse_id = w.id
    ORDER BY o.order_date DESC
    """
    df = pd.read_sql(query, conn)
    filename = f"{EXPORT_DIR}/orders.csv"
    df.to_csv(filename, index=False)
    print(f"[OK] Exported {len(df)} orders to {filename}")
    return df

def export_order_details(conn):
    """Export detailed order items"""
    query = """
    SELECT o.id as order_id, o.order_date, h.name as house_name,
           w.name as warehouse_name, i.sku, i.name as item_name,
           oi.quantity, o.status
    FROM OrderItems oi
    JOIN Orders o ON oi.order_id = o.id
    JOIN House h ON o.house_id = h.id
    JOIN Warehouse w ON o.warehouse_id = w.id
    JOIN Item i ON oi.item_id = i.id
    ORDER BY o.order_date DESC, o.id, oi.id
    """
    df = pd.read_sql(query, conn)
    filename = f"{EXPORT_DIR}/order_details.csv"
    df.to_csv(filename, index=False)
    print(f"[OK] Exported {len(df)} order items to {filename}")
    return df

def export_demand_signals(conn):
    """Export historical demand data"""
    query = """
    SELECT a.name as area, ds.date, i.sku, i.name as item_name, ds.qty
    FROM DemandSignal ds
    JOIN Area a ON ds.area_id = a.id
    JOIN Item i ON ds.item_id = i.id
    ORDER BY ds.date DESC, a.id, i.id
    """
    df = pd.read_sql(query, conn)
    filename = f"{EXPORT_DIR}/demand_signals.csv"
    df.to_csv(filename, index=False)
    print(f"[OK] Exported {len(df)} demand signals to {filename}")
    return df

def export_events(conn):
    """Export event data"""
    query = """
    SELECT e.id, e.name, a.name as area, e.start_date, e.end_date,
           e.multiplier_min, e.multiplier_max
    FROM Event e
    JOIN Area a ON e.area_id = a.id
    ORDER BY e.start_date
    """
    df = pd.read_sql(query, conn)
    filename = f"{EXPORT_DIR}/events.csv"
    df.to_csv(filename, index=False)
    print(f"[OK] Exported {len(df)} events to {filename}")
    return df

def export_low_stock_report(conn):
    """Export items with low stock"""
    query = """
    SELECT w.code as warehouse_code, w.name as warehouse_name,
           i.sku, i.name as item_name,
           ws.on_hand, ws.reserved, (ws.on_hand - ws.reserved) as available,
           i.reorder_point, i.reorder_qty,
           (i.reorder_point - (ws.on_hand - ws.reserved)) as shortage
    FROM WarehouseStock ws
    JOIN Warehouse w ON ws.warehouse_id = w.id
    JOIN Item i ON ws.item_id = i.id
    WHERE (ws.on_hand - ws.reserved) < i.reorder_point
    ORDER BY shortage DESC
    """
    df = pd.read_sql(query, conn)
    filename = f"{EXPORT_DIR}/low_stock_report.csv"
    df.to_csv(filename, index=False)
    print(f"[OK] Exported {len(df)} low stock items to {filename}")
    return df

def export_summary_statistics(conn):
    """Export summary statistics"""
    stats = {}
    
    # Warehouse count
    cursor = conn.cursor()
    cursor.execute("SELECT COUNT(*) FROM Warehouse")
    stats['total_warehouses'] = cursor.fetchone()[0]
    
    # House count
    cursor.execute("SELECT COUNT(*) FROM House")
    stats['total_houses'] = cursor.fetchone()[0]
    
    # Item count
    cursor.execute("SELECT COUNT(*) FROM Item")
    stats['total_items'] = cursor.fetchone()[0]
    
    # Total inventory value (on_hand)
    cursor.execute("SELECT SUM(on_hand) FROM WarehouseStock")
    stats['total_inventory_units'] = cursor.fetchone()[0]
    
    # Total orders
    cursor.execute("SELECT COUNT(*) FROM Orders")
    stats['total_orders'] = cursor.fetchone()[0]
    
    # Total order quantity
    cursor.execute("SELECT SUM(total_qty) FROM Orders")
    stats['total_ordered_units'] = cursor.fetchone()[0]
    
    # Low stock items
    cursor.execute("""
        SELECT COUNT(*) FROM WarehouseStock ws
        JOIN Item i ON ws.item_id = i.id
        WHERE (ws.on_hand - ws.reserved) < i.reorder_point
    """)
    stats['low_stock_items'] = cursor.fetchone()[0]
    
    cursor.close()
    
    df = pd.DataFrame([stats])
    filename = f"{EXPORT_DIR}/summary_statistics.csv"
    df.to_csv(filename, index=False)
    print(f"[OK] Exported summary statistics to {filename}")
    return df

def main():
    """Main export function"""
    print("\n" + "="*60)
    print("City Inventory Map - CSV Data Export")
    print("="*60 + "\n")
    
    # Create export directory
    create_export_directory()
    
    # Connect to database
    conn = get_database_connection()
    
    try:
        print("\nExporting data...\n")
        
        # Export all data
        export_warehouses(conn)
        export_houses(conn)
        export_items(conn)
        export_warehouse_inventory(conn)
        export_orders(conn)
        export_order_details(conn)
        export_demand_signals(conn)
        export_events(conn)
        export_low_stock_report(conn)
        export_summary_statistics(conn)
        
        print("\n" + "="*60)
        print("[OK] All data exported successfully!")
        print(f"[OK] Files saved in: {EXPORT_DIR}/")
        print("="*60 + "\n")
        
    except Exception as e:
        print(f"\n[ERROR] Error during export: {e}")
        raise
    finally:
        conn.close()
        print("[OK] Database connection closed\n")

if __name__ == "__main__":
    main()
