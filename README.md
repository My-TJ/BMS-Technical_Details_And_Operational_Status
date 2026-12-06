# BMS -- Technical Details and Operational Status

A console-based Java application for the **ICT University Bus Management
System (BMS)**. This project is the **Group 2** module responsible for
bus technical specifications, operational status, and maintenance
history.

## Features

-   Add bus records with technical information
-   Search buses by ID, case-insensitively
-   View and update technical specifications
-   Update operational status:
    -   In Service
    -   Out of Service
    -   Under Maintenance/Repair
-   Record maintenance and repair events
-   View maintenance history for a bus
-   View all buses and maintenance records
-   Prevent duplicate bus IDs
-   Validate required fields and retain data in memory while running

## Project Structure

``` text
.
├── README.md
├── src
│   └── com
│       └── ictuniversity
│           └── busmanagement
│               ├── Maintenance...
│               └── group2
│                   ├── Bus.java
│                   ├── BusManager.java
│                   └── Main.java
└── .gitignore
```

*Note: Some directory names are cut off at the right edge of the screen
recording.*

## Classes

### `Main`

Provides the text-based menu and handles user input.

### `Bus`

Stores:

-   Bus ID
-   Fuel type
-   Engine details
-   Engine power
-   Fuel consumption
-   Information source
-   Verification date
-   Operational status
-   Reason for unavailability

New buses initially have the status **In Service**.

### `BusManager`

Uses ArrayList collections to add and search buses, update records,
manage operational status, record maintenance, and display data.

### `MaintenanceRecord`

Stores the bus ID, maintenance date and type, repair description,
replaced parts, downtime, and information source.

## Requirements

-   Java Development Kit (JDK) 8 or newer
-   A terminal or console
-   No external libraries or database

## Run the Application

From the repository root:

``` bash
javac src/com/ictuniversity/bus...
java -cp src com.ictuniversity...
```

*Note: The right-hand portions of both commands are cut off in the
recording, so their complete forms cannot be reliably recovered.*

## Main Menu

``` text
1. Add Bus Technical Details
2. View Bus Technical Details
3. Search for a Bus
4. Update Bus Technical Details
5. Update Operational Status
6. Record Maintenance/Repairs
7. View Maintenance History
8. View All Buses
9. View All Maintenance Records
10. Exit
```

## Usage Notes

-   Add a bus before recording its maintenance.
-   Bus IDs must be unique.
-   Empty fields are rejected; use Pending confirmation for unavailable
    information.
-   Enter verification and maintenance dates as DD/MM/YYYY.
-   Data is not persistent and is cleared when the application exits.

## Author

Groupe 2 -- ICT University
