# Project Review and Improvement Specification

## 1. Project Summary

This project is a Java console application for Group 2 of the ICT University Bus Management System. It manages:

- Bus technical specifications
- Operational status and unavailability reasons
- Maintenance and repair history
- Preloaded bus information
- Case-insensitive bus ID search
- Menu-based user interaction

The current implementation is suitable for a first prototype, but it would benefit from stronger validation, persistence, clearer separation of concerns, automated testing, and a more polished interface.

## 2. Current Strengths

- The project has a clear package and class structure.
- `BusManager` keeps buses and maintenance records in separate collections.
- Duplicate bus IDs are prevented.
- Bus IDs are searched case-insensitively.
- Date input is validated in `DD/MM/YYYY` format.
- Required text fields are validated in the console interface.
- The system has helpful preloaded records for Yutong and Toyota Coaster buses.
- The Linux launcher compiles and runs the application automatically.
- JavaDoc and generated HTML documentation are already present.

## 3. Design Issues to Improve

### 3.1 Data Persistence

Currently, all buses and maintenance records disappear when the application closes. Add a storage mechanism that survives restarts.

Recommended approach:

1. Save and load data using JSON.
2. Keep `buses.json` as the data file instead of only as a reference copy.
3. Write changes atomically so corrupted or half-written files do not damage existing data.
4. Create a backup before replacing the data file.
5. Show a clear error message if loading or saving fails.

Avoid using Java object serialization; JSON is easier to inspect, back up, and exchange with other system groups.

### 3.2 Consistent Data Model

Standardize names and values across the project:

- Use `IN_SERVICE`, `OUT_OF_SERVICE`, and `UNDER_MAINTENANCE` as internal status codes.
- Convert these codes to user-friendly text only when displaying them.
- Store bus IDs in a normalized format, such as `BUS-COASTER-01`.
- Use a dedicated date type or ISO date format (`yyyy-MM-dd`) for internal storage while continuing to accept `DD/MM/YYYY` from users.
- Decide whether seating capacity is an integer and enforce that type.
- Replace free-text downtime with a numeric value plus a unit or with documented start/end dates.

### 3.3 Input and Domain Validation

Add validation to the model and manager, not only in `Main`.

Important rules:

- Bus ID must not be blank and must be unique.
- Status must be one of the three approved values.
- A reason is mandatory for `Out of Service` and `Under Maintenance/Repair`.
- In-service buses must not retain an obsolete unavailability reason.
- Maintenance dates must not be blank or invalid.
- Maintenance records must reference an existing bus.
- Numeric fields must reject negative or malformed values.
- String fields must not contain accidental leading or trailing spaces.

### 3.4 BusManager Improvements

The manager should expose clear, typed operations instead of returning success only through printed text.

Suggested improvements:

- Separate validation from console output.
- Add methods for adding, updating, searching, listing, and sorting records.
- Return a result object or boolean so the caller knows whether an operation succeeded.
- Sort view results by bus ID for predictable output.
- Add maintenance-record search and sorting by date.
- Add summary methods such as counts by status.
- Make the collection private and protect it from unintended external mutation.

### 3.5 User Interface Improvements

For the console version:

- Add a colored or clearly separated header and section titles.
- Use ANSI colors only when the terminal supports them.
- Display an operation number and confirmation result for every successful action.
- Add a confirmation prompt before destructive or sensitive operations.
- Improve menu layout and display the menu again after cancellation.
- Provide a `Back` or `Cancel` option for long prompts.
- Use table-style output for bus lists.
- Add a small legend explaining verification and pending values.
- Show a banner only once where appropriate instead of repeated decorative lines.

A future GUI could use JavaFX or Swing. JavaFX would provide a cleaner modern interface, while Swing would require fewer setup changes for an introductory Java project.

## 4. Maintainability and Recommended Additional Classes

The application should use more, smaller classes with clearly separated responsibilities. The current `Main` class contains menu navigation and input/formatting logic, while `BusManager` also mixes storage and presentation behavior. Splitting these responsibilities will make the project easier for four members to develop, test, and review safely.

### 4.1 Core Separation Principles

- Keep domain classes responsible for representing and validating their own data.
- Keep application services responsible for coordinating operations.
- Keep input/output classes responsible for user interaction only.
- Keep storage classes responsible for reading and writing data.
- Do not print success or error messages from domain or persistence classes.
- Pass typed objects and results between classes instead of relying on large `String` parameter lists.
- Avoid static access to shared application state.

### 4.2 Suggested Domain and Enum Classes

- `BusStatus` — enum containing `IN_SERVICE`, `OUT_OF_SERVICE`, and `UNDER_MAINTENANCE`, together with display names.
- `VerificationInfo` — value object for information source and verification date.
- `TechnicalDetails` — groups make, model, year, fuel type, engine, transmission, capacity, consumption, and other specifications.
- `OperationalStatus` — groups the current status and reason for unavailability.
- `MaintenanceType` — enum for approved maintenance categories such as preventive, corrective, inspection, or repair.
- `DateRange` or `DowntimePeriod` — represents downtime with validated start and end values instead of an unstructured text field.

These classes should be introduced gradually. A complete refactor is less risky if existing public behavior remains compatible during migration.

### 4.3 Suggested Service Classes

- `BusService` — adds, searches, updates, validates, and lists buses.
- `MaintenanceService` — creates and updates maintenance records and calculates maintenance history.
- `OperationalStatusService` — changes status and applies status-specific validation rules.
- `DashboardService` — provides counts and summary values for the interface.
- `ReportService` — generates text, CSV, or printable summaries.

`BusManager` may remain as a compatibility facade, but new features should be placed in the appropriate services rather than continuing to add methods to it.

### 4.4 Suggested Input and Output Classes

- `ConsoleMenu` — displays menu headings and controls the menu loop.
- `ConsolePrompts` — centralizes prompts and reads input.
- `InputValidator` — validates integer, date, text, status, and numeric input.
- `ConsoleFormatter` — formats tables, headers, success messages, and bus details.
- `ConsoleInputReader` — handles common cancellation and re-entry behavior.

This will reduce the size of `Main` and prevent formatting code from being duplicated across menu options.

### 4.5 Suggested Persistence Classes

- `DataStore` interface — defines load and save operations.
- `JsonDataStore` — implements JSON persistence.
- `Repository` interfaces or classes — define bus and maintenance-record data access.
- `DataMigrationService` — upgrades older JSON structures to the newest format.
- `BackupService` — creates timestamped backups before destructive writes.

Business logic should depend on a repository interface rather than directly calling file-handling methods. This makes unit testing possible without real disk access.

### 4.6 Suggested Application Support Classes

- `AppConfig` — stores file paths and application defaults.
- `OperationResult` — carries success, error code, and user-facing message.
- `ValidationResult` — carries field-specific validation errors.
- `AuditEntry` — records who or what changed a field, the previous value, and the change date.
- `CsvExporter` or `ReportExporter` — separates export formats from domain and console code.

### 4.7 Package Organization

For maintainability, organize by responsibility rather than placing every class in one package:

```text
com.ictuniversity.busmanagement.group2
├── app         // application startup and dependency setup
├── domain      // Bus, MaintenanceRecord, enums, and value objects
├── service     // business operations and validation coordination
├── repository  // persistence interfaces and implementations
├── console     // menus, prompts, and output formatting
├── report      // reports and exports
└── test        // unit and integration tests
```

If this package structure is too advanced for the course, a simpler layered structure may be used while preserving the same separation of responsibilities.

### 4.8 Refactoring Stages

1. Extract input and output formatting from `Main`.
2. Extract status and date validation into dedicated utility or domain classes.
3. Split large `BusManager` responsibilities into buses, status, maintenance, and dashboard services.
4. Add interfaces around persistence and repositories.
5. Introduce JSON storage after service boundaries are stable.
6. Replace direct text comparisons with enums or constants.
7. Add tests after each extracted class instead of waiting until the end.

### 4.9 Maintainability Acceptance Criteria

- No menu handler should contain complex domain rules or direct file access.
- No service should print directly to `System.out`.
- No storage class should decide whether a bus update is valid according to business rules.
- `BusManager` should be reasonably small or act as a compatibility facade.
- A change to console formatting should not require changes to `Bus` or `BusManager`.
- A change to JSON storage should not require changing menu handlers.
- Each class should normally have one main responsibility.
- New features should have a corresponding unit test or integration test.

## 5. Suggested New Features

### Priority 1 — Essential

- Save and load all data from disk.
- Add update and delete operations for maintenance records.
- Add partial bus-record updates instead of replacing every technical field.
- Add record timestamps for auditability.
- Improve error messages and invalid-date handling.
- Add unit tests for managers and domain classes.
- Add sorting and filtering.

### Priority 2 — Useful

- Add a combined search by ID, make, model, status, or fuel type.
- Generate service alerts for overdue maintenance.
- Maintain a `createdAt` and `updatedAt` timestamp for each record.
- Generate printable bus cards and maintenance reports.
- Export lists to CSV or PDF.
- Add maintenance cost and mileage fields.
- Add next scheduled service date.

### Priority 3 — Advanced

- Add user accounts and roles.
- Restrict updates to authorized users.
- Create a complete audit log.
- Add a graphical dashboard.
- Share data with the other Group 1 and Group 3 modules through a stable service or file format.
- Add data backup and restore functions.

## 6. Testing Strategy

Create tests for:

- Loading preloaded buses
- Duplicate bus IDs
- Case-insensitive search
- Invalid and valid statuses
- Required reason for unavailable buses
- Clearing the reason when a bus returns to service
- Maintenance records for unknown buses
- Maintenance history for buses with and without records
- Valid and invalid dates
- Empty and whitespace-only input
- Save/load round trips
- Missing or corrupted JSON file handling

For this console project, use JUnit 5 if it can be included without conflict. If JUnit is not allowed, maintain a small `MainTest` or assert-based test runner, but JUnit is preferable for repeatable testing.

## 7. Known Areas to Verify in the Current Code

- `updateOperationalStatus` compares status using `equals("In Service")`; use a status enum or constants to prevent spelling errors.
- `findBus` assumes `busId` and stored bus IDs are valid and calls `trim()` only on the search argument. Normalize all inputs before storage.
- The Yutong preloaded record does not set its verification date or information source.
- The Coaster JSON has `operationalStatus: null`, while the Java object defaults the status to `In Service`.
- The JSON structure is not currently loaded by `BusManager`; the manager duplicates the JSON data manually.
- `buses.json` uses a numeric seating capacity, but `Bus.seatingCapacity` is a `String`.
- The maintenance model is missing its own ID and record timestamps.
- The project has no automated tests.
- The console menu has repeated search and view operations (options 2 and 3 are both implemented through `searchBus`).
- The build scripts should be checked for cross-platform consistency before submission.
- `build.sh` is clean, but the JAR built by that script is not included in the README's generated-file assumptions.

## 8. Four-Member Team Plan

### Member 1 — Domain Model and Data

Responsibilities:

- Refactor `Bus` and `MaintenanceRecord`.
- Add enums or constants for status values.
- Add validation and normalization.
- Define and implement the JSON schema.

### Member 2 — Business Logic

Responsibilities:

- Improve `BusManager` operations.
- Implement search, filtering, sorting, persistence, and maintenance history.
- Prevent invalid cross-record operations.
- Document public methods.

### Member 3 — Console Interface and Usability

Responsibilities:

- Improve `Main` menu design.
- Add better input prompts and cancellation handling.
- Format tables and status summaries.
- Improve success and error feedback.

### Member 4 — Quality and Documentation

Responsibilities:

- Write unit tests.
- Maintain a test checklist.
- Update `README.md` and JavaDoc.
- Test build scripts and JAR execution.
- Prepare screenshots or terminal recordings for submission.

Everyone should review pull requests that affect shared classes. No member should push directly to the main branch for final work.

## 9. Git and Submission Workflow

- Create one branch per feature, for example `feature/json-persistence`.
- Use commits that describe one change.
- Add files only when they belong in the project; do not commit generated build output or personal editor settings.
- Review changes before merging.
- Use a shared task board with `To Do`, `In Progress`, and `Done` columns.
- Hold a short integration meeting after each major feature.
- Preserve the README run instructions.
- Update documentation whenever menu options or data fields change.

Suggested milestone schedule:

1. Stabilize the model and validation.
2. Add persistence and testing.
3. Improve the console interface.
4. Integrate and test all features.
5. Produce documentation and a final presentation/demo.

## 10. Recommended File Structure

```text
src/
└── com/ictuniversity/busmanagement/group2/
    ├── app/
    │   ├── Main.java
    │   └── AppConfig.java
    ├── domain/
    │   ├── Bus.java
    │   ├── BusStatus.java
    │   ├── TechnicalDetails.java
    │   ├── OperationalStatus.java
    │   ├── VerificationInfo.java
    │   └── MaintenanceRecord.java
    ├── service/
    │   ├── BusService.java
    │   ├── MaintenanceService.java
    │   ├── OperationalStatusService.java
    │   └── DashboardService.java
    ├── repository/
    │   ├── BusRepository.java
    │   ├── MaintenanceRepository.java
    │   ├── DataStore.java
    │   └── JsonDataStore.java
    ├── console/
    │   ├── ConsoleMenu.java
    │   ├── ConsolePrompts.java
    │   ├── ConsoleFormatter.java
    │   └── InputValidator.java
    ├── report/
    │   ├── ReportService.java
    │   └── CsvExporter.java
    └── test/
        ├── BusTest.java
        ├── BusServiceTest.java
        └── JsonDataStoreTest.java
```

Existing classes may remain temporarily in their original package while the team migrates functionality. The `BusManager` compatibility class should be retained only until new classes are integrated and tested.

## 11. Data Quality Rules

- Distinguish manufacturer information from field verification.
- Keep a source and verification date for every changed technical or operational field.
- Mark values not verified on the actual bus as `Pending verification`.
- Do not present estimated or reference values as confirmed facts.
- Preserve old values in an audit log if updates are implemented.

## 12. Minimum Release Checklist

- [ ] Data remains available after application restarts.
- [ ] No duplicate bus IDs can be stored.
- [ ] Search is normalized and case-insensitive.
- [ ] All menu options work correctly.
- [ ] Invalid menu, date, and numeric inputs are handled safely.
- [ ] Operational reasons are mandatory when unavailable.
- [ ] Maintenance records require a valid bus ID.
- [ ] The display clearly separates verified and pending information.
- [ ] The application compiles from a clean checkout.
- [ ] `run.sh` and `run.bat` are tested where possible.
- [ ] README instructions match the submitted application.
- [ ] Tests pass before merging to the main branch.
- [ ] JavaDoc has no broken or misleading class descriptions.

## 13. Final Recommendation

The strongest next step is to add persistent JSON storage and central validation before further visual features. This will make the application more dependable and allow all four members to test features against a shared data model. Once persistence is stable, the team can improve the console presentation and decide whether to move to a JavaFX/Swing dashboard for a more polished final presentation.
