package com.example.boutiquehotelbooking.ui.profile;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.boutiquehotelbooking.R;
import com.example.boutiquehotelbooking.data.database.AppDatabase;
import com.example.boutiquehotelbooking.data.database.entity.User;
import com.example.boutiquehotelbooking.ui.admin.AdminStatsActivity;
import com.example.boutiquehotelbooking.ui.auth.LoginActivity;
import com.example.boutiquehotelbooking.utils.PasswordHelper;
import com.example.boutiquehotelbooking.utils.ThemeManager;
import com.google.android.material.textfield.TextInputEditText;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

/**
 * Экран профиля пользователя.
 * Обеспечивает отображение данных пользователя, изменение фотографии,
 * смену email и пароля, настройку темы и выход из аккаунта.
 * Администратору дополнительно доступен переход к статистике.
 */
public class ProfileActivity extends AppCompatActivity {

    private static final String TAG = "ProfileActivity";
    private static final String PREFS_NAME = "user_data";
    private int userId;
    private String userRole;
    private String email;
    private ImageView ivAvatar;
    private TextView tvEmail;
    private ActivityResultLauncher<String> photoPicker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeManager.applyTheme(this);
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_profile);

        photoPicker = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                this::handleSelectedImage
        );

        userId = getIntent().getIntExtra("user_id", -1);
        userRole = getIntent().getStringExtra("user_role");
        String username = getIntent().getStringExtra("username");
        email = getIntent().getStringExtra("email");

        if (username == null || username.trim().isEmpty()) {
            username = "Пользователь";
        }

        if (email == null || email.trim().isEmpty()) {
            email = "user@example.com";
        }

        if (userRole == null) {
            userRole = "BUYER";
        }

        TextView tvUsername = findViewById(R.id.tv_profile_username);
        tvEmail = findViewById(R.id.tv_profile_email);
        TextView tvRole = findViewById(R.id.tv_profile_role);

        ivAvatar = findViewById(R.id.iv_avatar);

        View btnChangePhoto = findViewById(R.id.btn_change_avatar);
        View btnChangeEmail = findViewById(R.id.btn_change_email);
        View btnChangePassword = findViewById(R.id.btn_change_password);
        Switch switchTheme = findViewById(R.id.switch_theme);

        View btnStats = findViewById(R.id.btn_stats);
        View btnLogout = findViewById(R.id.btn_logout);

        tvUsername.setText(username);
        tvEmail.setText(email);

        tvRole.setText(
                "ADMIN".equals(userRole)
                        ? "Администратор"
                        : "Покупатель"
        );

        loadAvatar();

        // Изменение фотографии.
        btnChangePhoto.setOnClickListener(v ->
                photoPicker.launch("image/*")
        );

        // Изменение email.
        btnChangeEmail.setOnClickListener(v ->
                showChangeEmailDialog()
        );

        // Изменение пароля.
        btnChangePassword.setOnClickListener(v ->
                showChangePasswordDialog()
        );

        // Переключение светлой и тёмной темы.
        switchTheme.setChecked(ThemeManager.isDarkTheme(this));

        switchTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            ThemeManager.saveThemePreference(this, isChecked);
            ThemeManager.applyTheme(this);
        });

        // Статистика.
        if (btnStats != null) {
            if ("ADMIN".equals(userRole)) {
                btnStats.setVisibility(View.VISIBLE);

                btnStats.setOnClickListener(v -> {
                    Intent intent = new Intent(
                            ProfileActivity.this,
                            AdminStatsActivity.class
                    );

                    intent.putExtra("user_id", userId);
                    startActivity(intent);
                });
            } else {
                btnStats.setVisibility(View.GONE);
            }
        }

        // Выход.
        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ProfileActivity.this,
                    LoginActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });
    }

    //Обработка изображения
    private void handleSelectedImage(@Nullable Uri imageUri) {
        if (imageUri == null) {
            return;
        }

        try (InputStream inputStream =
                     getContentResolver().openInputStream(imageUri)) {

            if (inputStream == null) {
                Toast.makeText(
                        this,
                        "Не удалось открыть изображение",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

            if (bitmap == null) {
                Toast.makeText(
                        this,
                        "Не удалось прочитать изображение",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            ivAvatar.setImageBitmap(bitmap);
            saveAvatar(bitmap);

            Toast.makeText(
                    this,
                    "Фото обновлено",
                    Toast.LENGTH_SHORT
            ).show();

        } catch (Exception e) {
            Log.e(TAG, "Ошибка загрузки фотографии", e);

            Toast.makeText(
                    this,
                    "Ошибка загрузки фото",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    //Сохранение фото
    private void saveAvatar(Bitmap bitmap) {
        SharedPreferences prefs = getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
        );

        try (ByteArrayOutputStream stream = new ByteArrayOutputStream()) {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);

            String encoded = Base64.encodeToString(
                    stream.toByteArray(),
                    Base64.DEFAULT
            );

            prefs.edit()
                    .putString("avatar_" + userId, encoded)
                    .apply();

        } catch (Exception e) {
            Log.e(TAG, "Ошибка сохранения фотографии", e);
        }
    }

//Загрузка фото
    private void loadAvatar() {
        SharedPreferences prefs = getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
        );

        String encoded = prefs.getString("avatar_" + userId, null);

        if (encoded == null || encoded.isEmpty()) {
            return;
        }

        try {
            byte[] decoded = Base64.decode(encoded, Base64.DEFAULT);

            Bitmap bitmap = BitmapFactory.decodeByteArray(
                    decoded,
                    0,
                    decoded.length
            );

            if (bitmap != null) {
                ivAvatar.setImageBitmap(bitmap);
            }

        } catch (IllegalArgumentException e) {
            Log.e(TAG, "Не удалось декодировать сохранённый аватар", e);
        }
    }

//изменение email
    private void showChangeEmailDialog() {
        View dialogView = getLayoutInflater().inflate(
                R.layout.dialog_change_email,
                null
        );

        TextInputEditText etNewEmail =
                dialogView.findViewById(R.id.et_new_email);

        etNewEmail.setText(email);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Изменить email")
                .setView(dialogView)
                .setPositiveButton("Сохранить", null)
                .setNegativeButton("Отмена", null)
                .create();

        dialog.setOnShowListener(dialogInterface ->
                dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                        .setOnClickListener(v -> {
                            String newEmail = getInputText(etNewEmail);

                            if (newEmail.isEmpty()) {
                                etNewEmail.setError("Введите email");
                                return;
                            }

                            if (!Patterns.EMAIL_ADDRESS
                                    .matcher(newEmail).matches()) {
                                etNewEmail.setError("Некорректный email");
                                return;
                            }

                            if (userId < 0) {
                                Toast.makeText(
                                        this,
                                        "Не удалось определить пользователя",
                                        Toast.LENGTH_SHORT
                                ).show();
                                return;
                            }

                            if (newEmail.equalsIgnoreCase(email)) {
                                dialog.dismiss();
                                return;
                            }

                            AppDatabase.databaseWriteExecutor.execute(() -> {
                                try {
                                    AppDatabase db =
                                            AppDatabase.getInstance(
                                                    getApplicationContext()
                                            );

                                    User user = db.userDao()
                                            .getUserByIdSync(userId);

                                    if (user == null) {
                                        runOnUiThread(() ->
                                                Toast.makeText(
                                                        this,
                                                        "Пользователь не найден",
                                                        Toast.LENGTH_SHORT
                                                ).show()
                                        );
                                        return;
                                    }

                                    user.setEmail(newEmail);
                                    db.userDao().update(user);

                                    runOnUiThread(() -> {
                                        email = newEmail;
                                        tvEmail.setText(newEmail);

                                        Toast.makeText(
                                                this,
                                                "Email изменён",
                                                Toast.LENGTH_SHORT
                                        ).show();

                                        dialog.dismiss();
                                    });

                                } catch (Exception e) {
                                    Log.e(TAG, "Ошибка изменения email", e);

                                    runOnUiThread(() ->
                                            Toast.makeText(
                                                    this,
                                                    "Не удалось изменить email",
                                                    Toast.LENGTH_SHORT
                                            ).show()
                                    );
                                }
                            });
                        })
        );

        dialog.show();
    }

//смена пароля
    private void showChangePasswordDialog() {
        View dialogView = getLayoutInflater().inflate(
                R.layout.dialog_change_password,
                null
        );

        TextInputEditText etOldPassword =
                dialogView.findViewById(R.id.et_old_password);

        TextInputEditText etNewPassword =
                dialogView.findViewById(R.id.et_new_password);

        TextInputEditText etConfirmPassword =
                dialogView.findViewById(R.id.et_confirm_password);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Сменить пароль")
                .setView(dialogView)
                .setPositiveButton("Сохранить", null)
                .setNegativeButton("Отмена", null)
                .create();

        dialog.setOnShowListener(dialogInterface ->
                dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                        .setOnClickListener(v -> {
                            String oldPassword = getInputText(etOldPassword);
                            String newPassword = getInputText(etNewPassword);
                            String confirmPassword =
                                    getInputText(etConfirmPassword);

                            if (oldPassword.isEmpty()
                                    || newPassword.isEmpty()
                                    || confirmPassword.isEmpty()) {
                                Toast.makeText(
                                        this,
                                        "Заполните все поля",
                                        Toast.LENGTH_SHORT
                                ).show();
                                return;
                            }

                            if (newPassword.length() < 6) {
                                etNewPassword.setError(
                                        "Минимум 6 символов"
                                );
                                return;
                            }

                            if (!newPassword.equals(confirmPassword)) {
                                etConfirmPassword.setError(
                                        "Пароли не совпадают"
                                );
                                return;
                            }

                            if (userId < 0) {
                                Toast.makeText(
                                        this,
                                        "Не удалось определить пользователя",
                                        Toast.LENGTH_SHORT
                                ).show();
                                return;
                            }

                            AppDatabase.databaseWriteExecutor.execute(() -> {
                                try {
                                    AppDatabase db =
                                            AppDatabase.getInstance(
                                                    getApplicationContext()
                                            );

                                    User user = db.userDao()
                                            .getUserByIdSync(userId);

                                    if (user == null) {
                                        runOnUiThread(() ->
                                                Toast.makeText(
                                                        this,
                                                        "Пользователь не найден",
                                                        Toast.LENGTH_SHORT
                                                ).show()
                                        );
                                        return;
                                    }

                                    if (!PasswordHelper.verify(
                                            oldPassword,
                                            user.getPassword()
                                    )) {
                                        runOnUiThread(() ->
                                                Toast.makeText(
                                                        this,
                                                        "Неверный старый пароль",
                                                        Toast.LENGTH_SHORT
                                                ).show()
                                        );
                                        return;
                                    }

                                    user.setPassword(
                                            PasswordHelper.hash(newPassword)
                                    );

                                    db.userDao().update(user);

                                    runOnUiThread(() -> {
                                        Toast.makeText(
                                                this,
                                                "Пароль изменён",
                                                Toast.LENGTH_SHORT
                                        ).show();

                                        dialog.dismiss();
                                    });

                                } catch (Exception e) {
                                    Log.e(TAG, "Ошибка смены пароля", e);

                                    runOnUiThread(() ->
                                            Toast.makeText(
                                                    this,
                                                    "Не удалось изменить пароль",
                                                    Toast.LENGTH_SHORT
                                            ).show()
                                    );
                                }
                            });
                        })
        );

        dialog.show();
    }

    private String getInputText(TextInputEditText input) {
        return input.getText() == null
                ? ""
                : input.getText().toString().trim();
    }
}