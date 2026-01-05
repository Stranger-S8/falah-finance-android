package com.falahfinance.falahfinance.ui.zakat;

public final class ZakatCalculator {

    public enum NisabStandard { GOLD, SILVER }

    public static final double ZAKAT_RATE = 0.025; // 2.5% [web:835] (explained in UI/help text)

    public static class Input {
        public double cash;
        public double bank;
        public double investments;
        public double businessInventory;

        public double goldGrams;
        public double goldPricePerGram;

        public double silverGrams;
        public double silverPricePerGram;

        public double debts;

        public NisabStandard nisabStandard = NisabStandard.GOLD;
    }

    public static class Output {
        public final double assetsTotal;
        public final double netZakatable;
        public final double nisabValue;
        public final boolean isAboveNisab;
        public final double zakatDue;

        public Output(double assetsTotal, double netZakatable, double nisabValue,
                      boolean isAboveNisab, double zakatDue) {
            this.assetsTotal = assetsTotal;
            this.netZakatable = netZakatable;
            this.nisabValue = nisabValue;
            this.isAboveNisab = isAboveNisab;
            this.zakatDue = zakatDue;
        }
    }

    private ZakatCalculator() {}

    // Nisab is commonly calculated using value of 85g gold or 595g silver. [web:822]
    public static Output calculate(Input in) {
        double goldValue = safe(in.goldGrams) * safe(in.goldPricePerGram);
        double silverValue = safe(in.silverGrams) * safe(in.silverPricePerGram);

        double assetsTotal =
                safe(in.cash) +
                        safe(in.bank) +
                        safe(in.investments) +
                        safe(in.businessInventory) +
                        goldValue +
                        silverValue;

        double netZakatable = Math.max(0.0, assetsTotal - safe(in.debts));

        double nisabValue;
        if (in.nisabStandard == NisabStandard.SILVER) {
            nisabValue = 595.0 * safe(in.silverPricePerGram);
        } else {
            nisabValue = 85.0 * safe(in.goldPricePerGram);
        }

        boolean above = netZakatable >= nisabValue && nisabValue > 0.0;
        double zakatDue = above ? (netZakatable * ZAKAT_RATE) : 0.0;

        return new Output(assetsTotal, netZakatable, nisabValue, above, zakatDue);
    }

    private static double safe(double v) {
        if (Double.isNaN(v) || Double.isInfinite(v) || v < 0) return 0.0;
        return v;
    }
}
