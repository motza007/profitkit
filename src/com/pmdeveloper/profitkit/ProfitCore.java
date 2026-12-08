package com.pmdeveloper.profitkit;

public final class ProfitCore {
    private ProfitCore() {}

    public enum Platform { SHOPEE, TIKTOK, LAZADA, GLOBAL }

    public static final class Preset {
        public final double commissionPct;
        public final double paymentPct;
        public final double affPct;
        public final double vatPct;
        public Preset(double commissionPct, double paymentPct, double affPct, double vatPct) {
            this.commissionPct = commissionPct; this.paymentPct = paymentPct; this.affPct = affPct; this.vatPct = vatPct;
        }
    }

    public static Preset presetFor(Platform p) {
        switch (p) {
            case SHOPEE: return new Preset(6.42, 3.21, 2.0, 7.0);
            case TIKTOK: return new Preset(5.35, 3.21, 5.0, 7.0);
            case LAZADA: return new Preset(4.28, 3.21, 2.0, 7.0);
            default:     return new Preset(3.50, 2.90, 0.0, 0.0);
        }
    }

    public static final class CalcResult {
        public final double netRevenue;
        public final double feesTotal;
        public final double netProfit;
        public final double marginPct;
        public final double breakEvenRoas;
        public final double minPrice20Pct;

        public CalcResult(double netRevenue, double feesTotal, double netProfit, double marginPct, double breakEvenRoas, double minPrice20Pct) {
            this.netRevenue = netRevenue; this.feesTotal = feesTotal; this.netProfit = netProfit;
            this.marginPct = marginPct; this.breakEvenRoas = breakEvenRoas; this.minPrice20Pct = minPrice20Pct;
        }
    }

    public static CalcResult calculate(
            double salePrice, double sellerVoucher, double unitCost,
            double packAndShipCost, double adCostPerOrder,
            double commissionPct, double paymentPct, double affPct, double feeVatPct) {
        double effPrice = Math.max(0.0, salePrice - Math.max(0.0, sellerVoucher));
        double baseFeeRate = Math.max(0.0, commissionPct + paymentPct + affPct) / 100.0;
        double feeMultiplier = 1.0 + Math.max(0.0, feeVatPct) / 100.0;
        double fees = effPrice * baseFeeRate * feeMultiplier;
        double totalCost = Math.max(0.0, unitCost) + Math.max(0.0, packAndShipCost) + Math.max(0.0, adCostPerOrder) + fees;
        double profit = effPrice - totalCost;
        double margin = effPrice > 0.001 ? (profit / effPrice) * 100.0 : 0.0;
        double profitBeforeAds = effPrice - Math.max(0.0, unitCost) - Math.max(0.0, packAndShipCost) - fees;
        double roas = profitBeforeAds > 0.001 ? (effPrice / profitBeforeAds) : 99.9;
        double denom = 1.0 - (baseFeeRate * feeMultiplier) - 0.20;
        double min20 = denom > 0.05 ? (Math.max(0.0, unitCost) + Math.max(0.0, packAndShipCost) + Math.max(0.0, adCostPerOrder)) / denom : effPrice * 2.0;
        return new CalcResult(effPrice, fees, profit, margin, roas, min20);
    }
}
