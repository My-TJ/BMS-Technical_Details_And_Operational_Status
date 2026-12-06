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
    private String fuelType;
    private String engineDetails;
    private String enginePower;
    private String fuelConsumption;
    private String informationSource;
    private String verificationDate;

    private String operationalStatus;       // "In Service", "Out of Service", "Under Maintenance/Repair"
    private String reasonForUnavailability; // Vide si le bus est "In Service"

    /**
     * Constructeur : cree un nouveau bus avec son identifiant fourni par le Groupe 1.
     * Par defaut, un bus demarre avec le statut "In Service".
     *
     * @param busId Identifiant unique du bus (fourni par le Groupe 1)
     */
    public Bus(String busId) {
        this.busId = busId;
        this.operationalStatus = "In Service";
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