package com.example.historyarchiveproject.dao;

import com.example.historyarchiveproject.model.Document;
import java.util.List;
import java.util.Optional;

public interface DocumentDao {
    List<Document> findAll();
    List<Document> findByFonds(String fondsName);
    Optional<Document> findById(String id);
    List<Document> search(String keyword);
    void insert(Document d);
    void update(Document d);
    void delete(String id);
}