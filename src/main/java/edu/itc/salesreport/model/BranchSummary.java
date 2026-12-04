package edu.itc.salesreport.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

public record BranchSummary(
        String branch,
        BigDecimal revenue,
        BigDecimal discounts,
        long receipts,
        Map<String, BigDecimal> revenueByCategory,
        List<ProductTotal> topProducts,
        Map<PaymentMethod, BigDecimal> revenueByPayment
) {
    public BranchSummary {
        revenueByCategory = Map.copyOf(revenueByCategory);
        topProducts = List.copyOf(topProducts);
        revenueByPayment = Map.copyOf(revenueByPayment);
    }

    public BigDecimal averageBasket() {
        return receipts == 0 ? BigDecimal.ZERO.setScale(2)
                : revenue.divide(BigDecimal.valueOf(receipts), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal totalRevenue() {
        return revenue;
    }

    public BigDecimal totalDiscount() {
        return discounts;
    }

    public int receiptCount() {
        return (int) receipts;
    }

    public Map<PaymentMethod, BigDecimal> revenueByPaymentMethod() {
        return revenueByPayment;
    }

    public int rejectedCount() {
        return 0;
    }
}
