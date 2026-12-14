package com.ictuniversity.busmanagement.group2.service;

import com.ictuniversity.busmanagement.group2.domain.Bus;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Provides immutable dashboard counts. */
public class DashboardService {
    private final Map<String, Integer> counts;

    /** Initializes dashboard status counters to zero. */
    public DashboardService() {
        counts = new LinkedHashMap<>();
        counts.put("In Service", 0);
        counts.put("Out of Service", 0);
        counts.put("Under Maintenance/Repair", 0);
    }

    /**
     * Computes bus counts grouped by operational status.
     *
     * @param buses list of buses to summarize; may be {@code null}
     * @return map of operational status display name to bus count
     */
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

    /**
     * Returns the total number of buses in the given list.
     *
     * @param buses list of buses; may be {@code null}
     * @return total bus count, or {@code 0} if {@code buses} is {@code null}
     */
    public int getTotal(List<Bus> buses) {
        return buses == null ? 0 : buses.size();
    }
}
