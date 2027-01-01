package com.example.historyarchiveproject.model;

import java.time.LocalDate;

public class AccessRequest {
    private int id;
    private Researcher requester;
    private Document document;
    private String status;          // "pending", "approved" or "denied"
    private LocalDate requestDate;
    private int durationDays; // is it best to use a class like Period?
    // 1) For a NEW request created by a researcher (id is assigned by MySQL on insert)
    public AccessRequest(Researcher requester, Document document, int durationDays) {
        this.requester = requester;
        this.document = document;
        this.status = "pending";
        this.requestDate = LocalDate.now();
        this.durationDays = durationDays;
    }

    // 2) For a request LOADED from the database (used by AccessRequestDaoJdbc)
    public AccessRequest(int id, Researcher requester, Document document,
                         String status, LocalDate requestDate, int durationDays) {
        this.id = id;
        this.requester = requester;
        this.document = document;
        this.status = status;
        this.requestDate = requestDate;
        this.durationDays = durationDays;
    }

    public Researcher getRequester() { return requester; }
    public void setRequester(Researcher requester) { this.requester = requester; }
    public Document getDocument() { return document; }
    public void setDocument(Document document) { this.document = document; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDate requestDate) { this.requestDate = requestDate; }

    public int getDurationDays() {return durationDays;}
    public void setDurationDays(int durationDays) {this.durationDays = durationDays;}
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    //Methods
    public void approve() {
        this.status = "approved";
    }

    public void deny() {
        this.status = "denied";
    }

    public boolean isPending() {
        return status.equals("pending");
    }

    public LocalDate getEndDate() {
        return requestDate.plusDays(durationDays);
    }
    @Override
    public String toString() {
        return document.getTitle() + " | " + requester.getName() + " | " + status;
    }
}