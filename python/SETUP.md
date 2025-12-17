# Python Scripts - Quick Setup Guide

## 1. Install Python

Make sure Python 3.8+ is installed:

```bash
python --version
```

If not installed, download from: https://www.python.org/downloads/

## 2. Install Dependencies

Navigate to the python folder and install required packages:

```bash
cd python
pip install -r requirements.txt
```

This installs:
- `mysql-connector-python` - Database connection
- `pandas` - Data manipulation
- `matplotlib` - Plotting
- `seaborn` - Enhanced visualizations
- `numpy` - Numerical operations

## 3. Configure Database

Edit `config.py` and update your MySQL password:

```python
DB_CONFIG = {
    'host': 'localhost',
    'port': 3306,
    'database': 'city_inventory_db',
    'user': 'root',
    'password': 'YOUR_PASSWORD_HERE'  # ← Change this!
}
```

## 4. Test Connection

Run a quick test:

```bash
python -c "import mysql.connector; from config import DB_CONFIG; mysql.connector.connect(**DB_CONFIG); print('✓ Connection successful!')"
```

## 5. Run Scripts

### Export CSV Data
```bash
python export_csv.py
```
Output: `exports/` folder with 10 CSV files

### Generate Plots
```bash
python generate_plots.py
```
Output: `plots/` folder with 9 PNG images

### Run Everything
```bash
python run_all.py
```
Output: Both CSV files and plots

## Troubleshooting

### "pip: command not found"
Try `python -m pip install -r requirements.txt`

### "ModuleNotFoundError: No module named 'mysql'"
```bash
pip install mysql-connector-python
```

### "Access denied for user 'root'"
- Check password in `config.py`
- Verify MySQL is running: `mysql -u root -p`

### "Unknown database 'city_inventory_db'"
Run the SQL setup scripts first:
```bash
mysql -u root -p < ../sql/schema.sql
mysql -u root -p < ../sql/seed_data.sql
```

## What Gets Generated

### CSV Files (exports/)
1. `warehouses.csv` - All warehouses
2. `houses.csv` - All houses
3. `items.csv` - Item catalog
4. `warehouse_inventory.csv` - Complete inventory
5. `orders.csv` - Order history
6. `order_details.csv` - Order line items
7. `demand_signals.csv` - Historical demand
8. `events.csv` - Festival schedule
9. `low_stock_report.csv` - Items needing reorder
10. `summary_statistics.csv` - Overall stats

### Plot Files (plots/)
1. `warehouse_inventory_overview.png`
2. `item_stock_levels.png`
3. `low_stock_alert.png`
4. `order_trends.png`
5. `demand_by_area.png`
6. `top_items_demand.png`
7. `forecast_sample.png`
8. `warehouse_utilization.png`
9. `orders_by_warehouse.png`

## Usage Examples

### Daily Reports
Schedule `run_all.py` to run daily and email the outputs

### Excel Analysis
Open CSV files in Excel for pivot tables and custom charts

### Presentations
Use PNG plots in PowerPoint/Google Slides

### Sharing
Upload `exports/` and `plots/` folders to cloud storage

## Performance

- CSV export: ~2-5 seconds
- Plot generation: ~5-10 seconds
- Total: ~10-15 seconds

## Next Steps

1. Review the generated files
2. Customize queries in `export_csv.py`
3. Add custom plots in `generate_plots.py`
4. Schedule automated runs
5. Share reports with stakeholders

---

**Need help?** Check `README.md` in this folder or the main project documentation.
