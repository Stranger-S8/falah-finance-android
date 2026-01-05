package com.falahfinance.falahfinance.ui.zakat;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.ComponentActivity;

import com.falahfinance.falahfinance.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

public class ZakatActivity extends ComponentActivity {

    private ZakatCalculator.NisabStandard nisabStandard = ZakatCalculator.NisabStandard.GOLD;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_zakat);

        TextInputLayout tilCash = findViewById(R.id.tilCash);
        TextInputLayout tilBank = findViewById(R.id.tilBank);
        TextInputLayout tilInvestments = findViewById(R.id.tilInvestments);
        TextInputLayout tilBusiness = findViewById(R.id.tilBusiness);
        TextInputLayout tilDebts = findViewById(R.id.tilDebts);

        TextInputLayout tilGoldGrams = findViewById(R.id.tilGoldGrams);
        TextInputLayout tilGoldPrice = findViewById(R.id.tilGoldPrice);
        TextInputLayout tilSilverGrams = findViewById(R.id.tilSilverGrams);
        TextInputLayout tilSilverPrice = findViewById(R.id.tilSilverPrice);

        TextInputEditText etCash = findViewById(R.id.etCash);
        TextInputEditText etBank = findViewById(R.id.etBank);
        TextInputEditText etInvestments = findViewById(R.id.etInvestments);
        TextInputEditText etBusiness = findViewById(R.id.etBusiness);
        TextInputEditText etDebts = findViewById(R.id.etDebts);

        TextInputEditText etGoldGrams = findViewById(R.id.etGoldGrams);
        TextInputEditText etGoldPrice = findViewById(R.id.etGoldPrice);
        TextInputEditText etSilverGrams = findViewById(R.id.etSilverGrams);
        TextInputEditText etSilverPrice = findViewById(R.id.etSilverPrice);

        MaterialButtonToggleGroup tgNisab = findViewById(R.id.tgNisab);
        MaterialButton btnNisabGold = findViewById(R.id.btnNisabGold);
        MaterialButton btnNisabSilver = findViewById(R.id.btnNisabSilver);

        MaterialButton btnCalculate = findViewById(R.id.btnCalculate);
        TextView tvResult = findViewById(R.id.tvResult);

        tgNisab.check(btnNisabGold.getId());

        tgNisab.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            nisabStandard = (checkedId == btnNisabSilver.getId())
                    ? ZakatCalculator.NisabStandard.SILVER
                    : ZakatCalculator.NisabStandard.GOLD;
        });

        btnCalculate.setOnClickListener(v -> {
            clearError(tilCash, tilBank, tilInvestments, tilBusiness, tilDebts,
                    tilGoldGrams, tilGoldPrice, tilSilverGrams, tilSilverPrice);

            ZakatCalculator.Input in = new ZakatCalculator.Input();
            in.cash = readDouble(etCash);
            in.bank = readDouble(etBank);
            in.investments = readDouble(etInvestments);
            in.businessInventory = readDouble(etBusiness);
            in.debts = readDouble(etDebts);

            in.goldGrams = readDouble(etGoldGrams);
            in.goldPricePerGram = readDouble(etGoldPrice);
            in.silverGrams = readDouble(etSilverGrams);
            in.silverPricePerGram = readDouble(etSilverPrice);
            in.nisabStandard = nisabStandard;

            if (in.nisabStandard == ZakatCalculator.NisabStandard.GOLD && in.goldPricePerGram <= 0) {
                tilGoldPrice.setError("Gold price per gram is required for Gold nisab.");
                return;
            }
            if (in.nisabStandard == ZakatCalculator.NisabStandard.SILVER && in.silverPricePerGram <= 0) {
                tilSilverPrice.setError("Silver price per gram is required for Silver nisab.");
                return;
            }

            ZakatCalculator.Output out = ZakatCalculator.calculate(in);

            String status = out.isAboveNisab ? "Above nisab (Zakat is due)" : "Below nisab (No zakat due)";
            String txt = ""
                    + "Status: " + status + "\n\n"
                    + "Total assets: " + money(out.assetsTotal) + " PKR\n"
                    + "Debts deducted: " + money(in.debts) + " PKR\n"
                    + "Net zakatable: " + money(out.netZakatable) + " PKR\n"
                    + "Nisab value: " + money(out.nisabValue) + " PKR\n\n"
                    + "Zakat due (2.5%): " + money(out.zakatDue) + " PKR";

            tvResult.setText(txt);
        });
    }

    private void clearError(TextInputLayout... tils) {
        for (TextInputLayout t : tils) if (t != null) t.setError(null);
    }

    private double readDouble(TextInputEditText et) {
        if (et == null || et.getText() == null) return 0.0;
        String s = et.getText().toString().trim();
        if (s.isEmpty()) return 0.0;
        try { return Double.parseDouble(s); } catch (Exception ignored) { return 0.0; }
    }

    private String money(double v) {
        return String.format(Locale.US, "%,.2f", v);
    }
}
