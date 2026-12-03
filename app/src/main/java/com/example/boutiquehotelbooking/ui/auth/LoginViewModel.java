package com.example.boutiquehotelbooking.ui.auth;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.boutiquehotelbooking.data.database.entity.User;
import com.example.boutiquehotelbooking.data.repository.UserRepository;
import com.example.boutiquehotelbooking.utils.PasswordHelper;

public class LoginViewModel extends AndroidViewModel {
    private final UserRepository repository;
    private final MutableLiveData<User> loginResult = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public LoginViewModel(Application application) {
        super(application);
        repository = new UserRepository(application);
    }

    public User loginSync(String username, String password) {
        User user = repository.findByUsername(username);

        if (user != null) {
            if (PasswordHelper.verify(password, user.getPassword())) {
                return user;
            }
        }

        return null;
    }

    public void login(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
            errorMessage.setValue("Заполните все поля");
            return;
        }

        User user = loginSync(username, password);
        if (user != null) {
            loginResult.setValue(user);
        } else {
            errorMessage.setValue("Неверный логин или пароль");
        }
    }

    public LiveData<User> getLoginResult() { return loginResult; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
}