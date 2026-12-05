package bus.update;

import bus.model.Bus;
import java.util.ArrayList;

public class BusUpdater {

    public static Bus findByPlate(ArrayList<Bus> buses, String plateNumber) {
        for (Bus b : buses) {
            if (b.getPlateNumber().equalsIgnoreCase(plateNumber)) {
                return b;
            }
        }
        return null;
    }

    public static boolean updateField(ArrayList<Bus> buses, String plateNumber,
            int fieldNumber, String newValue) {
        Bus bus = findByPlate(buses, plateNumber);
        if (bus == null) {
            return false;
        }
        switch (fieldNumber) {
            case 1:
                bus.setMake(newValue);
                return true;
            case 2:
                bus.setModel(newValue);
                return true;
            case 3:
                bus.setColour(newValue);
                return true;
            case 4:
                try {
                    int seats = Integer.parseInt(newValue.trim());
                    if (seats <= 0)
                        return false;
                    bus.setCapacity(seats);
                    return true;
                } catch (NumberFormatException e) {
                    return false;
                }
            case 5:
                bus.setPhotoPath(newValue);
                return true;
            case 6:
                bus.setOtherDetails(newValue);
                return true;
            default:
                return false;
        }
    }
}