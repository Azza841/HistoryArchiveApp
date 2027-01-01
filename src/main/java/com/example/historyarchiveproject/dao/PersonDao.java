package com.example.historyarchiveproject.dao;

import com.example.historyarchiveproject.model.Person;
import java.util.Optional;

public interface PersonDao {
    Optional<Person> findByName(String name);
    Optional<Person> findById(String id);
}