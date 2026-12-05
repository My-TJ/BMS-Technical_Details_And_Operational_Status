package bus.add;

import bus.model.Bus;
import java.util.ArrayList;

public class BusAdder {

    public static boolean addBus(ArrayList<Bus> buses, Bus newBus) {
        for (Bus b : buses) {
            if (b.getPlateNumber().equalsIgnoreCase(newBus.getPlateNumber())) {
                return false;
            }
        }
        buses.add(newBus);
        return true;
    }
}