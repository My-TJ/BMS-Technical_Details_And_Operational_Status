package com.ictuniversity.busmanagement.group2;

/**
 * Represente les specifications techniques et l'etat operationnel
 * d'un bus de l'ICT University.
 *
 * @author Groupe 2 - ICT University
 * @version 1.0
 */
public class Bus {

    private String busId;
    // Temporary compatibility with existing Group 2 classes
private String engineDetails;
private String enginePower;

// Fuel specifications
private String fuelType;
private String fuelTankCapacity;

// Engine specifications
private String engineManufacturer;
private String engineModel;
private String engineCode;
private String engineConfiguration;
private String numberOfCylinders;
private String engineDisplacement;
private String ratedPower;
private String ratedPowerRpm;
private String maximumTorque;
private String torqueRpmRange;

// Transmission and consumption
private String transmission;
private String fuelConsumption;
private String fuelConsumptionUnit;
private String fuelConsumptionBasis;

// Vehicle usage
private String odometerReading;
private String odometerReadingDate;

// Information verification
private String informationSource;
private String personProvidingInformation;
private String verificationDate;
private String verificationStatus;

// Operational information
private String dateTakenOutOfService;
private String currentRepairStage;
private String expectedReturnDate;
private String operationalStatus;
private String reasonForUnavailability;
/**
 * Constructor: creates a new bus using the identification provided by Group 1.
 * By default, the operational status is "Pending Confirmation".
 *
 * @param busId Unique bus identification provided by Group 1.
 */
    public Bus(String busId) {
        this.busId = busId;
    this.operationalStatus = "Pending Confirmation";
        this.reasonForUnavailability = "";
    }

    // ---------- Getters (pour LIRE les informations) ----------
    public String getBusId() { return busId; }
    public String getFuelType() { return fuelType; }
    public String getEngineDetails() { return engineDetails; }
    public String getEnginePower() { return enginePower; }
    public String getFuelConsumption() { return fuelConsumption; }
    public String getInformationSource() { return informationSource; }
    public String getVerificationDate() { return verificationDate; }
    public String getOperationalStatus() { return operationalStatus; }
    public String getReasonForUnavailability() { return reasonForUnavailability; }

    // ---------- Setters (pour MODIFIER les informations) ----------
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }
    public void setEngineDetails(String engineDetails) { this.engineDetails = engineDetails; }
    public void setEnginePower(String enginePower) { this.enginePower = enginePower; }
    public void setFuelConsumption(String fuelConsumption) { this.fuelConsumption = fuelConsumption; }
    public void setInformationSource(String informationSource) { this.informationSource = informationSource; }
    public void setVerificationDate(String verificationDate) { this.verificationDate = verificationDate; }

    public void setOperationalStatus(String operationalStatus) {
        this.operationalStatus = operationalStatus;
    }

    public void setReasonForUnavailability(String reason) {
        this.reasonForUnavailability = reason;
    }

    /**
     * Affiche proprement la fiche technique et l'etat operationnel de ce bus dans la console.
     */
    public void displayDetails() {
        System.out.println("----------------------------------------");
        System.out.println("Bus ID            : " + busId);
        System.out.println("Fuel Type         : " + fuelType);
        System.out.println("Engine Details    : " + engineDetails);
        System.out.println("Engine Power      : " + enginePower);
        System.out.println("Fuel Consumption  : " + fuelConsumption);
        System.out.println("Information Source: " + informationSource);
        System.out.println("Verification Date : " + verificationDate);
        System.out.println("Operational Status: " + operationalStatus);
        if (!operationalStatus.equals("In Service")) {
            System.out.println("Reason            : " + reasonForUnavailability);
        }
        System.out.println("----------------------------------------");
    }
}