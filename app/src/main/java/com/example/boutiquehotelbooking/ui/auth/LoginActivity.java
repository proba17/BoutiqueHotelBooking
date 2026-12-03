package com.example.boutiquehotelbooking.ui.auth;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.boutiquehotelbooking.R;
import com.example.boutiquehotelbooking.data.database.AppDatabase;
import com.example.boutiquehotelbooking.data.database.entity.User;
import com.example.boutiquehotelbooking.ui.MainActivity;
import com.example.boutiquehotelbooking.utils.PasswordHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etUsername;
    private TextInputEditText etPassword;
    private MaterialButton btnLogin;

    private final ExecutorService loginExecutor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.et_login_username);
        etPassword = findViewById(R.id.et_login_password);
        btnLogin = findViewById(R.id.btn_login);

        TextView tvGoToRegister = findViewById(R.id.tv_go_to_register);

        btnLogin.setOnClickListener(v -> login());

        tvGoToRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class))
        );

        // Анимация карточки авторизации.
        View authCard = findViewById(R.id.auth_card);

        if (authCard != null) {
            authCard.setTranslationY(100f);
            authCard.setAlpha(0f);

            authCard.animate()
                    .translationY(0f)
                    .alpha(1f)
                    .setDuration(800)
                    .setInterpolator(new DecelerateInterpolator())
                    .setStartDelay(200)
                    .start();
        }
    }

    private void login() {
        String username = etUsername.getText() != null
                ? etUsername.getText().toString().trim()
                : "";

        String password = etPassword.getText() != null
                ? etPassword.getText().toString()
                : "";

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(
                    this,
                    "Введите логин и пароль",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        btnLogin.setEnabled(false);
        etUsername.setEnabled(false);
        etPassword.setEnabled(false);

        loginExecutor.execute(() -> {
            User user;

            try {
                AppDatabase db = AppDatabase.getInstance(
                        getApplicationContext()
                );

                user = db.userDao().getUserByUsername(username);

                boolean validUser = user != null
                        && user.getPassword() != null
                        && PasswordHelper.verify(
                        password,
                        user.getPassword()
                );

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    if (!validUser) {
                        setLoginEnabled(true);

                        Toast.makeText(
                                LoginActivity.this,
                                "Неверный логин или пароль",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    saveSessionAndOpenMain(user, username);
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    setLoginEnabled(true);

                    Toast.makeText(
                            LoginActivity.this,
                            "Не удалось выполнить вход. Попробуйте ещё раз",
                            Toast.LENGTH_LONG
                    ).show();
                });
            }
        });
    }

    private void saveSessionAndOpenMain(User user, String username) {
        SharedPreferences preferences =
                getSharedPreferences("app_prefs", MODE_PRIVATE);

        String role = user.getRole() == null ? "USER" : user.getRole();
        String email = user.getEmail() == null ? "" : user.getEmail();

        boolean saved = preferences.edit()
                .putInt("current_user_id", user.getId())
                .putString("current_user_role", role)
                .putString("current_username", username)
                .putString("current_email", email)
                .commit();

        if (!saved) {
            setLoginEnabled(true);

            Toast.makeText(
                    this,
                    "Не удалось сохранить сессию. Попробуйте ещё раз",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("user_id", user.getId());
        intent.putExtra("user_role", role);
        intent.putExtra("username", username);
        intent.putExtra("email", email);

        intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    private void setLoginEnabled(boolean enabled) {
        btnLogin.setEnabled(enabled);
        etUsername.setEnabled(enabled);
        etPassword.setEnabled(enabled);
    }

    @Override
    protected void onDestroy() {
        loginExecutor.shutdownNow();
        super.onDestroy();
    }
}
