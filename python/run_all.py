"""
Main runner script - Export CSV and generate plots
"""

import sys
import os

def main():
    """Run both export and plotting scripts"""
    print("\n" + "="*70)
    print(" "*15 + "CITY INVENTORY MAP - DATA ANALYTICS")
    print("="*70 + "\n")
    
    print("This script will:")
    print("  1. Export all inventory data to CSV files")
    print("  2. Generate visualization plots")
    print("\n" + "-"*70 + "\n")
    
    # Run CSV export
    print("STEP 1: Exporting CSV Data...")
    print("-"*70)
    try:
        import export_csv
        export_csv.main()
    except Exception as e:
        print(f"\n✗ Error during CSV export: {e}")
        print("Please check your database connection in config.py")
        return 1
    
    # Run plot generation
    print("\nSTEP 2: Generating Plots...")
    print("-"*70)
    try:
        import generate_plots
        generate_plots.main()
    except Exception as e:
        print(f"\n✗ Error during plot generation: {e}")
        print("Please check your database connection in config.py")
        return 1
    
    # Summary
    print("\n" + "="*70)
    print("✓ ALL OPERATIONS COMPLETED SUCCESSFULLY!")
    print("="*70)
    print("\nGenerated Files:")
    print(f"  • CSV exports: exports/")
    print(f"  • Plots: plots/")
    print("\nYou can now:")
    print("  • Open CSV files in Excel/Google Sheets")
    print("  • View PNG plots in any image viewer")
    print("  • Share reports with stakeholders")
    print("\n" + "="*70 + "\n")
    
    return 0

if __name__ == "__main__":
    sys.exit(main())
