package com.example.historyarchiveproject.model;

public class Document {
    private String id;
    private String title;
    private String era;
    private String origin;
    private String type;
    private String physicalCondition;
    private String fondsName;
    private boolean restricted; // specific to the document

    public Document(String id, String title, String era, String origin, String type,
                    String physicalCondition, String fondsName, boolean restricted) {
        this.id = id;
        this.title = title;
        this.era = era;
        this.origin = origin;
        this.type = type;
        this.physicalCondition = physicalCondition;
        this.fondsName = fondsName;
        this.restricted = restricted;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getEra() { return era; }
    public void setEra(String era) { this.era = era; }
    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getPhysicalCondition() { return physicalCondition; }
    public void setPhysicalCondition(String physicalCondition) { this.physicalCondition = physicalCondition; }
    public String getFondsName() { return fondsName; }
    public void setFondsName(String fondsName) { this.fondsName = fondsName; }
    public boolean isRestricted() { return restricted; }
    public void setRestricted(boolean restricted) { this.restricted = restricted; }

    //Methods


    @Override
    public String toString() {
        return id + " | " + title + " | " + era;
    }

    public boolean isUnderRestoration() {
        return physicalCondition.equalsIgnoreCase("needs restoration");
    }
}