package com.example.boutiquehotelbooking.ui.auth;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.boutiquehotelbooking.R;
import com.example.boutiquehotelbooking.ui.MainActivity;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION = 1500;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable openNextScreen = () -> {
        if (isFinishing() || isDestroyed()) {
            return;
        }

        SharedPreferences preferences =
                getSharedPreferences("app_prefs", MODE_PRIVATE);

        int userId = preferences.getInt("current_user_id", -1);

        String role = preferences.getString("current_user_role", "");
        String username = preferences.getString("current_username", "");
        String email = preferences.getString("current_email", "");

        Intent intent;

        if (userId > 0 && username != null && !username.trim().isEmpty()) {
            // Сессия сохранена — открываем главный экран.
            intent = new Intent(SplashActivity.this, MainActivity.class);
            intent.putExtra("user_id", userId);
            intent.putExtra("user_role", role);
            intent.putExtra("username", username);
            intent.putExtra("email", email);
        } else {
            // Сессии нет — предлагаем войти.
            intent = new Intent(SplashActivity.this, LoginActivity.class);
        }

        intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        handler.postDelayed(openNextScreen, SPLASH_DURATION);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(openNextScreen);
        super.onDestroy();
    }
}