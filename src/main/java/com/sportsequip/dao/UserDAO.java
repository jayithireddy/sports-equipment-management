package com.sportsequip.dao;

import com.sportsequip.db.Database;
import com.sportsequip.model.User;
import com.sportsequip.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    /**
     * Returns the matching User if the username, password and role are all
     * correct, otherwise returns null.
     */
    public User login(String username, String plainPassword, String role) throws SQLException {
        String hashed = PasswordUtil.hash(plainPassword);
        String sql = "SELECT * FROM users WHERE username = ? AND password_hash = ? AND role = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, username);
            pst.setString(2, hashed);
            pst.setString(3, role);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("role"),
                            rs.getString("full_name"),
                            rs.getString("email")
                    );
                }
                return null;
            }
        }
    }
}
