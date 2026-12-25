package com.personalfinance.personal.finance.model;

import java.math.BigDecimal;

/**
 *
 * @author Tavleen
 */
public record Budget(int categoryId, String categoryName, BigDecimal limit, BigDecimal spent) {

    public BigDecimal remaining() {
        return limit.subtract(spent);
    }

    public String status() {
        if (spent.compareTo(limit) > 0) {
            return "Over budget";
        }
        // warn from 80% of the limit
        return spent.compareTo(limit.multiply(new BigDecimal("0.8"))) >= 0 ? "Near limit" : "OK";
    }
}
