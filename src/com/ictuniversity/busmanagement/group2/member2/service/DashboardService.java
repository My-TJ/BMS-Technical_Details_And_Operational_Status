package com.ictuniversity.busmanagement.group2.service;

import com.ictuniversity.busmanagement.group2.domain.Bus;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Provides immutable dashboard counts. */
public class DashboardService {
    private final Map<String, Integer> counts;

    public DashboardService() {
        counts = new LinkedHashMap<>();
        counts.put("In Service", 0);
        counts.put("Out of Service", 0);
        counts.put("Under Maintenance/Repair", 0);
    }

    public Map<String, Integer> summarize(List<Bus> buses) {
        counts.put("In Service", 0);
        counts.put("Out of Service", 0);
        counts.put("Under Maintenance/Repair", 0);
        if (buses != null) {
            for (Bus bus : buses) {
                String status = bus.getOperationalStatus();
                if (counts.containsKey(status)) {
                    counts.put(status, counts.get(status) + 1);
                }
            }
        }
        return counts;
    }

    public int getTotal(List<Bus> buses) {
        return buses == null ? 0 : buses.size();
    }
}
