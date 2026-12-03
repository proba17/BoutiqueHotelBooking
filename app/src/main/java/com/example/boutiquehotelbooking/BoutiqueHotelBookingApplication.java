package com.example.boutiquehotelbooking;

import android.app.Application;

import com.example.boutiquehotelbooking.data.database.AppDatabase;
import com.example.boutiquehotelbooking.data.database.UserSeeder;
import com.example.boutiquehotelbooking.utils.ThemeManager;

public class BoutiqueHotelBookingApplication extends Application {

    private AppDatabase database;

    @Override
    public void onCreate() {
        super.onCreate();

        // Применяем сохранённую тему
        ThemeManager.applyTheme(this);

        // Получаем базу данных
        database = AppDatabase.getInstance(this);

        // Создаём начальных пользователей
        UserSeeder.seed(database);
    }

    public AppDatabase getDatabase() {
        return database;
    }
}