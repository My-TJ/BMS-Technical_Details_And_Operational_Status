/*
 * RESTRUCTURING NOTES — EXISTING CLASS
 * Keep temporarily for application compatibility.
 * Add: TechnicalDetails, OperationalStatus, and VerificationInfo composition.
 * Separate: remove display/console behavior and move it to ConsoleFormatter.
 * Rename/replace: status strings with BusStatus and normalize bus IDs.
 * Owner: Member 1 (domain model and data).
 */
package com.ictuniversity.busmanagement.group2;

/**
 * Represents the technical specifications and operational status
 * of an ICT University bus.
 *
 * @author Group 2 - ICT University
 * @version 1.0
 */
public class Bus {

    private String busId;
    private String make;
    private String model;
    private String year;
    private String fuelType;
    private String engineDetails;
    private String enginePower;
    private String engineTorque;
    private String transmission;
    private String fuelTankCapacity;
    private String fuelConsumption;
    private String seatingCapacity;
    private String informationSource;
    private String verificationDate;

    private String operationalStatus;       // "In Service", "Out of Service", "Under Maintenance/Repair"
    private String reasonForUnavailability; // Empty if the bus is "In Service"

    /**
     * Constructor: creates a new bus with its ID provided by Group 1.
     * By default, a bus starts with the status "In Service".
     *
     * @param busId the unique bus ID (provided by Group 1)
     */
    public Bus(String busId) {
        this.busId = busId;
        this.operationalStatus = "In Service";
        this.reasonForUnavailability = "";
    }

    // ---------- Getters (to READ information) ----------
    public String getBusId() { 
        return busId; }
    public String getMake() { return make; }
    public String getModel() { return model; }
    public String getYear() { return year; }
    public String getFuelType() { 
        return fuelType; }
    public String getEngineDetails() { 
        return engineDetails; }
    public String getEnginePower() { 
        return enginePower; }
    public String getEngineTorque() { return engineTorque; }
    public String getTransmission() { return transmission; }
    public String getFuelTankCapacity() { return fuelTankCapacity; }
    public String getFuelConsumption() { 
        return fuelConsumption; }
    public String getSeatingCapacity() { return seatingCapacity; }
    public String getInformationSource() { 
        return informationSource; }
    public String getVerificationDate() { 
        return verificationDate; }
    public String getOperationalStatus() { 
        return operationalStatus; }
    public String getReasonForUnavailability() { 
        return reasonForUnavailability; }

    // ---------- Setters (to MODIFY information) ----------
    public void setFuelType(String fuelType) { 
        this.fuelType = fuelType; }
    public void setMake(String make) { this.make = make; }
    public void setModel(String model) { this.model = model; }
    public void setYear(String year) { this.year = year; }
    public void setEngineDetails(String engineDetails) { 
        this.engineDetails = engineDetails; }
    public void setEnginePower(String enginePower) { 
        this.enginePower = enginePower; }
    public void setEngineTorque(String engineTorque) { this.engineTorque = engineTorque; }
    public void setTransmission(String transmission) { this.transmission = transmission; }
    public void setFuelTankCapacity(String fuelTankCapacity) { this.fuelTankCapacity = fuelTankCapacity; }
    public void setFuelConsumption(String fuelConsumption) { 
        this.fuelConsumption = fuelConsumption; }
    public void setSeatingCapacity(String seatingCapacity) { this.seatingCapacity = seatingCapacity; }
    public void setInformationSource(String informationSource) { 
        this.informationSource = informationSource; }
    public void setVerificationDate(String verificationDate) { 
        this.verificationDate = verificationDate; }

    public void setOperationalStatus(String operationalStatus) {
        this.operationalStatus = operationalStatus;
    }

    public void setReasonForUnavailability(String reason) {
        this.reasonForUnavailability = reason;
    }

    /**
     * Prints this bus's technical record and operational status to the console.
     */
    public void displayDetails() {
        System.out.println("----------------------------------------");
        System.out.println("Bus ID            : " + busId);
        printIfAvailable("Make              : ", make);
        printIfAvailable("Model             : ", model);
        printIfAvailable("Year              : ", year);
        printValue("Fuel Type         : ", fuelType);
        printValue("Engine Details    : ", engineDetails);
        printValue("Engine Power      : ", enginePower);
        printIfAvailable("Engine Torque     : ", engineTorque);
        printIfAvailable("Transmission      : ", transmission);
        printIfAvailable("Fuel Tank Capacity: ", fuelTankCapacity);
        printValue("Fuel Consumption  : ", fuelConsumption);
        printIfAvailable("Seating Capacity  : ", seatingCapacity);
        printValue("Information Source: ", informationSource);
        printValue("Verification Date : ", verificationDate);
        printValue("Operational Status: ", operationalStatus);
        if (operationalStatus != null && !operationalStatus.equals("In Service")) {
            printValue("Reason            : ", reasonForUnavailability);
        }
        System.out.println("----------------------------------------");
    }

    private void printIfAvailable(String label, String value) {
        if (value != null && !value.trim().isEmpty()) {
            System.out.println(label + value);
        }
    }

    private void printValue(String label, String value) {
        System.out.println(label + (value == null || value.trim().isEmpty()
                ? "Pending confirmation" : value));
    }
}
