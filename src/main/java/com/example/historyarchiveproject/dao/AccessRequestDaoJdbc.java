package com.example.historyarchiveproject.dao;

import com.example.historyarchiveproject.model.AccessRequest;
import com.example.historyarchiveproject.model.Document;
import com.example.historyarchiveproject.model.Person;
import com.example.historyarchiveproject.model.Researcher;
import com.example.historyarchiveproject.util.ConnexionBD;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AccessRequestDaoJdbc implements AccessRequestDao {

    private static final String COLS =
            "id, requester_id, document_id, status, request_date, duration_days";

    private final PersonDao personDao = new PersonDaoJdbc();
    private final DocumentDao documentDao = new DocumentDaoJdbc();

    // Rebuilds the full object graph: the table only stores the two ids
    private AccessRequest map(ResultSet rs) throws SQLException {
        Person person = personDao.findById(rs.getString("requester_id"))
                .orElseThrow(() -> new DaoException("Requester not found", null));
        if (!(person instanceof Researcher researcher)) {
            throw new DaoException("Request " + rs.getInt("id") + " is not from a researcher", null);
        }
        Document document = documentDao.findById(rs.getString("document_id"))
                .orElseThrow(() -> new DaoException("Document not found", null));

        return new AccessRequest(
                rs.getInt("id"), researcher, document,
                rs.getString("status"),
                rs.getDate("request_date").toLocalDate(),
                rs.getInt("duration_days"));
    }

    @Override
    public List<AccessRequest> findAll() {
        return query("SELECT " + COLS + " FROM access_request ORDER BY id", null);
    }

    @Override
    public List<AccessRequest> findByRequester(String requesterId) {
        return query("SELECT " + COLS + " FROM access_request WHERE requester_id = ? ORDER BY id",
                requesterId);
    }

    @Override
    public Optional<AccessRequest> findById(int id) {
        String sql = "SELECT " + COLS + " FROM access_request WHERE id = ?";
        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find request " + id, e);
        }
    }

    @Override
    public void insert(AccessRequest r) {
        String sql = "INSERT INTO access_request "
                + "(requester_id, document_id, status, request_date, duration_days) "
                + "VALUES (?,?,?,?,?)";
        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, r.getRequester().getId());
            ps.setString(2, r.getDocument().getId());
            ps.setString(3, r.getStatus());
            ps.setDate(4, Date.valueOf(r.getRequestDate()));
            ps.setInt(5, r.getDurationDays());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) r.setId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to save the request", e);
        }
    }

    @Override
    public void updateStatus(AccessRequest r) {
        String sql = "UPDATE access_request SET status = ? WHERE id = ?";
        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, r.getStatus());
            ps.setInt(2, r.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Failed to update request " + r.getId(), e);
        }
    }

    private List<AccessRequest> query(String sql, String param) {
        List<AccessRequest> list = new ArrayList<>();
        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (param != null) ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DaoException("Failed to load requests", e);
        }
    }
}