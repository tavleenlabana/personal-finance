package com.personalfinance.personal.finance.dao;

import com.personalfinance.personal.finance.db.DBConnection;
import com.personalfinance.personal.finance.model.Budget;
import java.math.BigDecimal;
import java.sql.*;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Tavleen
 */
public class BudgetDAO {

    private Connection conn() throws SQLException {
        return DBConnection.getInstance().getConnection();
    }

    /** Creates the budget, or replaces the limit if one already exists. */
    public void save(int userId, int categoryId, YearMonth month, BigDecimal limit)
            throws SQLException {
        String sql = "INSERT INTO budgets (user_id, category_id, budget_month, budget_year, limit_amount) "
                   + "VALUES (?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE limit_amount = VALUES(limit_amount)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, categoryId);
            ps.setInt(3, month.getMonthValue());
            ps.setInt(4, month.getYear());
            ps.setBigDecimal(5, limit);
            ps.executeUpdate();
        }
    }

    public void delete(int userId, int categoryId, YearMonth month) throws SQLException {
        String sql = "DELETE FROM budgets WHERE user_id = ? AND category_id = ? "
                   + "AND budget_month = ? AND budget_year = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, categoryId);
            ps.setInt(3, month.getMonthValue());
            ps.setInt(4, month.getYear());
            ps.executeUpdate();
        }
    }

    /** Budgets of a month, each with the amount spent in that category. */
    public List<Budget> getByMonth(int userId, YearMonth month) throws SQLException {
        String sql = "SELECT b.category_id, c.name, b.limit_amount, COALESCE(SUM(t.amount), 0) AS spent "
                   + "FROM budgets b JOIN categories c ON c.id = b.category_id "
                   + "LEFT JOIN transactions t ON t.user_id = b.user_id AND t.category_id = b.category_id "
                   + "AND t.txn_date BETWEEN ? AND ? "
                   + "WHERE b.user_id = ? AND b.budget_month = ? AND b.budget_year = ? "
                   + "GROUP BY b.category_id, c.name, b.limit_amount ORDER BY c.name";
        List<Budget> list = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(month.atDay(1)));
            ps.setDate(2, Date.valueOf(month.atEndOfMonth()));
            ps.setInt(3, userId);
            ps.setInt(4, month.getMonthValue());
            ps.setInt(5, month.getYear());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Budget(rs.getInt("category_id"), rs.getString("name"),
                            rs.getBigDecimal("limit_amount"), rs.getBigDecimal("spent")));
                }
            }
        }
        return list;
    }
}
