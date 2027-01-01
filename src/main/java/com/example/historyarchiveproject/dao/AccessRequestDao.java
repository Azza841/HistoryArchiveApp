package com.example.historyarchiveproject.dao;

import com.example.historyarchiveproject.model.AccessRequest;
import java.util.List;
import java.util.Optional;

public interface AccessRequestDao {
    List<AccessRequest> findAll();
    List<AccessRequest> findByRequester(String requesterId);
    Optional<AccessRequest> findById(int id);
    void insert(AccessRequest request);       // also sets the generated id on the object
    void updateStatus(AccessRequest request);
}