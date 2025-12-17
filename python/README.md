# Python Data Analytics Scripts

Python scripts for exporting CSV data and generating visualization plots from the City Inventory Map database.

## Features

### CSV Export (`export_csv.py`)
Exports the following data to CSV files:
- ✅ Warehouses list
- ✅ Houses list
- ✅ Items catalog
- ✅ Complete warehouse inventory
- ✅ Orders history
- ✅ Detailed order items
- ✅ Historical demand signals
- ✅ Events/festivals
- ✅ Low stock alert report
- ✅ Summary statistics

### Visualization (`generate_plots.py`)
Generates the following plots:
- 📊 Warehouse inventory overview
- 📊 Item stock levels
- 📊 Low stock alerts
- 📊 Order trends (last 30 days)
- 📊 Demand by area
- 📊 Top 10 items by demand
- 📊 Forecast sample
- 📊 Warehouse utilization
- 📊 Orders by warehouse

## Setup

### 1. Install Python Dependencies

```bash
cd python
pip install -r requirements.txt
```

Or install individually:
```bash
pip install mysql-connector-python pandas matplotlib seaborn numpy
```

### 2. Configure Database Connection

Edit `config.py` and update your MySQL password:

```python
DB_CONFIG = {
    'host': 'localhost',
    'port': 3306,
    'database': 'city_inventory_db',
    'user': 'root',
    'password': 'YOUR_PASSWORD_HERE'  # Change this!
}
```

## Usage

### Option 1: Run Everything (Recommended)

```bash
python run_all.py
```

This will:
1. Export all data to CSV files in `exports/` folder
2. Generate all plots in `plots/` folder

### Option 2: Run Individually

**Export CSV only:**
```bash
python export_csv.py
```

**Generate plots only:**
```bash
python generate_plots.py
```

## Output

### CSV Files (in `exports/` folder)
- `warehouses.csv` - List of all warehouses
- `houses.csv` - List of all houses
- `items.csv` - Item catalog
- `warehouse_inventory.csv` - Complete inventory with stock status
- `orders.csv` - Order history
- `order_details.csv` - Detailed order line items
- `demand_signals.csv` - Historical demand data
- `events.csv` - Festival/event schedule
- `low_stock_report.csv` - Items below reorder point
- `summary_statistics.csv` - Overall statistics

### Plot Files (in `plots/` folder)
- `warehouse_inventory_overview.png` - Bar chart of inventory levels
- `item_stock_levels.png` - Horizontal bar chart of stock by item
- `low_stock_alert.png` - Items needing reorder
- `order_trends.png` - Time series of orders
- `demand_by_area.png` - Bar + pie chart of demand distribution
- `top_items_demand.png` - Most demanded items
- `forecast_sample.png` - Sample forecast with historical data
- `warehouse_utilization.png` - Warehouse capacity usage
- `orders_by_warehouse.png` - Order distribution

## Examples

### View Low Stock Items
```bash
python export_csv.py
# Open exports/low_stock_report.csv in Excel
```

### Generate Demand Forecast Plot
```bash
python generate_plots.py
# Open plots/forecast_sample.png
```

### Export Everything for Reporting
```bash
python run_all.py
# Share exports/ and plots/ folders with team
```

## Customization

### Change Forecast Parameters

Edit `config.py`:
```python
FORECAST_DAYS = 14  # Forecast 14 days instead of 7
HISTORY_DAYS = 60   # Use 60 days of history instead of 30
```

### Add Custom Queries

Add to `export_csv.py`:
```python
def export_custom_report(conn):
    query = """
    SELECT ... your custom SQL ...
    """
    df = pd.read_sql(query, conn)
    df.to_csv(f"{EXPORT_DIR}/custom_report.csv", index=False)
```

### Add Custom Plots

Add to `generate_plots.py`:
```python
def plot_custom_analysis(conn):
    query = """
    SELECT ... your data ...
    """
    df = pd.read_sql(query, conn)
    
    plt.figure(figsize=(12, 6))
    # Your plotting code
    plt.savefig(f"{PLOTS_DIR}/custom_plot.png", dpi=300)
```

## Troubleshooting

### "ModuleNotFoundError: No module named 'mysql'"
```bash
pip install mysql-connector-python
```

### "Error connecting to database"
- Check MySQL is running
- Verify credentials in `config.py`
- Test connection: `mysql -u root -p`

### "No data in plots"
- Ensure seed data is loaded: `mysql -u root -p < ../sql/seed_data.sql`
- Check if orders exist in database

### Plots look weird
- Update matplotlib: `pip install --upgrade matplotlib`
- Try different style: Edit `generate_plots.py` and change `sns.set_style("darkgrid")`

## Requirements

- Python 3.8+
- MySQL 8.0+
- Libraries: mysql-connector-python, pandas, matplotlib, seaborn, numpy

## Tips

1. **Schedule Reports**: Use Windows Task Scheduler or cron to run `run_all.py` daily
2. **Share Reports**: Upload `exports/` and `plots/` to Google Drive/Dropbox
3. **Excel Analysis**: Open CSV files in Excel for pivot tables and charts
4. **Presentations**: Use PNG plots in PowerPoint/Google Slides
5. **Version Control**: Add `exports/` and `plots/` to `.gitignore`

## Performance

- CSV export: ~2-5 seconds
- Plot generation: ~5-10 seconds
- Total runtime: ~10-15 seconds

## License

Part of the City Inventory Map project - for educational purposes.

---

**Need help?** Check the main project README or review the inline code comments.
