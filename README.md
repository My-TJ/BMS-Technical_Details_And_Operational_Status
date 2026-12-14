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
-   Start with preloaded bus information entered in `BusManager`.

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

On macOS/Linux, run the launcher from any directory:

``` bash
./run.sh
```

The `run.sh` script compiles the Java source files into the generated
`build/` directory and then launches the `Main` class. The script uses
its own location to find the project files.

At startup, the application loads the two preloaded bus records from the
`loadPreloadedBuses` method in `BusManager.java`. Edit that method to change
the information available when the program starts. The `buses.json` file is
kept as a reference copy of the same bus information.

On Windows, double-click `run.bat` or run it from any directory. It
compiles the Java source files into `build/` and launches the `Main`
class. Both `java` and `javac` must be available on `PATH`.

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

When the application starts, it displays a menu similar to the
following:

``` text
==================================================
             ICT UNIVERSITY
             BUS MANAGEMENT SYSTEM
==================================================
GROUP 2: TECHNICAL DETAILS AND OPERATIONAL STATUS
==================================================

                    MAIN MENU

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

==================================================
Enter your choice:
```

The user selects an operation by entering its corresponding number. The
application processes the selection, displays the result and returns to
the main menu after the operation is completed.

## Information Managed by the System

### Bus Technical Details

The system manages the following information for each bus:

  -----------------------------------------------------------------------
  Field                               Description
  ----------------------------------- -----------------------------------
  Bus identification                  Existing identification reference
                                      supplied by Group 1

  Fuel type                           Verified fuel type

  Engine details                      Available verified engine
                                      information

  Engine power                        Verified engine power

  Fuel consumption                    Available fuel-consumption figure

  Information source                  Source from which the information
                                      was obtained

  Verification date                   Date on which the information was
                                      verified
  -----------------------------------------------------------------------

Fuel consumption and other specifications are recorded only when
reliable information is available.

### Operational Status

Each bus is assigned one of three operational statuses:

-   **In Service** --- the bus is recorded as being in service.
-   **Out of Service** --- the bus is recorded as unavailable for
    service.
-   **Under Maintenance/Repair** --- the bus is recorded as undergoing
    maintenance or repair.

When a user selects **Out of Service** or **Under Maintenance/Repair**,
the application requests the actual reason for the bus's unavailability.

The system also records the information source and verification date for
the status information.

### Maintenance and Repair Records

Available maintenance records may contain:

  Field                Description
  -------------------- ---------------------------------------
  Bus identification   Reference identifying the bus
  Maintenance date     Date of maintenance or repair
  Maintenance type     Type of maintenance performed
  Repair description   Description of the work or repairs
  Parts replaced       Parts replaced, where documented
  Downtime             Recorded period of unavailability
  Information source   Source of the maintenance information

The system can display the maintenance history of a selected bus and
display all maintenance records stored in the application.

## System Functions

| Menu option | Function |
| --- | --- |
| 1. Add Bus Technical Details | Enter verified technical information for an existing bus. |
| 2. View Bus Technical Details | Display the available technical specifications of a selected bus. |
| 3. Search for a Bus | Locate a bus using its existing identification reference. |
| 4. Update Bus Technical Details | Update technical information when verified information or corrections become available. |
| 5. Update Operational Status | Set the bus status and record the reason when it is unavailable. |
| 6. Record Maintenance/Repairs | Store available maintenance and repair information. |
| 7. View Maintenance History | Display the available maintenance and repair history of a selected bus. |
| 8. View All Buses | Display the technical information and operational status of all recorded buses. |
| 9. View All Maintenance Records | Display all maintenance records stored in the application. |
| 10. Exit | Terminate the application. |

## Proposed Input and Output

The following examples illustrate the expected interaction. Bracketed
values are placeholders, not actual ICT University bus information.

### Adding Technical Details

``` text
----------------------------------------
       ADD BUS TECHNICAL DETAILS
----------------------------------------

Enter bus identification: [Group 1 ID]
Enter fuel type: [Verified fuel type]
Enter engine details: [Verified details]
Enter engine power: [Verified power]
Enter fuel consumption: [Available figure]
Enter information source: [Authorized source]
Enter verification date: [DD/MM/YYYY]

Technical information saved successfully.
```

### Updating Operational Status

``` text
----------------------------------------
        UPDATE OPERATIONAL STATUS
----------------------------------------

Enter bus identification: [Group 1 ID]

1. In Service
2. Out of Service
3. Under Maintenance/Repair

Enter your choice: 2

Enter verified reason for unavailability:
[Documented reason]

Enter source of status information:
[Authorized source]

Enter verification date:
[DD/MM/YYYY]

Operational status updated successfully.
```

### Displaying Bus Information

``` text
========================================
        BUS TECHNICAL INFORMATION
========================================

Bus Identification: [Group 1 ID]
Fuel Type: [Verified information]
Engine Details: [Verified information]
Engine Power: [Verified information]
Fuel Consumption: [Available information]

----------------------------------------
Operational Status: [Verified status]
Reason Unavailable: [Documented reason]

Information Source: [Verified source]
Verification Date: [DD/MM/YYYY]

========================================
```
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

## Repository Restructuring and Four-Member Work Plan

The source tree now includes a package skeleton for a staged, layered refactor. It is scaffolding only: no implementation work has been started in the new classes.

- **Member 1 — Domain Model and Data:** `domain/`, `repository/`, and `app/AppConfig.java`
- **Member 2 — Business Logic:** `service/`, `report/ReportService.java`, and compatibility integration for `BusManager`
- **Member 3 — Console Interface:** `console/` and menu/startup extraction from `Main.java`
- **Member 4 — Quality and Documentation:** `test/`, `report/CsvExporter.java`, README, JavaDoc, build validation, and test evidence

Existing `Bus`, `MaintenanceRecord`, `BusManager`, and `Main` classes remain in place for compatibility and carry migration comments at the top of each file. `BusManager` should become a small compatibility facade, while `Main` should delegate to the application and console packages.

## Author

Group 2 -- ICT University

