package com.falahfinance.falahfinance.data.local;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "expenses")
public class Expense {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public String title;      // e.g. "Pizza", "Bus fare"
    public String category;   // Food, Transport, Bills, Shopping, Charity, Other
    public double amount;     // PKR
    public long createdAt;    // System.currentTimeMillis()

    public Expense(String title, String category, double amount, long createdAt) {
        this.title = title;
        this.category = category;
        this.amount = amount;
        this.createdAt = createdAt;
    }
}
