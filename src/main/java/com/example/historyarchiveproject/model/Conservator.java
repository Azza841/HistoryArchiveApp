package com.example.historyarchiveproject.model;

public class Conservator extends Person {
    private String specialty;   // e.g. paper, parchment

    public Conservator(String id, String name, String password, String specialty) {
        super(id, name, password);
        this.specialty = specialty;
    }

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }

    @Override
    public String getRole() { return "Conservator"; }

    public void assessCondition(Document doc, String newCondition) {
        doc.setPhysicalCondition(newCondition);
    }

}