package com.labtrack.model;

public class Equipment {

    private int    equipmentId;
    private String name;
    private String category;
    private String status;      // Available | On Loan | Under Maintenance
    private int    locationId;
    private String labName;     // denormalized for display only, not persisted

    public Equipment() {}

    public Equipment(int equipmentId, String name, String category,
                     String status, int locationId) {
        this.equipmentId = equipmentId;
        this.name        = name;
        this.category    = category;
        this.status      = status;
        this.locationId  = locationId;
    }

    // Constructor without ID (for INSERT)
    public Equipment(String name, String category, String status, int locationId) {
        this.name       = name;
        this.category   = category;
        this.status     = status;
        this.locationId = locationId;
    }

    public int    getEquipmentId() { return equipmentId; }
    public String getName()        { return name; }
    public String getCategory()    { return category; }
    public String getStatus()      { return status; }
    public int    getLocationId()  { return locationId; }
    public String getLabName()     { return labName; }

    public void setEquipmentId(int equipmentId) { this.equipmentId = equipmentId; }
    public void setName(String name)             { this.name        = name; }
    public void setCategory(String category)     { this.category    = category; }
    public void setStatus(String status)         { this.status      = status; }
    public void setLocationId(int locationId)    { this.locationId  = locationId; }
    public void setLabName(String labName)       { this.labName     = labName; }

    @Override
    public String toString() {
        String loc = (labName != null) ? labName : "Location ID " + locationId;
        return String.format("[%d] %-30s | %-15s | %-20s | %s",
                equipmentId, name, category, status, loc);
    }
}
