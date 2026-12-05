package bus.model;

public class Bus {

    private String plateNumber;
    private String make;
    private String model;
    private String colour;
    private int capacity;
    private String photoPath;
    private String otherDetails;

    public Bus(String plateNumber, String make, String model, String colour,
            int capacity, String photoPath, String otherDetails) {
        this.plateNumber = plateNumber;
        this.make = make;
        this.model = model;
        this.colour = colour;
        this.capacity = capacity;
        this.photoPath = photoPath;
        this.otherDetails = otherDetails;
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public String getMake() {
        return make;
    }

    public String getModel() {
        return model;
    }

    public String getColour() {
        return colour;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public String getOtherDetails() {
        return otherDetails;
    }

    public void setMake(String make) {
        this.make = make;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public void setColour(String colour) {
        this.colour = colour;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }

    public void setOtherDetails(String otherDetails) {
        this.otherDetails = otherDetails;
    }

    @Override
    public String toString() {
        return "Plate: " + plateNumber
                + " | Make: " + make
                + " | Model: " + model
                + " | Colour: " + colour
                + " | Seats: " + capacity
                + " | Photo: " + photoPath
                + " | Other: " + otherDetails;
    }
}