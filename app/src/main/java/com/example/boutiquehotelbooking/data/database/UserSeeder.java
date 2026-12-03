package com.example.boutiquehotelbooking.data.database;

import com.example.boutiquehotelbooking.data.database.dao.UserDao;
import com.example.boutiquehotelbooking.data.database.entity.User;
import com.example.boutiquehotelbooking.model.UserRole;
import com.example.boutiquehotelbooking.utils.PasswordHelper;

public class UserSeeder {

    public static void seed(AppDatabase database) {
        database.databaseWriteExecutor.execute(() -> {
            UserDao userDao = database.userDao();

            createUserIfMissing(
                    userDao,
                    "admin",
                    "admin123",
                    "admin@warehouse.local",
                    UserRole.ADMIN
            );

            createUserIfMissing(
                    userDao,
                    "buyer",
                    "buyer123",
                    "buyer@warehouse.local",
                    UserRole.BUYER
            );
        });
    }

    private static void createUserIfMissing(
            UserDao userDao,
            String username,
            String password,
            String email,
            UserRole role
    ) {
        if (userDao.getUserByUsername(username) != null) {
            return;
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(PasswordHelper.hash(password));
        user.setEmail(email);
        user.setRole(role.name());

        userDao.insert(user);
    }
}