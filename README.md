# BMS -- Technical Details and Operational Status

A console-based Java application for the **ICT University Bus Management
System (BMS)**. This project is the **Group 2** module responsible for
bus technical specifications, operational status, and maintenance
history.

## Features

-   Add bus records with technical information.
-   Search buses by ID, case-insensitively.
-   View and update technical specifications.
-   Update operational status:
    -   In Service
    -   Out of Service
    -   Under Maintenance/Repair
-   Record maintenance and repair events.
-   View maintenance history for a bus.
-   View all buses and maintenance records.
-   Prevent duplicate bus IDs.
-   Validate required fields.
-   Retain data in memory while the application is running.

## Project Structure

``` text
.
├── README.md
├── BusManagementGroup2.jar
├── doc/
├── run.bat
├── run.sh
├── src/
│   └── com/
│       └── ictuniversity/
│           └── busmanagement/
│               ├── ...
│               └── group2/
│                   ├── Bus.java
│                   ├── BusManager.java
│                   ├── MaintenanceRecord.java
│                   └── Main.java
└── .gitignore
```

The source tree above retains the package layout shown in the project
documentation. The `build/` directory is generated when the application
is compiled; it does not need to be present in the repository.

## Classes

### `Main`

Provides the text-based menu and handles user input.

### `Bus`

Stores the bus ID, fuel type, engine details, engine power, fuel
consumption, information source, verification date, operational status,
and reason for unavailability.

New buses initially have the status **In Service**.

### `BusManager`

Uses `ArrayList` collections to add and search buses, update records,
manage operational status, record maintenance, and display data.

### `MaintenanceRecord`

Stores the bus ID, maintenance date and type, repair description,
replaced parts, downtime, and information source.

## Requirements

-   Java Development Kit (**JDK 8 or newer**).
-   A terminal or console.
-   Both `javac` and `java` must be available through the system's
    `PATH`.
-   No external libraries or database are required.

## Running the Application

On macOS/Linux, run the launcher from the repository root:

``` bash
chmod +x run.sh
./run.sh
```

The `run.sh` script compiles the Java source files into the generated
`build/` directory and then launches the `Main` class. You do not need
to enter the compilation and execution commands manually when using the
script.

On Windows, double-click `run.bat` or run it from the repository root.
It launches `BusManagementGroup2.jar` and pauses after the application
exits.

## Manual Compilation and Execution (Alternative)

If you prefer to compile and run the application manually, use the
following commands from the repository root:

``` bash
mkdir -p build
find src -name "*.java" -print0 | xargs -0 javac -d build
java -cp build com.ictuniversity.busmanagement.group2.Main
```

The final command uses the fully qualified name corresponding to the
`Main.java` package path shown above.

## Main Menu

1.  Add Bus Technical Details
2.  View Bus Technical Details
3.  Search for a Bus
4.  Update Bus Technical Details
5.  Update Operational Status
6.  Record Maintenance/Repairs
7.  View Maintenance History
8.  View All Buses
9.  View All Maintenance Records
10. Exit

## Usage Notes

-   Add a bus before recording its maintenance.
-   Bus IDs must be unique.
-   Empty fields are rejected; use `Pending confirmation` for
    unavailable information.
-   Enter verification and maintenance dates as `DD/MM/YYYY`.
-   Data is stored in memory only and is cleared when the application
    exits. The application does not currently use a database or
    persistent storage.
-   The `build/` directory is generated during compilation and should
    not be committed to the repository. Add `/build/` to `.gitignore` to
    exclude it from Git tracking.

## Author

Group 2 -- ICT University

