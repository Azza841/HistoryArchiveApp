package com.example.historyarchiveproject.model;

public class Researcher extends Person {
    private String institution;

    public Researcher(String id, String name, String password, String institution) {
        super(id, name, password);
        this.institution = institution;
    }

    public String getInstitution() { return institution; }
    public void setInstitution(String institution) { this.institution = institution; }

    @Override
    public String getRole() { return "Researcher"; }
    //Methods
    public AccessRequest requestAccess(Document d, int days) {
        return new AccessRequest(this, d, days);
    }
}