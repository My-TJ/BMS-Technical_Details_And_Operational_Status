package com.ictuniversity.busmanagement.group2.domain;

/** Represents the technical specifications and operational status of a bus. */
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
    private String operationalStatus;
    private String reasonForUnavailability;

    public Bus(String busId) {
        this.busId = busId == null ? "" : busId.trim();
        this.operationalStatus = "In Service";
        this.reasonForUnavailability = "";
    }

    public String getBusId() { return busId; }
    public String getMake() { return make; }
    public String getModel() { return model; }
    public String getYear() { return year; }
    public String getFuelType() { return fuelType; }
    public String getEngineDetails() { return engineDetails; }
    public String getEnginePower() { return enginePower; }
    public String getEngineTorque() { return engineTorque; }
    public String getTransmission() { return transmission; }
    public String getFuelTankCapacity() { return fuelTankCapacity; }
    public String getFuelConsumption() { return fuelConsumption; }
    public String getSeatingCapacity() { return seatingCapacity; }
    public String getInformationSource() { return informationSource; }
    public String getVerificationDate() { return verificationDate; }
    public String getOperationalStatus() { return operationalStatus; }
    public String getReasonForUnavailability() { return reasonForUnavailability; }

    public void setMake(String make) { this.make = make; }
    public void setModel(String model) { this.model = model; }
    public void setYear(String year) { this.year = year; }
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }
    public void setEngineDetails(String engineDetails) { this.engineDetails = engineDetails; }
    public void setEnginePower(String enginePower) { this.enginePower = enginePower; }
    public void setEngineTorque(String engineTorque) { this.engineTorque = engineTorque; }
    public void setTransmission(String transmission) { this.transmission = transmission; }
    public void setFuelTankCapacity(String fuelTankCapacity) { this.fuelTankCapacity = fuelTankCapacity; }
    public void setFuelConsumption(String fuelConsumption) { this.fuelConsumption = fuelConsumption; }
    public void setSeatingCapacity(String seatingCapacity) { this.seatingCapacity = seatingCapacity; }
    public void setInformationSource(String informationSource) { this.informationSource = informationSource; }
    public void setVerificationDate(String verificationDate) { this.verificationDate = verificationDate; }
    public void setOperationalStatus(String operationalStatus) { this.operationalStatus = operationalStatus; }
    public void setReasonForUnavailability(String reason) { this.reasonForUnavailability = reason; }

    public void setBusId(String busId) {
        if (busId == null || busId.trim().isEmpty()) {
            throw new IllegalArgumentException("Bus ID is required.");
        }
        this.busId = busId.trim();
    }

    public void validate() {
        if (busId == null || busId.trim().isEmpty()) {
            throw new IllegalArgumentException("Bus ID is required.");
        }
        BusStatus status = BusStatus.fromDisplayName(operationalStatus);
        if (status == null) {
            throw new IllegalArgumentException("Invalid operational status: " + operationalStatus);
        }
        if (status != BusStatus.IN_SERVICE
                && (reasonForUnavailability == null || reasonForUnavailability.trim().isEmpty())) {
            throw new IllegalArgumentException("A reason is required when the bus is unavailable.");
        }
    }
}
