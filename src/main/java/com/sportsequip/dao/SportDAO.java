package com.sportsequip.dao;

import com.sportsequip.db.Database;
import com.sportsequip.model.Sport;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SportDAO {

    public List<Sport> getAllSports() throws SQLException {
        List<Sport> sports = new ArrayList<>();
        String sql = "SELECT * FROM sports ORDER BY sport_name";

        try (Connection conn = Database.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                sports.add(new Sport(
                        rs.getInt("sport_id"),
                        rs.getString("sport_name"),
                        rs.getString("description")
                ));
            }
        }
        return sports;
    }

    public boolean sportNameExists(String sportName) throws SQLException {
        String sql = "SELECT COUNT(*) FROM sports WHERE sport_name = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, sportName);
            try (ResultSet rs = pst.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public void addSport(String sportName, String description) throws SQLException {
        String sql = "INSERT INTO sports (sport_name, description) VALUES (?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, sportName);
            pst.setString(2, description);
            pst.executeUpdate();
        }
    }
}
