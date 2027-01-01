package com.example.historyarchiveproject.dao;

import com.example.historyarchiveproject.model.Document;
import com.example.historyarchiveproject.util.ConnexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DocumentDaoJdbc implements DocumentDao {

    private static final String COLS =
            "id, title, era, origin, type, physical_condition, fonds_name, restricted";

    private Document map(ResultSet rs) throws SQLException {
        return new Document(
                rs.getString("id"),
                rs.getString("title"),
                rs.getString("era"),
                rs.getString("origin"),
                rs.getString("type"),
                rs.getString("physical_condition"),
                rs.getString("fonds_name"),
                rs.getBoolean("restricted"));
    }

    @Override
    public List<Document> findAll() {
        String sql = "SELECT " + COLS + " FROM document ORDER BY id";
        List<Document> list = new ArrayList<>();
        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
            return list;
        } catch (SQLException e) {
            throw new DaoException("Failed to load documents", e);
        }
    }

    @Override
    public List<Document> findByFonds(String fondsName) {
        String sql = "SELECT " + COLS + " FROM document WHERE fonds_name = ? ORDER BY id";
        List<Document> list = new ArrayList<>();
        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, fondsName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DaoException("Failed to load documents of " + fondsName, e);
        }
    }

    @Override
    public Optional<Document> findById(String id) {
        String sql = "SELECT " + COLS + " FROM document WHERE id = ?";
        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find document " + id, e);
        }
    }

    @Override
    public List<Document> search(String keyword) {
        String sql = "SELECT " + COLS + " FROM document "
                + "WHERE LOWER(title) LIKE ? OR LOWER(era) LIKE ? "
                + "OR LOWER(origin) LIKE ? OR LOWER(type) LIKE ? ORDER BY id";
        String pattern = "%" + keyword.toLowerCase() + "%";
        List<Document> list = new ArrayList<>();
        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) ps.setString(i, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DaoException("Search failed", e);
        }
    }

    @Override
    public void insert(Document d) {
        String sql = "INSERT INTO document (" + COLS + ") VALUES (?,?,?,?,?,?,?,?)";
        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, d.getId());
            ps.setString(2, d.getTitle());
            ps.setString(3, d.getEra());
            ps.setString(4, d.getOrigin());
            ps.setString(5, d.getType());
            ps.setString(6, d.getPhysicalCondition());
            ps.setString(7, d.getFondsName());
            ps.setBoolean(8, d.isRestricted());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Failed to insert document " + d.getId(), e);
        }
    }

    @Override
    public void update(Document d) {
        String sql = "UPDATE document SET title = ?, era = ?, origin = ?, type = ?, "
                + "physical_condition = ?, fonds_name = ?, restricted = ? WHERE id = ?";
        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, d.getTitle());
            ps.setString(2, d.getEra());
            ps.setString(3, d.getOrigin());
            ps.setString(4, d.getType());
            ps.setString(5, d.getPhysicalCondition());
            ps.setString(6, d.getFondsName());
            ps.setBoolean(7, d.isRestricted());
            ps.setString(8, d.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Failed to update document " + d.getId(), e);
        }
    }

    @Override
    public void delete(String id) {
        String sql = "DELETE FROM document WHERE id = ?";
        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Failed to delete document " + id, e);
        }
    }
}