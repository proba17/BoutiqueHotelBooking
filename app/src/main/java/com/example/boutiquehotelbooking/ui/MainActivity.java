package com.example.boutiquehotelbooking.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Window;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.example.boutiquehotelbooking.R;
import com.example.boutiquehotelbooking.data.database.AppDatabase;
import com.example.boutiquehotelbooking.data.database.HotelSeeder;
import com.example.boutiquehotelbooking.data.database.UserSeeder;
import com.example.boutiquehotelbooking.ui.favorites.FavoritesFragment;
import com.example.boutiquehotelbooking.ui.orders.OrdersFragment;
import com.example.boutiquehotelbooking.ui.products.ProductListFragment;
import com.example.boutiquehotelbooking.ui.profile.ProfileFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;

    private int userId;
    private String userRole;
    private String username;
    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Настройка темы приложения.
        SharedPreferences prefs = getSharedPreferences(
                "app_prefs",
                Context.MODE_PRIVATE
        );

        boolean isDarkMode = prefs.getBoolean("dark_theme", false);

        AppCompatDelegate.setDefaultNightMode(
                isDarkMode
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO
        );

        super.onCreate(savedInstanceState);

        requestWindowFeature(Window.FEATURE_NO_TITLE);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_main);

        // Сохраняем существующее обновление цен.
        AppDatabase database =
                AppDatabase.getInstance(getApplicationContext());

        UserSeeder.seed(database);
        database.updateProductPrices();
        HotelSeeder.seed(database);

        // Получаем данные пользователя.
        userId = getIntent().getIntExtra("user_id", -1);
        userRole = getIntent().getStringExtra("user_role");

        username = getIntent().getStringExtra("username");
        if (username == null || username.trim().isEmpty()) {
            username = "Пользователь";
        }

        email = getIntent().getStringExtra("email");
        if (email == null || email.trim().isEmpty()) {
            email = "user@example.com";
        }

        bottomNavigation = findViewById(R.id.bottom_navigation);

        // При первом открытии показываем каталог отелей.
        if (savedInstanceState == null) {
            bottomNavigation.setSelectedItemId(R.id.nav_products);
            loadFragment(new ProductListFragment());
        }

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            Fragment fragment;

            if (itemId == R.id.nav_products) {
                fragment = new ProductListFragment();

            } else if (itemId == R.id.nav_favorites) {
                fragment = new FavoritesFragment();

            } else if (itemId == R.id.nav_bookings) {
                fragment = new OrdersFragment();

            } else if (itemId == R.id.nav_profile) {
                fragment = new ProfileFragment();

            } else {
                return false;
            }

            loadFragment(fragment);
            return true;
        });
    }

    private void loadFragment(Fragment fragment) {
        Bundle args = new Bundle();

        args.putInt("user_id", userId);
        args.putString("user_role", userRole);
        args.putString("username", username);
        args.putString("email", email);

        fragment.setArguments(args);

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
