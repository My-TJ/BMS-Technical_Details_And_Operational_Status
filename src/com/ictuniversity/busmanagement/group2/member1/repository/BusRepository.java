package com.ictuniversity.busmanagement.group2.repository;

import com.ictuniversity.busmanagement.group2.domain.Bus;
import java.util.List;

/** Repository operations for bus persistence and retrieval. */
public interface BusRepository {
    /**
     * Returns all stored buses.
     *
     * @return list of all buses
     */
    List<Bus> findAll();

    /**
     * Finds a bus by its unique identifier.
     *
     * @param busId bus identifier
     * @return the matching {@link Bus}, or {@code null} if not found
     */
    Bus findById(String busId);

    /**
     * Persists a new or updated bus.
     *
     * @param bus bus to save
     * @return {@code true} if saved successfully
     */
    boolean save(Bus bus);

    /**
     * Deletes a bus by its unique identifier.
     *
     * @param busId bus identifier
     * @return {@code true} if a bus was deleted
     */
    boolean deleteById(String busId);
}
