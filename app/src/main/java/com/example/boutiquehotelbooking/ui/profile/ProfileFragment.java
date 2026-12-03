package com.example.boutiquehotelbooking.ui.profile;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.boutiquehotelbooking.R;
import com.example.boutiquehotelbooking.data.database.AppDatabase;
import com.example.boutiquehotelbooking.data.database.entity.User;
import com.example.boutiquehotelbooking.ui.admin.AdminProductActivity;
import com.example.boutiquehotelbooking.ui.admin.AdminStatsActivity;
import com.example.boutiquehotelbooking.ui.auth.LoginActivity;
import com.example.boutiquehotelbooking.utils.PasswordHelper;
import com.example.boutiquehotelbooking.utils.ThemeManager;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProfileFragment extends Fragment {

    private int userId = -1;
    private String userRole = "BUYER";
    private String username = "Пользователь";
    private String email = "";

    private ImageView ivAvatar;
    private TextView tvEmail;

    private ActivityResultLauncher<String> imagePickerLauncher;

    private ExecutorService profileExecutor;
    private final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    public ProfileFragment() {
        super(R.layout.fragment_profile);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        profileExecutor = Executors.newSingleThreadExecutor();

        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null && isAdded()) {
                        handleSelectedImage(uri);
                    }
                }
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        Bundle args = getArguments();

        if (args != null) {
            userId = args.getInt("user_id", -1);
            userRole = args.getString("user_role", "BUYER");
            username = args.getString(
                    "username",
                    "Пользователь"
            );
            email = args.getString("email", "");
        }

        if (userRole == null || userRole.trim().isEmpty()) {
            userRole = "BUYER";
        }

        if (username == null || username.trim().isEmpty()) {
            username = "Пользователь";
        }

        if (email == null) {
            email = "";
        }

        TextView tvUsername =
                view.findViewById(R.id.tv_username);

        tvEmail = view.findViewById(R.id.tv_email);

        TextView tvRole =
                view.findViewById(R.id.tv_role);

        ivAvatar =
                view.findViewById(R.id.iv_avatar);

        ImageView btnChangePhoto =
                view.findViewById(R.id.btn_change_photo);

        LinearLayout btnChangeEmail =
                view.findViewById(R.id.btn_change_email);

        LinearLayout btnChangePassword =
                view.findViewById(R.id.btn_change_password);

        SwitchMaterial switchDarkTheme =
                view.findViewById(R.id.switch_dark_theme);

        View btnStats =
                view.findViewById(R.id.btn_stats);
        View tvAdminSectionTitle =
                view.findViewById(R.id.tv_admin_section_title);
        View btnLogout =
                view.findViewById(R.id.btn_logout);

        View btnManageProducts =
                view.findViewById(R.id.btn_manage_products);

        // Отображение данных пользователя.
        tvUsername.setText(username);
        tvEmail.setText(email);

        boolean isAdmin =
                "ADMIN".equalsIgnoreCase(userRole.trim());

        tvRole.setText(
                isAdmin ? "Администратор" : "Покупатель"
        );
        if (tvAdminSectionTitle != null) {
            tvAdminSectionTitle.setVisibility(
                    isAdmin ? View.VISIBLE : View.GONE
            );
        }
        // Загружаем сохранённый аватар.
        loadAvatar();

        // Изменение фотографии профиля.
        btnChangePhoto.setOnClickListener(v ->
                imagePickerLauncher.launch("image/*")
        );

        // Изменение email.
        btnChangeEmail.setOnClickListener(v ->
                showChangeEmailDialog()
        );

        // Изменение пароля.
        btnChangePassword.setOnClickListener(v ->
                showChangePasswordDialog()
        );

        // Настройка темы.
        switchDarkTheme.setChecked(
                ThemeManager.isDarkTheme(requireContext())
        );

        switchDarkTheme.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {
                    Context context = getContext();

                    if (context == null) {
                        return;
                    }

                    ThemeManager.saveThemePreference(
                            context,
                            isChecked
                    );

                    ThemeManager.applyTheme(context);
                }
        );

        // Статистика.
        if (btnStats != null) {
            btnStats.setVisibility(
                    isAdmin ? View.VISIBLE : View.GONE
            );

            if (isAdmin) {
                btnStats.setOnClickListener(v -> {
                    if (!isAdded()) {
                        return;
                    }

                    startActivity(new Intent(
                            requireContext(),
                            AdminStatsActivity.class
                    ));
                });
            }
        }

        // Управление бутик-отелями доступно администратору.
        if (btnManageProducts != null) {
            btnManageProducts.setVisibility(
                    isAdmin ? View.VISIBLE : View.GONE
            );

            if (isAdmin) {
                btnManageProducts.setOnClickListener(v -> {
                    if (!isAdded()) {
                        return;
                    }

                    startActivity(new Intent(
                            requireContext(),
                            AdminProductActivity.class
                    ));
                });
            }
        }

        // Выход из аккаунта.
        btnLogout.setOnClickListener(v -> confirmLogout());
    }

    // АВАТАР
    private void handleSelectedImage(Uri uri) {
        Context context = getContext();

        if (context == null || ivAvatar == null) {
            return;
        }

        try (InputStream input =
                     context.getContentResolver().openInputStream(uri)) {

            if (input == null) {
                showToast("Не удалось открыть изображение");
                return;
            }

            Bitmap bitmap = BitmapFactory.decodeStream(input);

            if (bitmap == null) {
                showToast("Не удалось обработать изображение");
                return;
            }

            // Ограничиваем размер изображения для экономии памяти.
            Bitmap resizedBitmap = resizeBitmap(bitmap, 512);

            ivAvatar.setImageBitmap(resizedBitmap);
            saveAvatar(resizedBitmap);

        } catch (Exception e) {
            showToast("Ошибка загрузки фотографии");
        }
    }

    private Bitmap resizeBitmap(Bitmap source, int maxSize) {
        int width = source.getWidth();
        int height = source.getHeight();

        if (width <= maxSize && height <= maxSize) {
            return source;
        }

        float scale = Math.min(
                (float) maxSize / width,
                (float) maxSize / height
        );

        int newWidth = Math.max(1, Math.round(width * scale));
        int newHeight = Math.max(1, Math.round(height * scale));

        return Bitmap.createScaledBitmap(
                source,
                newWidth,
                newHeight,
                true
        );
    }

    private void saveAvatar(Bitmap bitmap) {
        Context context = getContext();

        if (context == null || userId <= 0) {
            showToast("Не удалось определить пользователя");
            return;
        }

        ByteArrayOutputStream stream =
                new ByteArrayOutputStream();

        bitmap.compress(
                Bitmap.CompressFormat.JPEG,
                85,
                stream
        );

        String encoded = Base64.encodeToString(
                stream.toByteArray(),
                Base64.NO_WRAP
        );

        boolean saved = context.getSharedPreferences(
                        "user_data",
                        Context.MODE_PRIVATE
                )
                .edit()
                .putString("avatar_" + userId, encoded)
                .commit();

        showToast(
                saved
                        ? "Фото обновлено"
                        : "Не удалось сохранить фото"
        );
    }

    private void loadAvatar() {
        Context context = getContext();

        if (context == null || ivAvatar == null || userId <= 0) {
            return;
        }

        String encoded = context.getSharedPreferences(
                        "user_data",
                        Context.MODE_PRIVATE
                )
                .getString("avatar_" + userId, null);

        if (encoded == null || encoded.isEmpty()) {
            return;
        }

        try {
            byte[] decoded = Base64.decode(
                    encoded,
                    Base64.DEFAULT
            );

            Bitmap bitmap = BitmapFactory.decodeByteArray(
                    decoded,
                    0,
                    decoded.length
            );

            if (bitmap != null) {
                ivAvatar.setImageBitmap(bitmap);
            }
        } catch (IllegalArgumentException e) {
            // Повреждённые сохранённые данные игнорируются.
        }
    }

    // ИЗМЕНЕНИЕ EMAIL
    private void showChangeEmailDialog() {
        Context context = getContext();

        if (context == null) {
            return;
        }

        View dialogView = LayoutInflater.from(context)
                .inflate(R.layout.dialog_change_email, null);

        TextInputEditText etNewEmail =
                dialogView.findViewById(R.id.et_new_email);

        etNewEmail.setText(email);

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle("Изменить email")
                .setView(dialogView)
                .setPositiveButton("Сохранить", null)
                .setNegativeButton("Отмена", null)
                .create();

        dialog.setOnShowListener(ignored ->
                dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                        .setOnClickListener(v -> {

                            String newEmail =
                                    getText(etNewEmail).trim();

                            if (newEmail.isEmpty()
                                    || !Patterns.EMAIL_ADDRESS
                                    .matcher(newEmail)
                                    .matches()) {

                                etNewEmail.setError(
                                        "Введите корректный email"
                                );
                                return;
                            }

                            if (userId <= 0) {
                                showToast(
                                        "Не удалось определить пользователя"
                                );
                                return;
                            }

                            Context appContext =
                                    requireContext()
                                            .getApplicationContext();

                            dialog.getButton(
                                    AlertDialog.BUTTON_POSITIVE
                            ).setEnabled(false);

                            profileExecutor.execute(() -> {
                                boolean updated = false;

                                try {
                                    AppDatabase db =
                                            AppDatabase.getInstance(
                                                    appContext
                                            );

                                    User user = db.userDao()
                                            .getUserByIdSync(userId);

                                    if (user != null) {
                                        user.setEmail(newEmail);
                                        db.userDao().update(user);
                                        updated = true;
                                    }
                                } catch (Exception e) {
                                    android.util.Log.e(
                                            "ProfileFragment",
                                            "Ошибка изменения email",
                                            e
                                    );
                                }

                                boolean result = updated;

                                mainHandler.post(() -> {
                                    if (!isAdded()
                                            || getContext() == null) {
                                        return;
                                    }

                                    if (!dialog.isShowing()) {
                                        return;
                                    }

                                    dialog.getButton(
                                            AlertDialog.BUTTON_POSITIVE
                                    ).setEnabled(true);

                                    if (result) {
                                        email = newEmail;
                                        tvEmail.setText(newEmail);

                                        requireContext()
                                                .getSharedPreferences(
                                                        "app_prefs",
                                                        Context.MODE_PRIVATE
                                                )
                                                .edit()
                                                .putString(
                                                        "current_email",
                                                        newEmail
                                                )
                                                .apply();

                                        dialog.dismiss();
                                        showToast("Email изменён");
                                    } else {
                                        showToast(
                                                "Не удалось изменить email"
                                        );
                                    }
                                });
                            });
                        })
        );

        dialog.show();
    }

    // ИЗМЕНЕНИЕ ПАРОЛЯ
    private void showChangePasswordDialog() {
        Context context = getContext();

        if (context == null) {
            return;
        }

        View dialogView = LayoutInflater.from(context)
                .inflate(R.layout.dialog_change_password, null);

        TextInputEditText etOldPassword =
                dialogView.findViewById(R.id.et_old_password);

        TextInputEditText etNewPassword =
                dialogView.findViewById(R.id.et_new_password);

        TextInputEditText etConfirmPassword =
                dialogView.findViewById(R.id.et_confirm_password);

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle("Сменить пароль")
                .setView(dialogView)
                .setPositiveButton("Сохранить", null)
                .setNegativeButton("Отмена", null)
                .create();

        dialog.setOnShowListener(ignored ->
                dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                        .setOnClickListener(v -> {

                            String oldPassword =
                                    getText(etOldPassword);

                            String newPassword =
                                    getText(etNewPassword);

                            String confirmPassword =
                                    getText(etConfirmPassword);

                            if (oldPassword.isEmpty()
                                    || newPassword.isEmpty()
                                    || confirmPassword.isEmpty()) {

                                showToast("Заполните все поля");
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

                            if (oldPassword.equals(newPassword)) {
                                etNewPassword.setError(
                                        "Новый пароль должен отличаться"
                                );
                                return;
                            }

                            if (userId <= 0) {
                                showToast(
                                        "Не удалось определить пользователя"
                                );
                                return;
                            }

                            Context appContext =
                                    requireContext()
                                            .getApplicationContext();

                            dialog.getButton(
                                    AlertDialog.BUTTON_POSITIVE
                            ).setEnabled(false);

                            profileExecutor.execute(() -> {
                                boolean updated = false;
                                boolean oldPasswordCorrect = false;

                                try {
                                    AppDatabase db =
                                            AppDatabase.getInstance(
                                                    appContext
                                            );

                                    User user = db.userDao()
                                            .getUserByIdSync(userId);

                                    if (user != null
                                            && user.getPassword() != null
                                            && PasswordHelper.verify(
                                            oldPassword,
                                            user.getPassword()
                                    )) {

                                        oldPasswordCorrect = true;

                                        user.setPassword(
                                                PasswordHelper.hash(
                                                        newPassword
                                                )
                                        );

                                        db.userDao().update(user);
                                        updated = true;
                                    }
                                } catch (Exception e) {
                                    android.util.Log.e(
                                            "ProfileFragment",
                                            "Ошибка изменения пароля",
                                            e
                                    );
                                }

                                boolean result = updated;
                                boolean oldPasswordValid =
                                        oldPasswordCorrect;

                                mainHandler.post(() -> {
                                    if (!isAdded()
                                            || getContext() == null) {
                                        return;
                                    }

                                    if (!dialog.isShowing()) {
                                        return;
                                    }

                                    dialog.getButton(
                                            AlertDialog.BUTTON_POSITIVE
                                    ).setEnabled(true);

                                    if (result) {
                                        dialog.dismiss();
                                        showToast("Пароль изменён");
                                    } else if (!oldPasswordValid) {
                                        etOldPassword.setError(
                                                "Неверный старый пароль"
                                        );
                                    } else {
                                        showToast(
                                                "Не удалось изменить пароль"
                                        );
                                    }
                                });
                            });
                        })
        );

        dialog.show();
    }

    // ВЫХОД ИЗ АККАУНТА
    private void confirmLogout() {
        Context context = getContext();

        if (context == null) {
            return;
        }

        new AlertDialog.Builder(context)
                .setTitle("Выход из аккаунта")
                .setMessage("Вы действительно хотите выйти?")
                .setNegativeButton("Отмена", null)
                .setPositiveButton(
                        "Выйти",
                        (dialog, which) -> logout()
                )
                .show();
    }

    private void logout() {
        Context context = getContext();

        if (context == null) {
            return;
        }

        SharedPreferences preferences =
                context.getSharedPreferences(
                        "app_prefs",
                        Context.MODE_PRIVATE
                );

        preferences.edit()
                .remove("current_user_id")
                .remove("current_user_role")
                .remove("current_username")
                .remove("current_email")
                .apply();

        Intent intent = new Intent(
                context,
                LoginActivity.class
        );

        intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
    }

    private String getText(TextInputEditText field) {
        return field.getText() == null
                ? ""
                : field.getText().toString();
    }

    private void showToast(String message) {
        Context context = getContext();

        if (context != null) {
            Toast.makeText(
                    context,
                    message,
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    @Override
    public void onDestroy() {
        mainHandler.removeCallbacksAndMessages(null);

        if (profileExecutor != null) {
            profileExecutor.shutdownNow();
        }

        super.onDestroy();
    }
}
