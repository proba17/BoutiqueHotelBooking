package com.example.boutiquehotelbooking.data.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.boutiquehotelbooking.data.database.AppDatabase;
import com.example.boutiquehotelbooking.data.database.dao.UserDao;
import com.example.boutiquehotelbooking.data.database.entity.User;
import java.util.List;
import java.util.concurrent.Future;

public class UserRepository {
    private final UserDao userDao;
    private final LiveData<List<User>> allUsers;

    public UserRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        userDao = db.userDao();
        allUsers = userDao.getAllUsers();
    }

    public Future<Long> insert(User user) {
        return AppDatabase.databaseWriteExecutor.submit(() -> userDao.insert(user));
    }

    public void update(User user) {
        AppDatabase.databaseWriteExecutor.execute(() -> userDao.update(user));
    }

    public void delete(User user) {
        AppDatabase.databaseWriteExecutor.execute(() -> userDao.delete(user));
    }

    public User login(String username, String password) {
        return userDao.login(username, password);
    }

    public User findByUsername(String username) {
        return userDao.findByUsername(username);
    }

    public LiveData<User> getUserById(int userId) {
        return userDao.getUserById(userId);
    }

    public LiveData<List<User>> getAllUsers() {
        return allUsers;
    }
    public void updateEmail(int userId, String email) {
        AppDatabase.databaseWriteExecutor.execute(() -> userDao.updateEmail(userId, email));
    }

    public void updatePassword(int userId, String hashedPassword) {
        AppDatabase.databaseWriteExecutor.execute(() -> userDao.updatePassword(userId, hashedPassword));
    }

    public String getPasswordByUserId(int userId) {
        return userDao.getPasswordByUserId(userId);
    }

    public void updateAvatar(int userId, String avatarUrl) {
        AppDatabase.databaseWriteExecutor.execute(() -> userDao.updateAvatar(userId, avatarUrl));
    }
}
