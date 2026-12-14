package com.ictuniversity.busmanagement.group2.repository;

import com.ictuniversity.busmanagement.group2.domain.Bus;
import java.util.List;

/**
 * Member 1 scaffold: upgrades older JSON structures to the current data format.
 */
public class DataMigrationService {
    // TODO [Member 1]: add version detection and migrations while preserving old backups.

    /**
     * Applies compatibility migrations to loaded bus records.
     *
     * @param buses list of buses to migrate; ignored if {@code null}
     */
    public void migrate(List<Bus> buses) {
        if (buses == null) {
            return;
        }
        for (Bus bus : buses) {
            if (bus.getOperationalStatus() == null
                    || bus.getOperationalStatus().trim().isEmpty()) {
                bus.setOperationalStatus("In Service");
            }
            if (bus.getReasonForUnavailability() == null) {
                bus.setReasonForUnavailability("");
            }
        }
    }
}
