package com.example.boutiquehotelbooking.ui.admin;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.boutiquehotelbooking.data.database.AppDatabase;
import com.example.boutiquehotelbooking.data.database.entity.User;

import java.util.List;

public class AdminUsersViewModel extends AndroidViewModel {

    private static final String TAG = "AdminUsersViewModel";

    private final AppDatabase database;

    private final MutableLiveData<String> roleUpdateResult =
            new MutableLiveData<>();

    public AdminUsersViewModel(@NonNull Application application) {
        super(application);
        database = AppDatabase.getInstance(application);
    }

    public LiveData<List<User>> getAllUsers() {
        return database.userDao().getAllUsers();
    }

    public LiveData<String> getRoleUpdateResult() {
        return roleUpdateResult;
    }

    public void updateUserRole(int userId, String newRole) {
        if (!"ADMIN".equals(newRole) && !"BUYER".equals(newRole)) {
            roleUpdateResult.setValue("Неизвестная роль: " + newRole);
            return;
        }

        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                Log.d(TAG, "Изменение роли: userId=" + userId
                        + ", newRole=" + newRole);

                User user = database.userDao().getUserByIdSync(userId);

                if (user == null) {
                    roleUpdateResult.postValue(
                            "Пользователь с ID " + userId + " не найден"
                    );
                    return;
                }

                String oldRole = user.getRole();

                if (newRole.equals(oldRole)) {
                    roleUpdateResult.postValue(
                            "У пользователя уже установлена эта роль"
                    );
                    return;
                }

                int rowsUpdated = database.userDao()
                        .updateUserRole(userId, newRole);

                Log.d(TAG, "Изменено строк: " + rowsUpdated);

                if (rowsUpdated != 1) {
                    roleUpdateResult.postValue(
                            "Не удалось изменить роль пользователя"
                    );
                    return;
                }

                User updatedUser =
                        database.userDao().getUserByIdSync(userId);

                if (updatedUser != null
                        && newRole.equals(updatedUser.getRole())) {

                    roleUpdateResult.postValue(
                            "Роль успешно изменена: "
                                    + roleToRussian(oldRole)
                                    + " → "
                                    + roleToRussian(newRole)
                    );

                    Log.d(TAG, "Роль успешно сохранена: " + newRole);

                } else {
                    roleUpdateResult.postValue(
                            "Не удалось проверить сохранение роли"
                    );
                }

            } catch (Exception e) {
                Log.e(TAG, "Ошибка изменения роли", e);

                roleUpdateResult.postValue(
                        "Ошибка изменения роли: "
                                + (e.getMessage() != null
                                ? e.getMessage()
                                : e.getClass().getSimpleName())
                );
            }
        });
    }

    private String roleToRussian(String role) {
        if ("ADMIN".equals(role)) {
            return "Администратор";
        }

        if ("BUYER".equals(role)) {
            return "Покупатель";
        }

        return role;
    }
}