package com.example.historyarchiveproject.dao;

import com.example.historyarchiveproject.model.Archivist;
import com.example.historyarchiveproject.model.Conservator;
import com.example.historyarchiveproject.model.Person;
import com.example.historyarchiveproject.model.Researcher;
import com.example.historyarchiveproject.util.ConnexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class PersonDaoJdbc implements PersonDao {

    private static final String COLS =
            "id, name, password, role, institution, office, specialty";

    @Override
    public Optional<Person> findByName(String name) {
        return findOne("SELECT " + COLS + " FROM person WHERE name = ?", name);
    }

    @Override
    public Optional<Person> findById(String id) {
        return findOne("SELECT " + COLS + " FROM person WHERE id = ?", id);
    }

    private Optional<Person> findOne(String sql, String param) {
        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to read person", e);
        }
    }

    // The role column decides which subclass is built (polymorphism)
    private Person map(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        String name = rs.getString("name");
        String password = rs.getString("password");
        String role = rs.getString("role");

        return switch (role) {
            case "Researcher"  -> new Researcher(id, name, password, rs.getString("institution"));
            case "Archivist"   -> new Archivist(id, name, password, rs.getString("office"));
            case "Conservator" -> new Conservator(id, name, password, rs.getString("specialty"));
            default -> throw new DaoException("Unknown role in database: " + role, null);
        };
    }
}