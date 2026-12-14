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

    /**
     * Creates a new {@link Bus} initialized with the given ID and default "In Service" status.
     *
     * @param busId unique bus identifier
     */
    public Bus(String busId) {
        this.busId = busId == null ? "" : busId.trim();
        this.operationalStatus = "In Service";
        this.reasonForUnavailability = "";
    }

    /** @return the unique bus identifier */
    public String getBusId() { return busId; }
    /** @return the bus manufacturer/make */
    public String getMake() { return make; }
    /** @return the bus model */
    public String getModel() { return model; }
    /** @return the model year */
    public String getYear() { return year; }
    /** @return the fuel type */
    public String getFuelType() { return fuelType; }
    /** @return the engine details */
    public String getEngineDetails() { return engineDetails; }
    /** @return the engine power rating */
    public String getEnginePower() { return enginePower; }
    /** @return the engine torque rating */
    public String getEngineTorque() { return engineTorque; }
    /** @return the transmission type */
    public String getTransmission() { return transmission; }
    /** @return the fuel tank capacity */
    public String getFuelTankCapacity() { return fuelTankCapacity; }
    /** @return the fuel consumption rate */
    public String getFuelConsumption() { return fuelConsumption; }
    /** @return the seating capacity */
    public String getSeatingCapacity() { return seatingCapacity; }
    /** @return the source of the technical information */
    public String getInformationSource() { return informationSource; }
    /** @return the verification date string */
    public String getVerificationDate() { return verificationDate; }
    /** @return the current operational status display name */
    public String getOperationalStatus() { return operationalStatus; }
    /** @return the reason for unavailability, if any */
    public String getReasonForUnavailability() { return reasonForUnavailability; }

    /** @param make the bus manufacturer/make */
    public void setMake(String make) { this.make = make; }
    /** @param model the bus model */
    public void setModel(String model) { this.model = model; }
    /** @param year the model year */
    public void setYear(String year) { this.year = year; }
    /** @param fuelType the fuel type */
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }
    /** @param engineDetails the engine details */
    public void setEngineDetails(String engineDetails) { this.engineDetails = engineDetails; }
    /** @param enginePower the engine power rating */
    public void setEnginePower(String enginePower) { this.enginePower = enginePower; }
    /** @param engineTorque the engine torque rating */
    public void setEngineTorque(String engineTorque) { this.engineTorque = engineTorque; }
    /** @param transmission the transmission type */
    public void setTransmission(String transmission) { this.transmission = transmission; }
    /** @param fuelTankCapacity the fuel tank capacity */
    public void setFuelTankCapacity(String fuelTankCapacity) { this.fuelTankCapacity = fuelTankCapacity; }
    /** @param fuelConsumption the fuel consumption rate */
    public void setFuelConsumption(String fuelConsumption) { this.fuelConsumption = fuelConsumption; }
    /** @param seatingCapacity the seating capacity */
    public void setSeatingCapacity(String seatingCapacity) { this.seatingCapacity = seatingCapacity; }
    /** @param informationSource the source of technical information */
    public void setInformationSource(String informationSource) { this.informationSource = informationSource; }
    /** @param verificationDate the verification date string */
    public void setVerificationDate(String verificationDate) { this.verificationDate = verificationDate; }
    /** @param operationalStatus the operational status display name */
    public void setOperationalStatus(String operationalStatus) { this.operationalStatus = operationalStatus; }
    /** @param reason the reason for unavailability */
    public void setReasonForUnavailability(String reason) { this.reasonForUnavailability = reason; }

    /**
     * Sets the unique bus identifier.
     *
     * @param busId non-blank bus identifier
     * @throws IllegalArgumentException if {@code busId} is null or blank
     */
    public void setBusId(String busId) {
        if (busId == null || busId.trim().isEmpty()) {
            throw new IllegalArgumentException("Bus ID is required.");
        }
        this.busId = busId.trim();
    }

    /**
     * Validates that the bus has a non-blank ID, a valid operational status,
     * and a reason when not in service.
     *
     * @throws IllegalArgumentException if any required field or invariant is invalid
     */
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
