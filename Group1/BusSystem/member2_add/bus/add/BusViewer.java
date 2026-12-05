package bus.add;

import bus.model.Bus;
import java.util.ArrayList;

public class BusViewer {

    public static void viewAll(ArrayList<Bus> buses) {
        if (buses.isEmpty()) {
            System.out.println("No buses registered yet.");
            return;
        }
        System.out.println("---- BUS REGISTER (" + buses.size() + " buses) ----");
        int number = 1;
        for (Bus b : buses) {
            System.out.println(number + ". " + b);
            number++;
        }
    }

    public static void viewBus(Bus bus) {
        System.out.println(bus);
    }
}