package com.example.boutiquehotelbooking.ui.profile;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.boutiquehotelbooking.data.database.AppDatabase;
import com.example.boutiquehotelbooking.data.database.entity.User;
import com.example.boutiquehotelbooking.data.repository.UserRepository;
import com.example.boutiquehotelbooking.utils.PasswordHelper;

public class ProfileViewModel extends AndroidViewModel {
    private final UserRepository repository;

    public ProfileViewModel(Application application) {
        super(application);
        repository = new UserRepository(application);
    }

    public LiveData<User> getUserById(int userId) {
        return repository.getUserById(userId);
    }

    public void updateEmail(int userId, String email) {
        repository.updateEmail(userId, email);
    }

    public void updatePassword(int userId, String oldPassword, String newPassword,
                               OnPasswordUpdateListener listener) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            String storedHash = repository.getPasswordByUserId(userId);

            if (PasswordHelper.verify(oldPassword, storedHash)) {
                String newHash = PasswordHelper.hash(newPassword);
                repository.updatePassword(userId, newHash);
                listener.onSuccess();
            } else {
                listener.onError("Неверный старый пароль");
            }
        });
    }

    public interface OnPasswordUpdateListener {
        void onSuccess();
        void onError(String message);
    }

    public void updateAvatar(int userId, String avatarUrl) {
        repository.updateAvatar(userId, avatarUrl);
    }
}