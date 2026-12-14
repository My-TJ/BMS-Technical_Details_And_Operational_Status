package com.ictuniversity.busmanagement.group2.repository;

import com.ictuniversity.busmanagement.group2.domain.Bus;
import java.util.List;

/** Repository operations for bus persistence and retrieval. */
public interface BusRepository {
    List<Bus> findAll();
    Bus findById(String busId);
    boolean save(Bus bus);
    boolean deleteById(String busId);
}
