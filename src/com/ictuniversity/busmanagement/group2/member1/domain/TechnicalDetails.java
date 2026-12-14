package com.ictuniversity.busmanagement.group2.domain;

/** Grouped technical specification values for a bus. */
public class TechnicalDetails {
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

    /** @return the bus manufacturer/make */
    public String getMake() { return make; }
    /** @param make the bus manufacturer/make */
    public void setMake(String make) { this.make = normalize(make); }
    /** @return the bus model */
    public String getModel() { return model; }
    /** @param model the bus model */
    public void setModel(String model) { this.model = normalize(model); }
    /** @return the model year */
    public String getYear() { return year; }
    /** @param year the model year */
    public void setYear(String year) { this.year = normalize(year); }
    /** @return the fuel type */
    public String getFuelType() { return fuelType; }
    /** @param fuelType the fuel type */
    public void setFuelType(String fuelType) { this.fuelType = normalize(fuelType); }
    /** @return the engine details */
    public String getEngineDetails() { return engineDetails; }
    /** @param engineDetails the engine details */
    public void setEngineDetails(String engineDetails) { this.engineDetails = normalize(engineDetails); }
    /** @return the engine power rating */
    public String getEnginePower() { return enginePower; }
    /** @param enginePower the engine power rating */
    public void setEnginePower(String enginePower) { this.enginePower = normalize(enginePower); }
    /** @return the engine torque rating */
    public String getEngineTorque() { return engineTorque; }
    /** @param engineTorque the engine torque rating */
    public void setEngineTorque(String engineTorque) { this.engineTorque = normalize(engineTorque); }
    /** @return the transmission type */
    public String getTransmission() { return transmission; }
    /** @param transmission the transmission type */
    public void setTransmission(String transmission) { this.transmission = normalize(transmission); }
    /** @return the fuel tank capacity */
    public String getFuelTankCapacity() { return fuelTankCapacity; }
    /** @param value the fuel tank capacity */
    public void setFuelTankCapacity(String value) { this.fuelTankCapacity = normalize(value); }
    /** @return the fuel consumption rate */
    public String getFuelConsumption() { return fuelConsumption; }
    /** @param value the fuel consumption rate */
    public void setFuelConsumption(String value) { this.fuelConsumption = normalize(value); }
    /** @return the seating capacity */
    public String getSeatingCapacity() { return seatingCapacity; }
    /**
     * Sets the seating capacity after validating that it is a non-negative whole number.
     *
     * @param value seating capacity string
     * @throws IllegalArgumentException if {@code value} is negative or not a whole number
     */
    public void setSeatingCapacity(String value) {
        if (value != null && !value.trim().isEmpty()) {
            try {
                int capacity = Integer.parseInt(value.trim());
                if (capacity < 0) throw new IllegalArgumentException("Seating capacity cannot be negative.");
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("Seating capacity must be a whole number.", exception);
            }
        }
        this.seatingCapacity = normalize(value);
    }

    private static String normalize(String value) {
        return value == null ? null : value.trim();
    }
}
