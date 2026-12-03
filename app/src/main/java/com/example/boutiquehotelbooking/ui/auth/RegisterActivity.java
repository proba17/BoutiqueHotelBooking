package com.example.boutiquehotelbooking.ui.auth;

import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.boutiquehotelbooking.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class RegisterActivity extends AppCompatActivity {

    private RegisterViewModel viewModel;

    private TextInputEditText etUsername;
    private TextInputEditText etPassword;
    private TextInputEditText etEmail;

    private ProgressBar progressBar;
    private MaterialButton btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        viewModel = new ViewModelProvider(this)
                .get(RegisterViewModel.class);

        etUsername = findViewById(R.id.et_register_username);
        etEmail = findViewById(R.id.et_register_email);
        etPassword = findViewById(R.id.et_register_password);
        progressBar = findViewById(R.id.progress_bar);
        btnRegister = findViewById(R.id.btn_register);

        TextView tvGoToLogin = findViewById(R.id.tv_go_to_login);

        progressBar.setVisibility(View.GONE);

        btnRegister.setOnClickListener(v -> {
            String username = getText(etUsername);
            String email = getText(etEmail);
            String password = getText(etPassword);

            // Быстрая проверка обязательных полей.
            if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(
                        this,
                        "Заполните все поля",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            viewModel.register(username, password, email, "USER");
        });

        viewModel.getLoading().observe(this, isLoading -> {
            boolean loading = Boolean.TRUE.equals(isLoading);

            progressBar.setVisibility(
                    loading ? View.VISIBLE : View.GONE
            );

            btnRegister.setEnabled(!loading);
            etUsername.setEnabled(!loading);
            etEmail.setEnabled(!loading);
            etPassword.setEnabled(!loading);
        });

        // Результат регистрации.
        viewModel.getRegistrationResult().observe(this, success -> {
            if (Boolean.TRUE.equals(success)) {
                Toast.makeText(
                        this,
                        "Регистрация успешна! Войдите в систему.",
                        Toast.LENGTH_LONG
                ).show();

                finish();
            }
        });

        // Сообщения об ошибках.
        viewModel.getErrorMessage().observe(this, message -> {
            if (message != null && !message.trim().isEmpty()) {
                Toast.makeText(
                        this,
                        message,
                        Toast.LENGTH_LONG
                ).show();
            }
        });

        tvGoToLogin.setOnClickListener(v -> {
            finish();
        });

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

    private String getText(TextInputEditText editText) {
        if (editText.getText() == null) {
            return "";
        }

        return editText.getText().toString().trim();
    }
}