package com.example.boutiquehotelbooking.data.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.example.boutiquehotelbooking.data.database.entity.User;
import java.util.List;

@Dao
public interface UserDao {
    @Insert
    long insert(User user);

    @Update
    void update(User user);

    @Delete
    void delete(User user);

    @Query("SELECT * FROM users WHERE username = :username AND password = :password")
    User login(String username, String password);

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    User findByUsername(String username);

    @Query("SELECT * FROM users WHERE id = :userId")
    LiveData<User> getUserById(int userId);

    @Query("SELECT * FROM users")
    LiveData<List<User>> getAllUsers();

    @Query("UPDATE users SET email = :email WHERE id = :userId")
    void updateEmail(int userId, String email);

    @Query("UPDATE users SET password = :password WHERE id = :userId")
    void updatePassword(int userId, String password);

    @Query("SELECT password FROM users WHERE id = :userId")
    String getPasswordByUserId(int userId);

    @Query("UPDATE users SET avatarUrl = :avatarUrl WHERE id = :userId")
    void updateAvatar(int userId, String avatarUrl);

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    User getUserByUsername(String username);

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    User getUserByIdSync(int userId);

    @Query("UPDATE users SET role = :role WHERE id = :userId")
    int updateUserRole(int userId, String role);
}