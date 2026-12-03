package com.example.boutiquehotelbooking.ui.admin;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import com.example.boutiquehotelbooking.R;
import com.example.boutiquehotelbooking.utils.AdminAccess;

public class AdminStatsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!AdminAccess.requireAdmin(this)) {
            return;
        }
        setContentView(R.layout.activity_admin_stats);

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container_stats, new AdminStatsFragment())
                    .commit();
        }
    }
}