package com.falahfinance.falahfinance.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.falahfinance.falahfinance.R;
import com.falahfinance.falahfinance.ui.analyzer.DocumentAnalyzerActivity;
import com.falahfinance.falahfinance.ui.expenses.ExpensesActivity;
import com.falahfinance.falahfinance.ui.zakat.ZakatActivity;
import com.google.android.material.card.MaterialCardView;

public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_home, container, false);

        MaterialCardView cardZakat = v.findViewById(R.id.cardZakat);
        MaterialCardView cardHalal = v.findViewById(R.id.cardHalal);
        MaterialCardView cardExpenses = v.findViewById(R.id.cardExpenses);
        MaterialCardView cardChat = v.findViewById(R.id.cardChat);

        cardZakat.setOnClickListener(view ->
                startActivity(new Intent(requireContext(), ZakatActivity.class))); // [web:1317]

        cardExpenses.setOnClickListener(view ->
                startActivity(new Intent(requireContext(), ExpensesActivity.class))); // [web:1317]

        // Halal checker -> opens Document Analyzer (backend + Gemini pipeline)
        cardHalal.setOnClickListener(view ->
                startActivity(new Intent(requireContext(), DocumentAnalyzerActivity.class))); // [web:1317]

        cardChat.setOnClickListener(view -> {
            startActivity(new Intent(requireContext(), com.falahfinance.falahfinance.ui.chat.ChatActivity.class));
        });

    }
}

