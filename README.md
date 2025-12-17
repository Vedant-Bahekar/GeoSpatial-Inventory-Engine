# Geospatial Inventory Management Engine

## Overview

The **Geospatial Inventory Management Engine** is a Java Swing–based desktop application designed to manage inventory with geospatial context.  
It combines a graphical user interface with database-backed inventory operations and spatial data handling, making it suitable for academic projects and real-world inventory management scenarios.

The system allows users to store, query, and visualize inventory data associated with geographic locations, enabling better tracking, analysis, and decision-making.

---

## Features

- **Desktop GUI** built using **Java Swing**
- **Inventory Management**: Add, update, delete, and view inventory records
- **Geospatial Data Handling**: Manage inventory items with location-based attributes
- **Database Integration** using **MySQL**
- **Maven-based Project Structure** for dependency management
- **Data Visualization**: Generate and view plots for inventory analysis
- **SQL Support**: Predefined queries and schema scripts included
- **Export Functionality**: Export processed data for further analysis

---

## Project Structure

```

city-inventory-map/
│
├── src/                 # Java source code (Swing UI & backend logic)
├── pom.xml              # Maven configuration
├── sql/                 # Database schema and SQL scripts
├── plots/               # Generated visualizations
├── exports/             # Exported inventory data
├── python/              # Helper scripts (if applicable)
├── .gitignore           # Git ignore rules
└── README.md            # Project documentation

````

---

## Technology Stack

### Core Technologies
- **Java** (Desktop Application)
- **Java Swing** (GUI)
- **Maven** (Build & Dependency Management)
- **MySQL** (Relational Database)

### Additional Tools
- **JDBC** for database connectivity
- **SQL** for schema and queries
- **Data Visualization** tools for plotting inventory insights

---

## Prerequisites

Ensure the following are installed on your system:

- **Java JDK** 8 or later
- **Apache Maven**
- **MySQL Server**
- IDE (IntelliJ IDEA / Eclipse / NetBeans recommended)

---

## Database Setup

1. Start your MySQL server.
2. Create a new database (example):
   ```sql
   CREATE DATABASE geospatial_inventory;

3. Navigate to the `sql/` directory and execute the provided SQL scripts to create tables and initial data.
4. Update database connection details in the source code if required.

---

## Building the Project

Navigate to the project root (`city-inventory-map`) and run:

```bash
mvn clean install
```

This will:

* Resolve dependencies
* Compile source code
* Package the application

---

## Running the Application

After a successful build:

```bash
mvn exec:java
```

Or run the main class directly from your IDE.

---

## Usage

1. Launch the application.
2. Connect to the configured MySQL database.
3. Use the Swing-based interface to:

   * Manage inventory records
   * Associate inventory with geographic data
   * View visualizations and reports
4. Export data for external analysis if required.

---

## Notes

* The `target/` directory is intentionally ignored (generated during build).
* Database credentials should not be hardcoded in production environments.
* This project is intended for educational and demonstration purposes.

---

## Future Enhancements

* Advanced geospatial queries
* Interactive map integration
* Role-based access control
* Improved data visualization dashboards
* Cloud-based database support

---

## License

This project is developed for academic purposes.
You may modify and extend it as needed.

---



