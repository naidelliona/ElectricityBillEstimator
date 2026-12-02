package com.example.electricitybill;

import java.util.Locale;

/** Calculates the electricity bill using the block tariff. */
public final class BillCalculator {

    // Size of each block in kWh (the last block has no upper limit)
    private static final int[] BLOCK_SIZES = {200, 100, 300, Integer.MAX_VALUE};
    // Rate for each block in RM per kWh (21.8, 33.4, 51.6, 54.6 sen)
    private static final double[] RATES = {0.218, 0.334, 0.516, 0.546};

    private BillCalculator() {
    }

    /** Total charges in RM before rebate. */
    public static double totalCharges(int units) {
        double total = 0;
        int remaining = units;
        for (int i = 0; i < RATES.length && remaining > 0; i++) {
            int used = Math.min(remaining, BLOCK_SIZES[i]);
            total += used * RATES[i];
            remaining -= used;
        }
        return total;
    }

    /** Final cost = total charges - (total charges x rebate %). */
    public static double finalCost(double totalCharges, int rebatePercent) {
        return totalCharges - (totalCharges * rebatePercent / 100.0);
    }

    /** Text showing how each block was charged, e.g. "200 kWh x RM 0.218 = RM 43.60". */
    public static String breakdown(int units) {
        StringBuilder sb = new StringBuilder("Breakdown:");
        int remaining = units;
        for (int i = 0; i < RATES.length && remaining > 0; i++) {
            int used = Math.min(remaining, BLOCK_SIZES[i]);
            sb.append(String.format(Locale.US, "%n%d kWh x RM %.3f = RM %.2f",
                    used, RATES[i], used * RATES[i]));
            remaining -= used;
        }
        return sb.toString();
    }
    public static String rm(double value) {
        return String.format(Locale.US, "RM %.2f", value);
    }
}
