package com.example.boutiquehotelbooking.utils;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.Toast;

import com.example.boutiquehotelbooking.ui.MainActivity;

public final class AdminAccess {

    private AdminAccess() {
    }

    public static boolean requireAdmin(Activity activity) {
        SharedPreferences preferences =
                activity.getSharedPreferences("app_prefs", Activity.MODE_PRIVATE);

        String role = preferences.getString("current_user_role", "");

        if ("ADMIN".equals(role)) {
            return true;
        }

        Toast.makeText(
                activity,
                "Доступ разрешён только администратору",
                Toast.LENGTH_SHORT
        ).show();

        Intent intent = new Intent(activity, MainActivity.class);
        intent.addFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP
        );

        activity.startActivity(intent);
        activity.finish();

        return false;
    }
}