"""
Generate visualization plots for inventory data
"""

import mysql.connector
import pandas as pd
import matplotlib.pyplot as plt
import seaborn as sns
import numpy as np
import os
import sys
from datetime import datetime, timedelta
from config import DB_CONFIG, PLOTS_DIR, FORECAST_DAYS, HISTORY_DAYS

# Set UTF-8 encoding for Windows console
if sys.platform == 'win32':
    sys.stdout.reconfigure(encoding='utf-8')

# Set style
sns.set_style("whitegrid")
plt.rcParams['figure.figsize'] = (12, 6)
plt.rcParams['font.size'] = 10

def create_plots_directory():
    """Create plots directory if it doesn't exist"""
    if not os.path.exists(PLOTS_DIR):
        os.makedirs(PLOTS_DIR)
        print(f"[OK] Created directory: {PLOTS_DIR}")

def get_database_connection():
    """Establish database connection"""
    try:
        conn = mysql.connector.connect(**DB_CONFIG)
        print("[OK] Connected to database successfully")
        return conn
    except mysql.connector.Error as e:
        print(f"[ERROR] Error connecting to database: {e}")
        raise

def plot_warehouse_inventory_overview(conn):
    """Plot inventory levels across all warehouses"""
    query = """
    SELECT w.name as warehouse, 
           SUM(ws.on_hand) as total_stock,
           SUM(ws.reserved) as total_reserved,
           SUM(ws.on_hand - ws.reserved) as total_available
    FROM WarehouseStock ws
    JOIN Warehouse w ON ws.warehouse_id = w.id
    GROUP BY w.id, w.name
    ORDER BY w.id
    """
    df = pd.read_sql(query, conn)
    
    fig, ax = plt.subplots(figsize=(12, 6))
    x = np.arange(len(df))
    width = 0.25
    
    ax.bar(x - width, df['total_stock'], width, label='On Hand', color='#3498db')
    ax.bar(x, df['total_reserved'], width, label='Reserved', color='#e74c3c')
    ax.bar(x + width, df['total_available'], width, label='Available', color='#2ecc71')
    
    ax.set_xlabel('Warehouse')
    ax.set_ylabel('Units')
    ax.set_title('Warehouse Inventory Overview', fontsize=14, fontweight='bold')
    ax.set_xticks(x)
    ax.set_xticklabels(df['warehouse'], rotation=45, ha='right')
    ax.legend()
    ax.grid(axis='y', alpha=0.3)
    
    plt.tight_layout()
    filename = f"{PLOTS_DIR}/warehouse_inventory_overview.png"
    plt.savefig(filename, dpi=300, bbox_inches='tight')
    plt.close()
    print(f"[OK] Generated: {filename}")

def plot_item_stock_levels(conn):
    """Plot stock levels by item across all warehouses"""
    query = """
    SELECT i.name as item,
           SUM(ws.on_hand - ws.reserved) as available,
           AVG(i.reorder_point) as reorder_point
    FROM WarehouseStock ws
    JOIN Item i ON ws.item_id = i.id
    GROUP BY i.id, i.name
    ORDER BY available DESC
    """
    df = pd.read_sql(query, conn)
    
    fig, ax = plt.subplots(figsize=(14, 7))
    bars = ax.barh(df['item'], df['available'], color='#3498db', alpha=0.8)
    
    # Add reorder point line
    for i, (item, reorder) in enumerate(zip(df['item'], df['reorder_point'])):
        ax.axvline(x=reorder, ymin=i/len(df), ymax=(i+1)/len(df), 
                   color='red', linestyle='--', linewidth=1, alpha=0.5)
    
    ax.set_xlabel('Available Units')
    ax.set_ylabel('Item')
    ax.set_title('Item Stock Levels (Available Inventory)', fontsize=14, fontweight='bold')
    ax.grid(axis='x', alpha=0.3)
    
    # Add legend
    from matplotlib.lines import Line2D
    legend_elements = [
        Line2D([0], [0], color='#3498db', lw=10, label='Available Stock'),
        Line2D([0], [0], color='red', linestyle='--', lw=2, label='Reorder Point')
    ]
    ax.legend(handles=legend_elements, loc='lower right')
    
    plt.tight_layout()
    filename = f"{PLOTS_DIR}/item_stock_levels.png"
    plt.savefig(filename, dpi=300, bbox_inches='tight')
    plt.close()
    print(f"[OK] Generated: {filename}")

def plot_low_stock_items(conn):
    """Plot items with low stock"""
    query = """
    SELECT i.name as item, w.name as warehouse,
           (ws.on_hand - ws.reserved) as available,
           i.reorder_point,
           (i.reorder_point - (ws.on_hand - ws.reserved)) as shortage
    FROM WarehouseStock ws
    JOIN Warehouse w ON ws.warehouse_id = w.id
    JOIN Item i ON ws.item_id = i.id
    WHERE (ws.on_hand - ws.reserved) < i.reorder_point
    ORDER BY shortage DESC
    LIMIT 15
    """
    df = pd.read_sql(query, conn)
    
    if len(df) == 0:
        print("[OK] No low stock items found - skipping plot")
        return
    
    fig, ax = plt.subplots(figsize=(12, 8))
    
    df['label'] = df['item'] + '\n(' + df['warehouse'] + ')'
    colors = ['#e74c3c' if s > 100 else '#f39c12' for s in df['shortage']]
    
    bars = ax.barh(df['label'], df['shortage'], color=colors, alpha=0.8)
    
    ax.set_xlabel('Shortage (Units Below Reorder Point)')
    ax.set_ylabel('Item (Warehouse)')
    ax.set_title('Low Stock Alert - Items Below Reorder Point', 
                 fontsize=14, fontweight='bold', color='#e74c3c')
    ax.grid(axis='x', alpha=0.3)
    
    # Add value labels
    for i, (shortage, available) in enumerate(zip(df['shortage'], df['available'])):
        ax.text(shortage + 5, i, f'{int(shortage)} short\n({int(available)} avail)', 
                va='center', fontsize=8)
    
    plt.tight_layout()
    filename = f"{PLOTS_DIR}/low_stock_alert.png"
    plt.savefig(filename, dpi=300, bbox_inches='tight')
    plt.close()
    print(f"[OK] Generated: {filename}")

def plot_order_trends(conn):
    """Plot order trends over time"""
    query = """
    SELECT DATE(order_date) as date, 
           COUNT(*) as order_count,
           SUM(total_qty) as total_quantity
    FROM Orders
    WHERE order_date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY)
    GROUP BY DATE(order_date)
    ORDER BY date
    """
    df = pd.read_sql(query, conn)
    
    if len(df) == 0:
        print("[OK] No order data found - skipping plot")
        return
    
    df['date'] = pd.to_datetime(df['date'])
    
    fig, (ax1, ax2) = plt.subplots(2, 1, figsize=(14, 10))
    
    # Order count
    ax1.plot(df['date'], df['order_count'], marker='o', linewidth=2, 
             color='#3498db', markersize=6)
    ax1.fill_between(df['date'], df['order_count'], alpha=0.3, color='#3498db')
    ax1.set_ylabel('Number of Orders')
    ax1.set_title('Daily Order Trends (Last 30 Days)', fontsize=14, fontweight='bold')
    ax1.grid(alpha=0.3)
    
    # Total quantity
    ax2.plot(df['date'], df['total_quantity'], marker='s', linewidth=2, 
             color='#2ecc71', markersize=6)
    ax2.fill_between(df['date'], df['total_quantity'], alpha=0.3, color='#2ecc71')
    ax2.set_xlabel('Date')
    ax2.set_ylabel('Total Quantity (Units)')
    ax2.set_title('Daily Order Volume (Last 30 Days)', fontsize=14, fontweight='bold')
    ax2.grid(alpha=0.3)
    
    plt.tight_layout()
    filename = f"{PLOTS_DIR}/order_trends.png"
    plt.savefig(filename, dpi=300, bbox_inches='tight')
    plt.close()
    print(f"[OK] Generated: {filename}")

def plot_demand_by_area(conn):
    """Plot demand distribution by area"""
    query = """
    SELECT a.name as area, SUM(ds.qty) as total_demand
    FROM DemandSignal ds
    JOIN Area a ON ds.area_id = a.id
    WHERE ds.date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY)
    GROUP BY a.id, a.name
    ORDER BY total_demand DESC
    """
    df = pd.read_sql(query, conn)
    
    fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(14, 6))
    
    # Bar chart
    colors = sns.color_palette("husl", len(df))
    bars = ax1.bar(df['area'], df['total_demand'], color=colors, alpha=0.8)
    ax1.set_xlabel('Area')
    ax1.set_ylabel('Total Demand (Units)')
    ax1.set_title('Demand by Area (Last 30 Days)', fontsize=12, fontweight='bold')
    ax1.tick_params(axis='x', rotation=45)
    ax1.grid(axis='y', alpha=0.3)
    
    # Add value labels
    for bar in bars:
        height = bar.get_height()
        ax1.text(bar.get_x() + bar.get_width()/2., height,
                f'{int(height):,}', ha='center', va='bottom', fontsize=10)
    
    # Pie chart
    ax2.pie(df['total_demand'], labels=df['area'], autopct='%1.1f%%',
            colors=colors, startangle=90)
    ax2.set_title('Demand Distribution by Area', fontsize=12, fontweight='bold')
    
    plt.tight_layout()
    filename = f"{PLOTS_DIR}/demand_by_area.png"
    plt.savefig(filename, dpi=300, bbox_inches='tight')
    plt.close()
    print(f"[OK] Generated: {filename}")

def plot_top_items_demand(conn):
    """Plot top items by demand"""
    query = """
    SELECT i.name as item, SUM(ds.qty) as total_demand
    FROM DemandSignal ds
    JOIN Item i ON ds.item_id = i.id
    WHERE ds.date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY)
    GROUP BY i.id, i.name
    ORDER BY total_demand DESC
    LIMIT 10
    """
    df = pd.read_sql(query, conn)
    
    fig, ax = plt.subplots(figsize=(12, 7))
    colors = plt.cm.get_cmap('viridis')(np.linspace(0, 1, len(df)))
    bars = ax.barh(df['item'], df['total_demand'], color=colors, alpha=0.8)
    
    ax.set_xlabel('Total Demand (Units)')
    ax.set_ylabel('Item')
    ax.set_title('Top 10 Items by Demand (Last 30 Days)', fontsize=14, fontweight='bold')
    ax.grid(axis='x', alpha=0.3)
    
    # Add value labels
    for i, (item, demand) in enumerate(zip(df['item'], df['total_demand'])):
        ax.text(demand + 50, i, f'{int(demand):,}', va='center', fontsize=9)
    
    plt.tight_layout()
    filename = f"{PLOTS_DIR}/top_items_demand.png"
    plt.savefig(filename, dpi=300, bbox_inches='tight')
    plt.close()
    print(f"[OK] Generated: {filename}")

def plot_forecast_sample(conn):
    """Plot forecast for a sample item"""
    # Get a popular item
    cursor = conn.cursor()
    cursor.execute("""
        SELECT i.id, i.name, a.id as area_id, a.name as area_name
        FROM Item i
        CROSS JOIN Area a
        LIMIT 1
    """)
    item_id, item_name, area_id, area_name = cursor.fetchone()
    
    # Get historical demand
    query = f"""
    SELECT date, qty
    FROM DemandSignal
    WHERE item_id = {item_id} AND area_id = {area_id}
    ORDER BY date DESC
    LIMIT {HISTORY_DAYS}
    """
    df_history = pd.read_sql(query, conn)
    df_history['date'] = pd.to_datetime(df_history['date'])
    df_history = df_history.sort_values('date')
    
    # Calculate average for forecast
    avg_demand = df_history['qty'].mean()
    
    # Generate forecast dates
    last_date = df_history['date'].max()
    forecast_dates = [last_date + timedelta(days=i+1) for i in range(FORECAST_DAYS)]
    
    # Simple forecast with multipliers (1.0-1.2)
    np.random.seed(42)
    forecast_values = [avg_demand * np.random.uniform(1.0, 1.2) for _ in range(FORECAST_DAYS)]
    
    df_forecast = pd.DataFrame({
        'date': forecast_dates,
        'qty': forecast_values
    })
    
    # Plot
    fig, ax = plt.subplots(figsize=(14, 7))
    
    # Historical data
    ax.plot(df_history['date'], df_history['qty'], marker='o', linewidth=2,
            color='#3498db', label='Historical Demand', markersize=4)
    
    # Forecast
    ax.plot(df_forecast['date'], df_forecast['qty'], marker='s', linewidth=2,
            linestyle='--', color='#e74c3c', label='Forecasted Demand', markersize=5)
    
    # Average line
    ax.axhline(y=avg_demand, color='green', linestyle=':', linewidth=2,
               label=f'Average ({avg_demand:.0f} units)', alpha=0.7)
    
    # Shaded forecast area
    ax.axvspan(df_forecast['date'].min(), df_forecast['date'].max(),
               alpha=0.1, color='red', label='Forecast Period')
    
    ax.set_xlabel('Date')
    ax.set_ylabel('Demand (Units)')
    ax.set_title(f'Demand Forecast: {item_name} in {area_name}',
                 fontsize=14, fontweight='bold')
    ax.legend(loc='best')
    ax.grid(alpha=0.3)
    
    plt.xticks(rotation=45)
    plt.tight_layout()
    filename = f"{PLOTS_DIR}/forecast_sample.png"
    plt.savefig(filename, dpi=300, bbox_inches='tight')
    plt.close()
    print(f"[OK] Generated: {filename}")
    
    cursor.close()

def plot_warehouse_utilization(conn):
    """Plot warehouse capacity utilization"""
    query = """
    SELECT w.name as warehouse,
           COUNT(DISTINCT ws.item_id) as items_stocked,
           SUM(ws.on_hand) as total_units,
           SUM(ws.reserved) as reserved_units,
           SUM(ws.on_hand - ws.reserved) as available_units
    FROM Warehouse w
    LEFT JOIN WarehouseStock ws ON w.id = ws.warehouse_id
    GROUP BY w.id, w.name
    ORDER BY w.id
    """
    df = pd.read_sql(query, conn)
    
    fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(16, 6))
    
    # Stacked bar for stock composition
    x = np.arange(len(df))
    width = 0.6
    
    ax1.bar(x, df['available_units'], width, label='Available', color='#2ecc71')
    ax1.bar(x, df['reserved_units'], width, bottom=df['available_units'],
            label='Reserved', color='#f39c12')
    
    ax1.set_xlabel('Warehouse')
    ax1.set_ylabel('Units')
    ax1.set_title('Warehouse Stock Composition', fontsize=12, fontweight='bold')
    ax1.set_xticks(x)
    ax1.set_xticklabels(df['warehouse'], rotation=45, ha='right')
    ax1.legend()
    ax1.grid(axis='y', alpha=0.3)
    
    # Items stocked
    colors = ['#3498db', '#e74c3c', '#2ecc71', '#f39c12']
    bars = ax2.bar(df['warehouse'], df['items_stocked'], color=colors, alpha=0.8)
    ax2.set_xlabel('Warehouse')
    ax2.set_ylabel('Number of Items')
    ax2.set_title('Items Stocked per Warehouse', fontsize=12, fontweight='bold')
    ax2.tick_params(axis='x', rotation=45)
    ax2.grid(axis='y', alpha=0.3)
    
    # Add value labels
    for bar in bars:
        height = bar.get_height()
        ax2.text(bar.get_x() + bar.get_width()/2., height,
                f'{int(height)}', ha='center', va='bottom', fontsize=10)
    
    plt.tight_layout()
    filename = f"{PLOTS_DIR}/warehouse_utilization.png"
    plt.savefig(filename, dpi=300, bbox_inches='tight')
    plt.close()
    print(f"[OK] Generated: {filename}")

def plot_orders_by_warehouse(conn):
    """Plot order distribution by warehouse"""
    query = """
    SELECT w.name as warehouse, COUNT(*) as order_count, SUM(o.total_qty) as total_qty
    FROM Orders o
    JOIN Warehouse w ON o.warehouse_id = w.id
    GROUP BY w.id, w.name
    ORDER BY order_count DESC
    """
    df = pd.read_sql(query, conn)
    
    fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(14, 6))
    
    colors = sns.color_palette("Set2", len(df))
    
    # Order count
    bars1 = ax1.bar(df['warehouse'], df['order_count'], color=colors, alpha=0.8)
    ax1.set_xlabel('Warehouse')
    ax1.set_ylabel('Number of Orders')
    ax1.set_title('Orders Received by Warehouse', fontsize=12, fontweight='bold')
    ax1.tick_params(axis='x', rotation=45)
    ax1.grid(axis='y', alpha=0.3)
    
    for bar in bars1:
        height = bar.get_height()
        ax1.text(bar.get_x() + bar.get_width()/2., height,
                f'{int(height)}', ha='center', va='bottom')
    
    # Total quantity
    bars2 = ax2.bar(df['warehouse'], df['total_qty'], color=colors, alpha=0.8)
    ax2.set_xlabel('Warehouse')
    ax2.set_ylabel('Total Quantity (Units)')
    ax2.set_title('Total Order Volume by Warehouse', fontsize=12, fontweight='bold')
    ax2.tick_params(axis='x', rotation=45)
    ax2.grid(axis='y', alpha=0.3)
    
    for bar in bars2:
        height = bar.get_height()
        ax2.text(bar.get_x() + bar.get_width()/2., height,
                f'{int(height):,}', ha='center', va='bottom')
    
    plt.tight_layout()
    filename = f"{PLOTS_DIR}/orders_by_warehouse.png"
    plt.savefig(filename, dpi=300, bbox_inches='tight')
    plt.close()
    print(f"[OK] Generated: {filename}")

def main():
    """Main plotting function"""
    print("\n" + "="*60)
    print("City Inventory Map - Data Visualization")
    print("="*60 + "\n")
    
    # Create plots directory
    create_plots_directory()
    
    # Connect to database
    conn = get_database_connection()
    
    try:
        print("\nGenerating plots...\n")
        
        plot_warehouse_inventory_overview(conn)
        plot_item_stock_levels(conn)
        plot_low_stock_items(conn)
        plot_order_trends(conn)
        plot_demand_by_area(conn)
        plot_top_items_demand(conn)
        plot_forecast_sample(conn)
        plot_warehouse_utilization(conn)
        plot_orders_by_warehouse(conn)
        
        print("\n" + "="*60)
        print("[OK] All plots generated successfully!")
        print(f"[OK] Files saved in: {PLOTS_DIR}/")
        print("="*60 + "\n")
        
    except Exception as e:
        print(f"\n[ERROR] Error generating plots: {e}")
        import traceback
        traceback.print_exc()
        raise
    finally:
        conn.close()
        print("[OK] Database connection closed\n")

if __name__ == "__main__":
    main()
