package com.example.historyarchiveproject.service;

import com.example.historyarchiveproject.dao.AccessRequestDao;
import com.example.historyarchiveproject.dao.AccessRequestDaoJdbc;
import com.example.historyarchiveproject.model.AccessRequest;
import com.example.historyarchiveproject.model.Archivist;
import com.example.historyarchiveproject.model.Document;
import com.example.historyarchiveproject.model.Researcher;

import java.time.LocalDate;
import java.util.List;

/** Business rules only. The controllers have already checked the format of the data. */
public class RequestService {
    private final AccessRequestDao dao;

    public RequestService() { this(new AccessRequestDaoJdbc()); }
    public RequestService(AccessRequestDao dao) { this.dao = dao; }

    public AccessRequest submit(Researcher researcher, Document doc, int days) {
        // No duplicate: a pending request or a still-active approval already exists
        for (AccessRequest r : dao.findByRequester(researcher.getId())) {
            if (!r.getDocument().getId().equals(doc.getId())) continue;
            if (r.isPending()) {
                throw new IllegalArgumentException("You already have a pending request for this document.");
            }
            if (r.getStatus().equals("approved") && !LocalDate.now().isAfter(r.getEndDate())) {
                throw new IllegalArgumentException("You already have access to this document until "
                        + r.getEndDate() + ".");
            }
        }

        AccessRequest request = researcher.requestAccess(doc, days);
        dao.insert(request);
        return request;
    }

    public List<AccessRequest> listAll(boolean pendingOnly) {
        List<AccessRequest> all = dao.findAll();
        return pendingOnly ? all.stream().filter(AccessRequest::isPending).toList() : all;
    }

    public List<AccessRequest> listFor(Researcher researcher) {
        return dao.findByRequester(researcher.getId());
    }

    // Only an Archivist can decide (enforced by the parameter type)
    public AccessRequest approve(Archivist archivist, AccessRequest request) {
        AccessRequest fresh = loadDecidable(request);
        fresh.approve();
        dao.updateStatus(fresh);
        return fresh;
    }

    public AccessRequest deny(Archivist archivist, AccessRequest request) {
        AccessRequest fresh = loadDecidable(request);
        fresh.deny();
        dao.updateStatus(fresh);
        return fresh;
    }

    // Reloads from the DB so the rules use current data, not what the screen showed earlier
    private AccessRequest loadDecidable(AccessRequest request) {
        AccessRequest fresh = dao.findById(request.getId())
                .orElseThrow(() -> new IllegalArgumentException("This request no longer exists."));
        if (!fresh.isPending()) {
            throw new IllegalArgumentException("This request has already been handled.");
        }
        if (fresh.getDocument().isUnderRestoration()) {
            throw new IllegalArgumentException(
                    "This document is under restoration: approval and denial are blocked.");
        }
        return fresh;
    }
}