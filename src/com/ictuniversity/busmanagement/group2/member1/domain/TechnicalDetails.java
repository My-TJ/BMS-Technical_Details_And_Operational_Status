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

    public String getMake() { return make; }
    public void setMake(String make) { this.make = normalize(make); }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = normalize(model); }
    public String getYear() { return year; }
    public void setYear(String year) { this.year = normalize(year); }
    public String getFuelType() { return fuelType; }
    public void setFuelType(String fuelType) { this.fuelType = normalize(fuelType); }
    public String getEngineDetails() { return engineDetails; }
    public void setEngineDetails(String engineDetails) { this.engineDetails = normalize(engineDetails); }
    public String getEnginePower() { return enginePower; }
    public void setEnginePower(String enginePower) { this.enginePower = normalize(enginePower); }
    public String getEngineTorque() { return engineTorque; }
    public void setEngineTorque(String engineTorque) { this.engineTorque = normalize(engineTorque); }
    public String getTransmission() { return transmission; }
    public void setTransmission(String transmission) { this.transmission = normalize(transmission); }
    public String getFuelTankCapacity() { return fuelTankCapacity; }
    public void setFuelTankCapacity(String value) { this.fuelTankCapacity = normalize(value); }
    public String getFuelConsumption() { return fuelConsumption; }
    public void setFuelConsumption(String value) { this.fuelConsumption = normalize(value); }
    public String getSeatingCapacity() { return seatingCapacity; }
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
