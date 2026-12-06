package com.ictuniversity.busmanagement.group2;

/**
 * Represente un enregistrement documente de maintenance ou de reparation
 * effectue sur un bus de l'ICT University.
 *
 * @author Groupe 2 - ICT University
 * @version 1.0
 */
public class MaintenanceRecord {

    private String busId;
    private String maintenanceDate;
    private String maintenanceType;
    private String repairDescription;
    private String partsReplaced;
    private String downtime;
    private String informationSource;

    /**
     * Constructeur : cree une fiche complete d'intervention de maintenance.
     */
    public MaintenanceRecord(String busId, String maintenanceDate, String maintenanceType,
                             String repairDescription, String partsReplaced,
                             String downtime, String informationSource) {
        this.busId = busId;
        this.maintenanceDate = maintenanceDate;
        this.maintenanceType = maintenanceType;
        this.repairDescription = repairDescription;
        this.partsReplaced = partsReplaced;
        this.downtime = downtime;
        this.informationSource = informationSource;
    }

    public String getBusId() { return busId; }
    public String getMaintenanceDate() { return maintenanceDate; }
    public String getMaintenanceType() { return maintenanceType; }
    public String getRepairDescription() { return repairDescription; }
    public String getPartsReplaced() { return partsReplaced; }
    public String getDowntime() { return downtime; }
    public String getInformationSource() { return informationSource; }

    /**
     * Affiche proprement les details de cette maintenance dans la console.
     */
    public void displayDetails() {
        System.out.println("----------------------------------------");
        System.out.println("Bus ID            : " + busId);
        System.out.println("Maintenance Date  : " + maintenanceDate);
        System.out.println("Maintenance Type  : " + maintenanceType);
        System.out.println("Repair Description: " + repairDescription);
        System.out.println("Parts Replaced    : " + partsReplaced);
        System.out.println("Downtime          : " + downtime);
        System.out.println("Information Source: " + informationSource);
        System.out.println("----------------------------------------");
    }
}
