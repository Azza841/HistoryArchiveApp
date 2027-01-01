package com.example.historyarchiveproject.service;

import com.example.historyarchiveproject.dao.PersonDao;
import com.example.historyarchiveproject.dao.PersonDaoJdbc;
import com.example.historyarchiveproject.model.Person;

import java.util.Optional;

public class AuthService {
    private final PersonDao personDao;

    public AuthService() { this(new PersonDaoJdbc()); }
    public AuthService(PersonDao personDao) { this.personDao = personDao; }

    /** Business rule: the username must exist and the password must match. */
    public Person login(String username, String password) {
        Optional<Person> found = personDao.findByName(username);
        // Same message for unknown user and wrong password, so nobody can probe usernames
        if (found.isEmpty() || !found.get().checkPassword(password)) {
            throw new IllegalArgumentException("Wrong username or password.");
        }
        return found.get();
    }
}