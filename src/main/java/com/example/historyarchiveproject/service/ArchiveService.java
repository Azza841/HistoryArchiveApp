package com.example.historyarchiveproject.service;

import com.example.historyarchiveproject.dao.DocumentDao;
import com.example.historyarchiveproject.dao.DocumentDaoJdbc;
import com.example.historyarchiveproject.dao.FondsDao;
import com.example.historyarchiveproject.dao.FondsDaoJdbc;
import com.example.historyarchiveproject.model.Archivist;
import com.example.historyarchiveproject.model.Conservator;
import com.example.historyarchiveproject.model.Document;
import com.example.historyarchiveproject.model.Fonds;

import java.util.List;

/** Business rules only. The controllers have already checked the format of the data. */
public class ArchiveService {
    private final FondsDao fondsDao;
    private final DocumentDao documentDao;

    public ArchiveService() {
        this(new FondsDaoJdbc(), new DocumentDaoJdbc());
    }

    public ArchiveService(FondsDao fondsDao, DocumentDao documentDao) {
        this.fondsDao = fondsDao;
        this.documentDao = documentDao;
    }

    // ---------- reading ----------

    public List<Fonds> listFonds() { return fondsDao.findAll(); }

    public List<Document> listAllDocuments() { return documentDao.findAll(); }

    public List<Document> listDocuments(Fonds fonds) {
        return documentDao.findByFonds(fonds.getName());
    }

    public List<Document> search(String keyword) {
        return documentDao.search(keyword);
    }

    // ---------- conservator ----------

    /** Business rule: only a conservator changes a document's physical condition. */
    public void assessCondition(Conservator conservator, Document doc, String newCondition) {
        conservator.assessCondition(doc, newCondition);   // updates the object
        documentDao.update(doc);                          // saves it in MySQL
    }

    // ---------- archivist: documents ----------

    public void addDocument(Archivist archivist, Document d) {
        if (documentDao.findById(d.getId()).isPresent())
            throw new IllegalArgumentException("A document with ID " + d.getId() + " already exists.");
        if (fondsDao.findByName(d.getFondsName()).isEmpty())
            throw new IllegalArgumentException("This fonds does not exist.");
        documentDao.insert(d);
    }

    public void updateDocument(Archivist archivist, Document d) {
        if (documentDao.findById(d.getId()).isEmpty())
            throw new IllegalArgumentException("This document no longer exists.");
        if (fondsDao.findByName(d.getFondsName()).isEmpty())
            throw new IllegalArgumentException("This fonds does not exist.");
        documentDao.update(d);
    }

    public void deleteDocument(Archivist archivist, Document d) {
        documentDao.delete(d.getId());   // its access requests are deleted by the database (CASCADE)
    }

    // ---------- archivist: fonds ----------

    public void addFonds(Archivist archivist, Fonds f) {
        if (fondsDao.findByName(f.getName()).isPresent())
            throw new IllegalArgumentException("A fonds named \"" + f.getName() + "\" already exists.");
        fondsDao.insert(f);
    }

    public void updateFonds(Archivist archivist, String oldName, Fonds f) {
        if (fondsDao.findByName(oldName).isEmpty())
            throw new IllegalArgumentException("This fonds no longer exists.");
        boolean renamed = !oldName.equals(f.getName());
        if (renamed && fondsDao.findByName(f.getName()).isPresent())
            throw new IllegalArgumentException("A fonds named \"" + f.getName() + "\" already exists.");
        fondsDao.update(oldName, f);
    }

    public void deleteFonds(Archivist archivist, Fonds f) {
        fondsDao.delete(f.getName());    // its documents are deleted by the database (CASCADE)
    }
}