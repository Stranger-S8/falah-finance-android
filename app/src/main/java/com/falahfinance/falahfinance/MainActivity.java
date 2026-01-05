package com.falahfinance.falahfinance;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.falahfinance.falahfinance.ui.analyzer.DocumentAnalyzerActivity;
import com.falahfinance.falahfinance.ui.auth.LoginActivity;
import com.falahfinance.falahfinance.ui.chat.ChatActivity;
import com.falahfinance.falahfinance.ui.expenses.ExpensesActivity;
import com.falahfinance.falahfinance.ui.home.HomeFragment;
import com.falahfinance.falahfinance.ui.zakat.ZakatActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navView;
    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        drawerLayout = findViewById(R.id.drawerLayout);
        navView = findViewById(R.id.navView);
        toolbar = findViewById(R.id.toolbar);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_toggle_theme) {
                ThemeManager.toggleTheme(this);
                return true;
            }
            return false;
        });

        navView.setNavigationItemSelectedListener(this::onNavItemSelected);

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, new HomeFragment())
                    .commit();
            navView.setCheckedItem(R.id.nav_home);
        }
    }

    private boolean onNavItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_home) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, new HomeFragment())
                    .commit();

        } else if (id == R.id.nav_zakat) {
            startActivity(new Intent(this, ZakatActivity.class));

        } else if (id == R.id.nav_expenses) {
            startActivity(new Intent(this, ExpensesActivity.class));

        } else if (id == R.id.nav_document_analyzer) {
            startActivity(new Intent(this, DocumentAnalyzerActivity.class));

        } else if (id == R.id.nav_ai_assistant) {
            startActivity(new Intent(this, ChatActivity.class));

        } else if (id == R.id.nav_logout) {
            FirebaseAuth.getInstance().signOut();
            Intent i = new Intent(this, LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();

        } else if (id == R.id.nav_halal_investment
                || id == R.id.nav_bill_commands
                || id == R.id.nav_contract_templates
                || id == R.id.nav_glossary
                || id == R.id.nav_daily_feed
                || id == R.id.nav_voice_assistant
                || id == R.id.nav_sadaqah) {

            Toast.makeText(this, "Coming soon", Toast.LENGTH_SHORT).show();

        } else {
            Toast.makeText(this, "Coming soon", Toast.LENGTH_SHORT).show();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
            return;
        }
        super.onBackPressed();
    }
}
