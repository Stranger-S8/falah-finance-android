package com.falahfinance.falahfinance.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ExpenseDao {

    @Insert
    long insert(Expense expense); // Room inserts entity into table [web:1138]

    @Query("SELECT * FROM expenses ORDER BY createdAt DESC")
    List<Expense> getAll();

    @Query("DELETE FROM expenses")
    void deleteAll();
}
