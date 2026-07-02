package com.sportsequip.model;

public class Sport {
    private int sportId;
    private String sportName;
    private String description;

    public Sport(int sportId, String sportName, String description) {
        this.sportId = sportId;
        this.sportName = sportName;
        this.description = description;
    }

    public int getSportId() { return sportId; }
    public String getSportName() { return sportName; }
    public String getDescription() { return description; }

    @Override
    public String toString() {
        return sportName;
    }
}
