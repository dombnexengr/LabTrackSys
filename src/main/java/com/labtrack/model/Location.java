package com.labtrack.model;

public class Location {

    private int    locationId;
    private String labName;

    public Location() {}

    public Location(int locationId, String labName) {
        this.locationId = locationId;
        this.labName    = labName;
    }

    // Constructor without ID (for INSERT)
    public Location(String labName) {
        this.labName = labName;
    }

    public int    getLocationId() { return locationId; }
    public String getLabName()    { return labName; }

    public void setLocationId(int locationId) { this.locationId = locationId; }
    public void setLabName(String labName)     { this.labName    = labName; }

    @Override
    public String toString() {
        return String.format("[%d] %s", locationId, labName);
    }
}
