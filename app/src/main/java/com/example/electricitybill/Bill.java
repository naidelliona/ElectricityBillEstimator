package com.example.electricitybill;

public class Bill {
    public long id;
    public String month;
    public int units;
    public double totalCharges;
    public int rebate;
    public double finalCost;

    public Bill(long id, String month, int units, double totalCharges, int rebate, double finalCost) {
        this.id = id;
        this.month = month;
        this.units = units;
        this.totalCharges = totalCharges;
        this.rebate = rebate;
        this.finalCost = finalCost;
    }
}
