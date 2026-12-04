# ICT University Bus Management System --- Group 2

## Project Overview

The **Bus Management System** is a Java project for ICT University,
developed for the Java Programming 1 course by the Department of
Software Engineering.

This documentation describes **Group 2's console-based prototype**,
which focuses on managing the technical details and operational status
of the university's actual buses.

  Project detail         Description
  ---------------------- ------------------------------
  Project                Bus Management System
  Assignment             Problem 1 --- Bus Management
  Group                  Group 2
  University             ICT University
  Department             Software Engineering
  Course                 Java Programming 1
  Programming language   Java
  Prototype type         Console-based application
  Academic year          2026/2027

## 1. Group 2's Scope and Responsibilities

Group 2 is responsible for two main areas:

1.  **Technical details management** --- collecting, storing,
    displaying, searching and updating verified technical information
    about the university buses.
2.  **Operational status and maintenance management** --- recording each
    bus's operational condition, documenting reasons for unavailability,
    and managing available maintenance and repair information.

### Coordination with Group 1

Bus registration, inventory and bus identification are the
responsibility of **Group 1**. Group 2 uses the corresponding bus
identification references supplied by Group 1. Group 2 does not take
over bus registration or inventory management.

## 2. System Objectives

The prototype is intended to demonstrate how a Java console application
can:

-   Enter and manage verified technical information about university
    buses.
-   Display available fuel types, engine details, engine power and fuel
    consumption.
-   Search for existing bus technical records.
-   Update technical information when verified corrections or new
    information become available.
-   Record whether a bus is in service, out of service or under
    maintenance/repair.
-   Update a bus's operational status.
-   Record actual, documented reasons for bus unavailability.
-   Store and retrieve available maintenance and repair records.

## 3. Main Menu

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

## 4. Information Managed by the System

### 4.1 Bus Technical Details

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

### 4.2 Operational Status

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

### 4.3 Maintenance and Repair Records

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

## 5. System Functions

  -----------------------------------------------------------------------
  Menu option                         Function
  ----------------------------------- -----------------------------------
  1\. Add Bus Technical Details       Enter verified technical
                                      information for an existing bus.

  2\. View Bus Technical Details      Display the available technical
                                      specifications of a selected bus.

  3\. Search for a Bus                Locate a bus using its existing
                                      identification reference.

  4\. Update Bus Technical Details    Update technical information when
                                      verified information or corrections
                                      become available.

  5\. Update Operational Status       Set the bus status and record the
                                      reason when it is unavailable.

  6\. Record Maintenance/Repairs      Store available maintenance and
                                      repair information.

  7\. View Maintenance History        Display the available maintenance
                                      and repair history of a selected
                                      bus.

  8\. View All Buses                  Display the technical information
                                      and operational status of all
                                      recorded buses.

  9\. View All Maintenance Records    Display all maintenance records
                                      stored in the application.

  10\. Exit                           Terminate the application.
  -----------------------------------------------------------------------

## 6. Proposed Input and Output

The following examples illustrate the expected interaction. Bracketed
values are placeholders, not actual ICT University bus information.

### 6.1 Adding Technical Details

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

### 6.2 Updating Operational Status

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

### 6.3 Displaying Bus Information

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

Actual information should be entered only after verification with the
university's authorized records.

## 7. Proposed Java Class Structure

The application is designed around Object-Oriented Programming
principles.

### 7.1 `BusTechnicalDetails`

Represents the technical and operational information associated with a
bus.

Proposed attributes:

-   Bus identification
-   Fuel type
-   Engine details
-   Engine power
-   Fuel consumption
-   Operational status
-   Reason for unavailability
-   Information source
-   Verification date

### 7.2 `MaintenanceRecord`

Manages maintenance and repair information.

Proposed attributes:

-   Bus identification
-   Maintenance date
-   Maintenance type
-   Repair description
-   Parts replaced
-   Downtime
-   Information source

### 7.3 `BusManager`

Manages bus technical records and operational information.

Proposed responsibilities and methods:

-   Add bus records
-   Search for buses
-   Update technical details
-   Update operational status
-   Record maintenance information
-   Display bus records

### 7.4 `Main`

Contains the `main` method and the console menu through which the user
interacts with the application.

## 8. System Workflow

The proposed application follows this sequence:

1.  **Start application:** The user executes the Java program.
2.  **Display main menu:** The system displays the available operations.
3.  **User selection:** The user enters a menu number.
4.  **Process request:** The system executes the selected operation.
5.  **Display result:** The system displays the requested information or
    a confirmation message.
6.  **Return to main menu:** The application returns to the menu after
    completing the operation.
7.  **Exit:** The application terminates when the user selects Exit.

## 9. Requirements

### 9.1 Hardware Requirements

-   Laptop or desktop computer.
-   Working keyboard.
-   Sufficient memory and storage to run a Java development environment.

### 9.2 Software Requirements

-   Windows or another compatible operating system.
-   Java Development Kit (JDK).
-   Visual Studio Code (VS Code) or another Java-compatible development
    environment.

### 9.3 Java Concepts

The proposed application uses the following Java and Object-Oriented
Programming concepts:

-   Classes and objects
-   Constructors
-   Methods
-   Encapsulation
-   Getters and setters
-   `ArrayList`
-   Conditional statements
-   Loops
-   `switch` statements
-   Exception handling

## 10. Group Responsibilities

The group consists of three members. The proposed division of work is:

### Group Member 1 --- Technical Information Management

-   Collect verified fuel-type information.
-   Obtain engine details and engine power.
-   Collect fuel-consumption information where available.
-   Participate in designing the technical information module.
-   Assist in entering and verifying technical records.

### Group Member 2 --- Operational Status and Maintenance Management

-   Investigate the operational condition of the university buses.
-   Identify buses in service, out of service and under
    maintenance/repair.
-   Collect available maintenance and repair histories.
-   Obtain documented reasons for bus unavailability.
-   Participate in developing the operational status and maintenance
    functions.

### Group Member 3 --- System Design, Integration and Testing

-   Participate in system analysis and design.
-   Coordinate the Java class structure.
-   Assist in integrating the different system functions.
-   Participate in testing and debugging.
-   Assist in preparing project documentation.

### Joint Responsibilities

All three members participate in:

-   Information verification
-   Programming
-   Testing
-   Documentation
-   Final presentation

## 11. Testing Plan

The prototype should be tested against the following expected results:

  -----------------------------------------------------------------------
  Test                                Expected result
  ----------------------------------- -----------------------------------
  Add bus technical details           Technical information is saved.

  Search for an existing bus          The correct bus record is
                                      displayed.

  Search for an unknown bus           A record-not-found message appears.

  Update technical information        The new verified information is
                                      saved.

  Update status to In Service         The operational status is updated.

  Update status to Out of Service     The reason for unavailability is
                                      recorded.

  Update status to Under              The maintenance reason is recorded.
  Maintenance/Repair                  

  Record maintenance                  Maintenance information is saved.

  View maintenance history            Available records are displayed.

  Enter an invalid menu choice        An appropriate error message
                                      appears.
  -----------------------------------------------------------------------

## 12. Expected Results

At the completion of the prototype and subsequent development, Group 2
expects to deliver:

1.  A Java-based console application for managing the technical details
    of university buses.
2.  An organized register containing available and verified technical
    specifications.
3.  A system for recording and updating bus operational statuses.
4.  A function for recording actual reasons for bus unavailability.
5.  A maintenance and repair information management function.
6.  A display of the technical specifications and operational condition
    of recorded buses.

The intended contribution to Problem 1 is an up-to-date register showing
the actual buses, their specifications and whether each bus can
currently be used.

## 13. Prototype Limitations

The initial console-based prototype is a demonstration of the proposed
system's structure and operations. Its limitations include:

-   It depends on the availability of verified ICT University bus
    information.
-   Unavailable technical specifications must not be invented or
    estimated.
-   The initial version may use temporary in-memory storage during
    demonstration.
-   Permanent data storage and additional security controls will be
    considered during development of the complete functional
    application.
-   Access to sensitive university records requires authorization.
-   The prototype covers only Group 2's assigned responsibilities.

## 14. Project Boundary

The project must maintain the division of responsibilities between the
groups:

-   **Group 1:** Bus registration, inventory and identification.
-   **Group 2:** Technical details, operational status, maintenance and
    repair information.

Group 2 uses bus identification references provided by Group 1 rather
than independently managing the university's bus inventory.

## 15. Conclusion

The Group 2 Console-Based Prototype demonstrates how Java can be used to
manage the technical details and operational status of ICT University's
actual buses.

It provides proposed functions for entering, viewing, searching and
updating technical information, recording operational status,
documenting reasons for unavailability, and managing available
maintenance records.

The prototype is intended to serve as the foundation for the subsequent
development, testing and implementation of the complete functional Java
application.

------------------------------------------------------------------------

## Core Purpose

The system should make it possible to answer three questions about every
recorded bus:

1.  **What are its technical specifications?**
2.  **What is its current operational condition?**
3.  **What maintenance or repair history is available?**

These three questions define the central responsibility of Group 2.
