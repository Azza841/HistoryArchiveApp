package com.example.historyarchiveproject.dao;

import com.example.historyarchiveproject.model.Fonds;
import java.util.List;
import java.util.Optional;

public interface FondsDao {
    List<Fonds> findAll();
    Optional<Fonds> findByName(String name);
    void insert(Fonds fonds);
    void update(String oldName, Fonds fonds);   // oldName allows renaming
    void delete(String name);
}