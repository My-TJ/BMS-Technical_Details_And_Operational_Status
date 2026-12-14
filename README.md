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
│   └── com/ictuniversity/busmanagement/group2/
│       ├── member1/
│       │   ├── AppConfig.java
│       │   ├── domain/
│       │   │   ├── Bus.java
│       │   │   ├── MaintenanceRecord.java
│       │   │   └── status/value classes
│       │   └── repository/
│       ├── member2/
│       │   ├── ApplicationBootstrap.java
│       │   └── service/
│       ├── member3/
│       │   ├── Main.java
│       │   └── console/
│       └── member4/
│           ├── report/
│           └── test/
└── .gitignore
```

The legacy implementation files have been removed from the root `group2` package. `src/member1` through `src/member4` responsibilities are represented as `member1` through `member4` beneath the project package. The `build/` directory is generated during compilation and does not need to be committed.

## Classes

### `Main`

Starts the application through `ApplicationBootstrap`.

### `Bus`

Stores the bus ID, technical specification fields, verification information, operational status, and unavailability reason.

### `MaintenanceRecord`

Stores the bus ID, maintenance date and type, repair description, replaced parts, downtime, and information source.

### `ConsoleMenu`

Displays the menu and dispatches user operations to `BusService` and the console helpers.

### `BusService`

Coordinates in-memory bus and maintenance operations without printing directly to the console.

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

## Back and Cancel Navigation

Every submenu and prompt supports returning to the previous menu:

- Enter `back`, `cancel`, or `0` at a prompt
- Use the displayed `0. Back` option in numeric submenus
- Pressing Enter at a text prompt normally uses a default only where a default is shown

A canceled operation does not save changes. The application returns to the menu that opened the operation.

## Member Build Scripts

Each member has a dedicated build script inside their source folder:

``` bash
src/com/ictuniversity/busmanagement/group2/member1/build.sh
src/com/ictuniversity/busmanagement/group2/member2/build.sh
src/com/ictuniversity/busmanagement/group2/member3/build.sh
src/com/ictuniversity/busmanagement/group2/member4/build.sh
```

Running a script creates the corresponding JAR alongside the script:

- `member1/member1.jar` — domain model and repository classes
- `member2/member2.jar` — business service classes
- `member3/member3.jar` — executable application assembly
- `member4/member4.jar` — report and test classes

Run Member 3's executable JAR with:

``` bash
java -jar src/com/ictuniversity/busmanagement/group2/member3/member3.jar
```

Run Member 4's standalone test suite with:

``` bash
java -jar src/com/ictuniversity/busmanagement/group2/member4/member4.jar
```

Member 4 also provides `ReportService` and `CsvExporter` for printable summaries and CSV export. The test suite covers bus validation, duplicate IDs, case-insensitive search, status updates, JSON round trips, maintenance validation, and maintenance history.

## Repository Restructuring and Four-Member Work Plan

The original implementation has been extracted into the four member folders. The old `Bus`, `MaintenanceRecord`, `BusManager`, and `Main` implementations are no longer kept separately in the root `group2` package.

- **Member 1 — Domain Model and Data:** `src/com/ictuniversity/busmanagement/group2/member1/` contains domain models and persistence scaffolds.
- **Member 2 — Business Logic:** `src/com/ictuniversity/busmanagement/group2/member2/` contains application bootstrap and business services.
- **Member 3 — Console Interface:** `src/com/ictuniversity/busmanagement/group2/member3/` contains the application entry point and console classes.
- **Member 4 — Quality and Documentation:** `src/com/ictuniversity/busmanagement/group2/member4/` contains report and test scaffolds.

Legacy console behavior now uses `ConsoleMenu`, `ConsolePrompts`, `ConsoleFormatter`, `InputValidator`, and `ConsoleInputReader`. Business operations are coordinated by `BusService`, `MaintenanceService`, and `OperationalStatusService`. Domain records are maintained under the `member1/domain` package.

## Author

Group 2 -- ICT University

## Complete Project Build and Run

The root scripts combine every member implementation into one application:

``` bash
./build.sh
./run.sh
```

`build.sh` recompiles every Java source under `src/` and creates `BusManagementGroup2.jar`. `run.sh` builds automatically when needed and launches the complete JAR.

On Windows, run `run.bat` to compile all sources and start the complete application. The executable JAR can also be started directly:

``` bash
java -jar BusManagementGroup2.jar
```

## Windows JAR Build

On Windows, run `build.bat` to compile every source file under `src/` and create `BusManagementGroup2.jar` in the project root without starting the application.

``` text
build.bat
```

## CSV Data Export

From the main menu, choose **11. Export Data to CSV**. The export submenu can write:

- All buses to `exports/buses.csv`
- Maintenance records to `exports/maintenance.csv`
- Both datasets together

A custom filename can be entered for either export. Press Enter to use the displayed default path. The exporter creates the `exports/` directory automatically and safely escapes CSV values containing commas or quotes.

## Flexible User-Controlled Spreadsheet Export

From the main menu, choose **12. Export Data to Spreadsheet** (or press `E` directly from **3. Search Buses & Maintenance (Inspect / Export)**).

The user controls each part of the export:

1. **Search or use all records**: Search by keyword(s) across all bus and maintenance fields (e.g. `toyota diesel`, `oil`), or export from all records.
2. **Choose dataset**: Export buses, maintenance records, or both datasets.
3. **Choose format**: CSV (`exports/buses.csv` / `exports/maintenance.csv`) or Excel-compatible XML (`exports/buses.xml` / `exports/maintenance.xml`).
4. **Select specific rows**: Enter row numbers or ranges (e.g. `1,3` or `1-2`) to export only the records you decided on, or leave blank to export all matched records.
5. **Select & order fields**: Enter field numbers in the exact order required (e.g. `5,1,13` exports Fuel Type, Bus ID, and Operational Status in that order), or leave blank to export every field.
6. **Custom filename**: Enter a custom filename or accept the displayed default. The exporter creates the `exports/` directory automatically.

## Data Import (CSV / JSON)

`DataImportService` supports importing bus and maintenance records from CSV or JSON files, validating records and skipping duplicates/invalid entries while reporting import summaries.

## Modular Architecture & Javadoc

- `BusQueryService` handles keyword search, field filtering, and sorting.
- `JsonParser` handles low-level JSON parsing for `JsonDataStore`.
- `ImportWizard` and `ExportWizard` handle the interactive console import and export workflows.
- Full Javadoc HTML documentation is generated in `doc/index.html`.

