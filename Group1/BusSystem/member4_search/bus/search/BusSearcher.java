package bus.search;

import bus.model.Bus;
import java.util.ArrayList;

public class BusSearcher {

    public static ArrayList<Bus> searchByPlate(ArrayList<Bus> buses, String keyword) {
        ArrayList<Bus> results = new ArrayList<Bus>();
        for (Bus b : buses) {
            if (contains(b.getPlateNumber(), keyword))
                results.add(b);
        }
        return results;
    }

    public static ArrayList<Bus> searchByMake(ArrayList<Bus> buses, String keyword) {
        ArrayList<Bus> results = new ArrayList<Bus>();
        for (Bus b : buses) {
            if (contains(b.getMake(), keyword))
                results.add(b);
        }
        return results;
    }

    public static ArrayList<Bus> searchByColour(ArrayList<Bus> buses, String keyword) {
        ArrayList<Bus> results = new ArrayList<Bus>();
        for (Bus b : buses) {
            if (contains(b.getColour(), keyword))
                results.add(b);
        }
        return results;
    }

    private static boolean contains(String text, String keyword) {
        return text.toLowerCase().contains(keyword.toLowerCase());
    }
}