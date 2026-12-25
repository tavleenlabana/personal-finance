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
import com.personalfinance.personal.finance.model.Transaction;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** All queries are limited to one user, so one user can never touch another's rows. */
public class TransactionDAO {
    private Connection conn() throws SQLException {
        return DBConnection.getInstance().getConnection();
    }

    public void insert(Transaction t) throws SQLException {
        String sql = "INSERT INTO transactions (user_id, category_id, amount, note, receipt, txn_date) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt       (1, t.getUserId());
            ps.setInt       (2, t.getCategoryId());
            ps.setBigDecimal(3, t.getAmount());
            ps.setString    (4, t.getNote());
            ps.setBytes     (5, t.getReceipt());
            ps.setDate      (6, Date.valueOf(t.getDate()));
            ps.executeUpdate();
        }
    }

    /** A null receipt keeps the one already stored. */
    public void update(Transaction t) throws SQLException {
        String sql = "UPDATE transactions SET category_id = ?, amount = ?, note = ?, "
                   + "receipt = COALESCE(?, receipt), txn_date = ? WHERE id = ? AND user_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt       (1, t.getCategoryId());
            ps.setBigDecimal(2, t.getAmount());
            ps.setString    (3, t.getNote());
            ps.setBytes     (4, t.getReceipt());
            ps.setDate      (5, Date.valueOf(t.getDate()));
            ps.setInt       (6, t.getId());
            ps.setInt       (7, t.getUserId());
            ps.executeUpdate();
        }
    }

    public void delete(int transactionId, int userId) throws SQLException {
        String sql = "DELETE FROM transactions WHERE id = ? AND user_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, transactionId);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    /** History, newest first. A null month or type means "no filter". */
    public List<Transaction> find(int userId, YearMonth month, String type) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT t.id, t.user_id, t.category_id, c.name AS cat_name, c.type, "
              + "t.amount, t.note, t.txn_date "
              + "FROM transactions t JOIN categories c ON c.id = t.category_id "
              + "WHERE t.user_id = ?");
        List<Object> params = new ArrayList<>();
        params.add(userId);
        if (month != null) {
            sql.append(" AND t.txn_date BETWEEN ? AND ?");
            params.add(Date.valueOf(month.atDay(1)));
            params.add(Date.valueOf(month.atEndOfMonth()));
        }
        if (type != null) {
            sql.append(" AND c.type = ?");
            params.add(type);
        }
        sql.append(" ORDER BY t.txn_date DESC, t.id DESC");

        List<Transaction> list = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    /** Receipts are loaded only when asked for, so the history list stays light. */
    public byte[] getReceipt(int transactionId, int userId) throws SQLException {
        String sql = "SELECT receipt FROM transactions WHERE id = ? AND user_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, transactionId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBytes(1) : null;
            }
        }
    }

    /** category name to total amount, for a month and type (INCOME/EXPENSE). */
    public Map<String, BigDecimal> getSummaryByCategory(int userId, YearMonth month, String type)
            throws SQLException {
        Map<String, BigDecimal> map = new LinkedHashMap<>();
        for (Transaction t : find(userId, month, type)) {
            map.merge(t.getCategoryName(), t.getAmount(), BigDecimal::add);
        }
        return map;
    }

    /** Returns BigDecimal[]{income, expense}. */
    public BigDecimal[] getMonthTotals(int userId, YearMonth month) throws SQLException {
        BigDecimal income = BigDecimal.ZERO, expense = BigDecimal.ZERO;
        for (Transaction t : find(userId, month, null)) {
            if ("INCOME".equals(t.getType())) income = income.add(t.getAmount());
            else                              expense = expense.add(t.getAmount());
        }
        return new BigDecimal[]{income, expense};
    }

    private Transaction map(ResultSet rs) throws SQLException {
        LocalDate date = rs.getDate("txn_date").toLocalDate();
        return new Transaction.Builder(
                rs.getInt("user_id"),
                rs.getInt("category_id"),
                rs.getBigDecimal("amount"),
                date)
                .id(rs.getInt("id"))
                .categoryName(rs.getString("cat_name"))
                .type(rs.getString("type"))
                .note(rs.getString("note"))
                .build();
    }
}
