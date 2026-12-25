/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.personalfinance.personal.finance.dao;

/**
 *
 * @author Tavleen
 */

import com.personalfinance.personal.finance.db.DBConnection;
import com.personalfinance.personal.finance.model.User;
import com.personalfinance.personal.finance.util.PasswordUtil;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;


public class UserDAO {

    private Connection conn() throws SQLException {
        return DBConnection.getInstance().getConnection();
    }

    /** Returns the new user, or null if the username is already taken. */
    public User register(String username, String password, String fullName) throws
            SQLException {
        String sql = "INSERT INTO users(username, password_hash, full_name) VALUES (?, ?, ?)";
        String hash = PasswordUtil.hash(password);

        try (PreparedStatement ps = conn().prepareStatement(sql,
                PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, username);
            ps.setString(2, hash);
            ps.setString(3, fullName);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return new User.Builder(username, hash)
                        .id(rs.getInt(1))
                        .fullName(fullName)
                        .build();
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            return null;
        }
    }

    public User login(String username, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE username=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
            if(rs.next()) {
                String storedHash = rs.getString("password_hash");
                
                if(PasswordUtil.matches(password, storedHash)) {
                    return new User.Builder(rs.getString("username"), storedHash)
                            .id(rs.getInt("id"))
                            .fullName(rs.getString("full_name"))
                            .avatar(rs.getBytes("avatar"))
                            .build();
                }
            }
            }
        }
        return null;
    }
    
    /** Save a profile photo for the user. */
    public void updateAvatar(int userId, byte[] imageBytes) throws SQLException {
        String sql = "UPDATE users SET avatar = ? WHERE id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setBytes(1, imageBytes);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }
}
