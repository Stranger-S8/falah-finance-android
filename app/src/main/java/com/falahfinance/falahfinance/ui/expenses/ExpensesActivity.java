package com.falahfinance.falahfinance.ui.expenses;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.falahfinance.falahfinance.R;
import com.falahfinance.falahfinance.data.local.AppDatabase;
import com.falahfinance.falahfinance.data.local.Expense;
import com.falahfinance.falahfinance.data.local.ExpenseDao;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.View;


public class ExpensesActivity extends AppCompatActivity {

    private ExpenseDao dao;

    private ExpenseAdapter adapter;
    private final List<Expense> items = new ArrayList<>();

    private TextInputEditText etTitle, etAmount;
    private MaterialAutoCompleteTextView etCategory;
    private TextView tvTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expenses);

        View root = findViewById(R.id.rootExpense);

        final int baseLeft = root.getPaddingLeft();
        final int baseTop = root.getPaddingTop();
        final int baseRight = root.getPaddingRight();
        final int baseBottom = root.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );
            v.setPadding(
                    baseLeft + bars.left,
                    baseTop + bars.top,
                    baseRight + bars.right,
                    baseBottom + bars.bottom
            );
            return WindowInsetsCompat.CONSUMED;
        });




        dao = AppDatabase.getInstance(this).expenseDao();

        etTitle = findViewById(R.id.etTitle);
        etAmount = findViewById(R.id.etAmount);
        etCategory = findViewById(R.id.etCategory);
        tvTotal = findViewById(R.id.tvTotal);

        MaterialButton btnAdd = findViewById(R.id.btnAdd);
        MaterialButton btnClear = findViewById(R.id.btnClear);

        RecyclerView rv = findViewById(R.id.rvExpenses);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ExpenseAdapter(items);
        rv.setAdapter(adapter);

        // Categories dropdown (simple MVP)
        String[] categories = {"Food", "Transport", "Bills", "Shopping", "Charity", "Other"};
        etCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, categories));
        etCategory.setText("Food", false);

        btnAdd.setOnClickListener(v -> addExpense());
        btnClear.setOnClickListener(v -> clearAll());

        loadExpenses();
    }

    private void loadExpenses() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<Expense> all = dao.getAll(); // use ORDER BY in query to control order [web:1137]
            runOnUiThread(() -> {
                items.clear();
                items.addAll(all);
                adapter.notifyDataSetChanged(); // refresh list when data changes [web:1152]
                updateTotal();
            });
        });
    }

    private void addExpense() {
        String title = etTitle.getText() == null ? "" : etTitle.getText().toString().trim();
        String category = etCategory.getText() == null ? "" : etCategory.getText().toString().trim();
        String amtStr = etAmount.getText() == null ? "" : etAmount.getText().toString().trim();

        if (title.isEmpty()) {
            Toast.makeText(this, "Enter title", Toast.LENGTH_SHORT).show();
            return;
        }
        if (category.isEmpty()) category = "Other";

        double amount;
        try {
            amount = Double.parseDouble(amtStr);
        } catch (Exception e) {
            Toast.makeText(this, "Enter valid amount", Toast.LENGTH_SHORT).show();
            return;
        }
        if (amount <= 0) {
            Toast.makeText(this, "Amount must be > 0", Toast.LENGTH_SHORT).show();
            return;
        }

        String finalCategory = category;
        Expense expense = new Expense(title, finalCategory, amount, System.currentTimeMillis());

        Executors.newSingleThreadExecutor().execute(() -> {
            dao.insert(expense); // Room insert [web:1138]
            runOnUiThread(() -> {
                etTitle.setText("");
                etAmount.setText("");
                loadExpenses();
            });
        });
    }

    private void clearAll() {
        Executors.newSingleThreadExecutor().execute(() -> {
            dao.deleteAll();
            runOnUiThread(this::loadExpenses);
        });
    }

    private void updateTotal() {
        double total = 0;
        for (Expense e : items) total += e.amount;
        tvTotal.setText(String.format(Locale.US, "Total: %,.2f PKR", total));
    }
}
