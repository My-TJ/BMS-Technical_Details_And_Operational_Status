package com.ictuniversity.busmanagement.group2;

import java.util.ArrayList;

/**
 * Gere le stockage, la recherche, la mise a jour des details techniques,
 * l'etat operationnel et l'historique de maintenance des bus de l'ICT University.
 *
 * @author Groupe 2 - ICT University
 * @version 1.0
 */
public class BusManager {

    private ArrayList<Bus> buses;
    private ArrayList<MaintenanceRecord> maintenanceRecords;

    /**
     * Constructeur : initialise deux listes vides pour les bus et les maintenances.
     */
    public BusManager() {
        buses = new ArrayList<>();
        maintenanceRecords = new ArrayList<>();
    }

    /**
     * Option 1 : Ajoute les details techniques d'un bus dans le registre.
     *
     * @param bus L'objet Bus a enregistrer
     */
    public void addBus(Bus bus) {
        if (findBus(bus.getBusId()) != null) {
            System.out.println("Error: A record for bus ID '" + bus.getBusId() + "' already exists.");
            return;
        }
        buses.add(bus);
        System.out.println("Technical information saved successfully.");
    }

    /**
     * Recherche un bus par son identifiant (insensible aux majuscules/minuscules).
     *
     * @param busId Identifiant du bus fourni par le Groupe 1
     * @return L'objet Bus trouve, ou null s'il n'existe pas
     */
    public Bus findBus(String busId) {
        for (Bus bus : buses) {
            if (bus.getBusId().equalsIgnoreCase(busId.trim())) {
                return bus;
            }
        }
        return null;
    }

    /**
     * Option 2 &amp; 3 : Recherche et affiche la fiche technique d'un bus specifique.
     *
     * @param busId Identifiant du bus a afficher
     */
    public void searchBus(String busId) {
        Bus found = findBus(busId);
        if (found == null) {
            System.out.println("No record found for bus ID: " + busId);
        } else {
            found.displayDetails();
        }
    }

    /**
     * Option 4 : Met a jour les specifications techniques verifiees d'un bus existant.
     */
    public void updateTechnicalDetails(String busId, String fuelType, String engineDetails,
                                       String enginePower, String fuelConsumption,
                                       String infoSource, String verificationDate) {
        Bus bus = findBus(busId);
        if (bus == null) {
            System.out.println("No record found for bus ID: " + busId);
            return;
        }
        bus.setFuelType(fuelType);
        bus.setEngineDetails(engineDetails);
        bus.setEnginePower(enginePower);
        bus.setFuelConsumption(fuelConsumption);
        bus.setInformationSource(infoSource);
        bus.setVerificationDate(verificationDate);
        System.out.println("Technical information updated successfully.");
    }

    /**
     * Option 5 : Met a jour l'etat operationnel d'un bus et enregistre le motif reel.
     */
    public void updateOperationalStatus(String busId, String newStatus, String reason,
                                        String infoSource, String verificationDate) {
        Bus bus = findBus(busId);
        if (bus == null) {
            System.out.println("No record found for bus ID: " + busId);
            return;
        }
        bus.setOperationalStatus(newStatus);
        bus.setInformationSource(infoSource);
        bus.setVerificationDate(verificationDate);
        if (newStatus.equals("In Service")) {
            bus.setReasonForUnavailability("");
        } else {
            bus.setReasonForUnavailability(reason);
        }
        System.out.println("Operational status updated successfully.");
    }

    /**
     * Option 6 : Enregistre une nouvelle intervention de maintenance ou de reparation.
     */
    public void recordMaintenance(MaintenanceRecord record) {
        if (findBus(record.getBusId()) == null) {
            System.out.println("No record found for bus ID: " + record.getBusId()
                    + " — add its technical details first.");
            return;
        }
        maintenanceRecords.add(record);
        System.out.println("Maintenance information saved successfully.");
    }

    /**
     * Option 7 : Affiche tout l'historique de maintenance d'un seul bus.
     */
    public void viewMaintenanceHistory(String busId) {
        if (findBus(busId) == null) {
            System.out.println("No record found for bus ID: " + busId);
            return;
        }
        boolean found = false;
        for (MaintenanceRecord record : maintenanceRecords) {
            if (record.getBusId().equalsIgnoreCase(busId.trim())) {
                record.displayDetails();
                found = true;
            }
        }
        if (!found) {
            System.out.println("No maintenance records found for bus ID: " + busId);
        }
    }

    /**
     * Option 8 : Affiche la liste complete de tous les bus enregistres.
     */
    public void viewAllBuses() {
        if (buses.isEmpty()) {
            System.out.println("No buses have been recorded yet.");
            return;
        }
        for (Bus bus : buses) {
            bus.displayDetails();
        }
    }

    /**
     * Option 9 : Affiche tous les enregistrements de maintenance du systeme.
     */
    public void viewAllMaintenanceRecords() {
        if (maintenanceRecords.isEmpty()) {
            System.out.println("No maintenance records have been recorded yet.");
            return;
        }
        for (MaintenanceRecord record : maintenanceRecords) {
            record.displayDetails();
        }
    }
}