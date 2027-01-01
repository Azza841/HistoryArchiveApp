package com.example.historyarchiveproject.model;

import java.util.ArrayList;
import java.util.List;

public class Fonds {
    private String name;
    private String biographicalNote;
    private String accessCondition; // restriction for the whole collection as per donor aggreement
    private ArrayList<Document> documents;

    public Fonds(String name, String biographicalNote, String accessCondition) {
        this.name = name;
        this.biographicalNote = biographicalNote;
        this.accessCondition = accessCondition;
        this.documents = new ArrayList<>();
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBiographicalNote() { return biographicalNote; }
    public void setBiographicalNote(String biographicalNote) { this.biographicalNote = biographicalNote; }
    public String getAccessCondition() { return accessCondition; }
    public void setAccessCondition(String accessCondition) { this.accessCondition = accessCondition; }
    public ArrayList<Document> getDocuments() { return documents; }
    public void setDocuments(ArrayList<Document> documents) { this.documents = documents; }

    //Methods
    //public void addDocument(Document d) { documents.add(d); }
    //public void removeDocument( Document d ){ documents.remove(d);}
    /*public List<Document> search(String keyword) {
        List<Document> results = new ArrayList<>();
        String k = keyword.toLowerCase();
        for (Document d : documents) {
            if (d.getTitle().toLowerCase().contains(k)
                    || d.getEra().toLowerCase().contains(k)
                    || d.getOrigin().toLowerCase().contains(k)
                    || d.getType().toLowerCase().contains(k)) {
                results.add(d);
            }
        }
        return results;
    }*/

    @Override
    public String toString() { return name; }
}