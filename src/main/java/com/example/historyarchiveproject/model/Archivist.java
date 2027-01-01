package com.example.historyarchiveproject.model;

public class Archivist extends Person {
    private String office;

    public Archivist(String id, String name, String password, String office) {
        super(id, name, password);
        this.office = office;
    }
    public String getOffice() { return office; }
    public void setOffice(String office) { this.office = office; }

    @Override
    public String getRole() { return "Archivist"; }


}