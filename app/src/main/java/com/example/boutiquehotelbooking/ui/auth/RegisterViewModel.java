package com.example.boutiquehotelbooking.ui.auth;

import android.app.Application;
import android.util.Patterns;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.boutiquehotelbooking.data.database.entity.User;
import com.example.boutiquehotelbooking.data.repository.UserRepository;
import com.example.boutiquehotelbooking.utils.PasswordHelper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RegisterViewModel extends AndroidViewModel {

    private final UserRepository repository;

    private final MutableLiveData<Boolean> registrationResult =
            new MutableLiveData<>();

    private final MutableLiveData<String> errorMessage =
            new MutableLiveData<>();

    private final MutableLiveData<Boolean> loading =
            new MutableLiveData<>(false);

    private final ExecutorService registrationExecutor =
            Executors.newSingleThreadExecutor();

    public RegisterViewModel(Application application) {
        super(application);
        repository = new UserRepository(application);
    }

    public void register(
            String username,
            String password,
            String email,
            String role
    ) {
        // Нормализуем введённые данные.
        username = username == null ? "" : username.trim();
        email = email == null ? "" : email.trim();
        password = password == null ? "" : password;

        // Проверяем обязательные поля.
        if (username.isEmpty() || password.isEmpty() || email.isEmpty()) {
            errorMessage.setValue("Заполните все поля");
            return;
        }

        if (username.length() < 3) {
            errorMessage.setValue("Логин должен содержать не менее 3 символов");
            return;
        }

        if (username.length() > 50) {
            errorMessage.setValue("Логин не должен превышать 50 символов");
            return;
        }

        if (password.length() < 6) {
            errorMessage.setValue("Пароль должен содержать не менее 6 символов");
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            errorMessage.setValue("Введите корректный адрес электронной почты");
            return;
        }

        // Не разрешаем назначать административную роль через обычную регистрацию.
        final String safeRole = "USER";

        if (Boolean.TRUE.equals(loading.getValue())) {
            return;
        }

        loading.setValue(true);
        errorMessage.setValue(null);
        registrationResult.setValue(null);

        final String finalUsername = username;
        final String finalEmail = email;
        final String finalPassword = password;

        registrationExecutor.execute(() -> {
            try {
                // Проверяем уникальность логина.
                User existing = repository.findByUsername(finalUsername);

                if (existing != null) {
                    errorMessage.postValue(
                            "Пользователь с таким логином уже существует"
                    );
                    return;
                }

                // Хешируем пароль до сохранения.
                String hashedPassword = PasswordHelper.hash(finalPassword);

                User newUser = new User(
                        finalUsername,
                        hashedPassword,
                        finalEmail,
                        safeRole
                );

                long result = repository.insert(newUser).get();

                if (result > 0) {
                    registrationResult.postValue(true);
                } else {
                    errorMessage.postValue("Не удалось создать аккаунт");
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                errorMessage.postValue(
                        "Регистрация прервана. Попробуйте ещё раз"
                );
            } catch (Exception e) {
                errorMessage.postValue(
                        "Не удалось зарегистрироваться. Проверьте данные и попробуйте ещё раз"
                );
            } finally {
                loading.postValue(false);
            }
        });
    }

    public LiveData<Boolean> getRegistrationResult() {
        return registrationResult;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        registrationExecutor.shutdownNow();
    }
}