package edu.itc.salesreport.model;

import java.math.BigDecimal;

public record ProductTotal(String sku, String productName, BigDecimal revenue, long quantity) {
    public BigDecimal totalRevenue() {
        return revenue;
    }

    public long totalQuantity() {
        return quantity;
    }
}
