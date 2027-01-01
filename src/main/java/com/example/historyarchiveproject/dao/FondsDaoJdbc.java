package com.example.historyarchiveproject.dao;

import com.example.historyarchiveproject.model.Fonds;
import com.example.historyarchiveproject.util.ConnexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FondsDaoJdbc implements FondsDao {

    private Fonds map(ResultSet rs) throws SQLException {
        return new Fonds(rs.getString("name"),
                rs.getString("biographical_note"),
                rs.getString("access_condition"));
    }

    @Override
    public List<Fonds> findAll() {
        String sql = "SELECT name, biographical_note, access_condition FROM fonds ORDER BY name";
        List<Fonds> list = new ArrayList<>();
        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
            return list;
        } catch (SQLException e) {
            throw new DaoException("Failed to load fonds", e);
        }
    }

    @Override
    public Optional<Fonds> findByName(String name) {
        String sql = "SELECT name, biographical_note, access_condition FROM fonds WHERE name = ?";
        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find fonds " + name, e);
        }
    }

    @Override
    public void insert(Fonds f) {
        String sql = "INSERT INTO fonds (name, biographical_note, access_condition) VALUES (?,?,?)";
        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, f.getName());
            ps.setString(2, f.getBiographicalNote());
            ps.setString(3, f.getAccessCondition());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Failed to insert fonds " + f.getName(), e);
        }
    }

    // If the name changes, the FOREIGN KEY ... ON UPDATE CASCADE updates document.fonds_name
    @Override
    public void update(String oldName, Fonds f) {
        String sql = "UPDATE fonds SET name = ?, biographical_note = ?, access_condition = ? WHERE name = ?";
        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, f.getName());
            ps.setString(2, f.getBiographicalNote());
            ps.setString(3, f.getAccessCondition());
            ps.setString(4, oldName);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Failed to update fonds " + oldName, e);
        }
    }

    // ON DELETE CASCADE also deletes the fonds' documents (and their access requests)
    @Override
    public void delete(String name) {
        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM fonds WHERE name = ?")) {
            ps.setString(1, name);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Failed to delete fonds " + name, e);
        }
    }
}