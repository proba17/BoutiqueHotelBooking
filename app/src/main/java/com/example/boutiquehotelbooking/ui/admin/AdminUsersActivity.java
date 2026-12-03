package com.example.boutiquehotelbooking.ui.admin;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.boutiquehotelbooking.R;
import com.example.boutiquehotelbooking.data.database.entity.User;
import com.example.boutiquehotelbooking.utils.AdminAccess;

public class AdminUsersActivity extends AppCompatActivity {

    private static final String TAG = "AdminUsersActivity";

    private AdminUsersViewModel viewModel;
    private AdminUserAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!AdminAccess.requireAdmin(this)) {
            finish();
            return;
        }

        setContentView(R.layout.activity_admin_users);

        RecyclerView rvUsers = findViewById(R.id.rv_users);

        if (rvUsers == null) {
            Toast.makeText(
                    this,
                    "Не найден список пользователей (rv_users)",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        rvUsers.setLayoutManager(new LinearLayoutManager(this));

        adapter = new AdminUserAdapter(this::showChangeRoleDialog);
        rvUsers.setAdapter(adapter);

        viewModel = new ViewModelProvider(this)
                .get(AdminUsersViewModel.class);

        viewModel.getAllUsers().observe(this, users -> {
            adapter.setUsers(users);
        });

        viewModel.getRoleUpdateResult().observe(this, message -> {
            if (message != null && !message.isEmpty()) {
                Toast.makeText(
                        this,
                        message,
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void showChangeRoleDialog(User user) {
        if (user == null) {
            Toast.makeText(
                    this,
                    "Не удалось определить пользователя",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        String[] roleLabels = {
                "Покупатель",
                "Администратор"
        };

        String[] roleValues = {
                "BUYER",
                "ADMIN"
        };

        int selectedIndex =
                "ADMIN".equals(user.getRole()) ? 1 : 0;

        new AlertDialog.Builder(this)
                .setTitle("Изменение роли пользователя")
                .setSingleChoiceItems(
                        roleLabels,
                        selectedIndex,
                        (dialog, which) -> {
                            String newRole = roleValues[which];

                            if (newRole.equals(user.getRole())) {
                                Toast.makeText(
                                        AdminUsersActivity.this,
                                        "Эта роль уже установлена",
                                        Toast.LENGTH_SHORT
                                ).show();

                                dialog.dismiss();
                                return;
                            }

                            int currentUserId = getSharedPreferences(
                                    "app_prefs",
                                    MODE_PRIVATE
                            ).getInt("current_user_id", -1);

                            if (user.getId() == currentUserId
                                    && "ADMIN".equals(user.getRole())
                                    && "BUYER".equals(newRole)) {

                                Toast.makeText(
                                        AdminUsersActivity.this,
                                        "Нельзя снять роль администратора с самого себя",
                                        Toast.LENGTH_LONG
                                ).show();

                                dialog.dismiss();
                                return;
                            }

                            viewModel.updateUserRole(
                                    user.getId(),
                                    newRole
                            );

                            dialog.dismiss();
                        }
                )
                .setNegativeButton(
                        "Отмена",
                        (dialog, which) -> dialog.dismiss()
                )
                .show();
    }
}
