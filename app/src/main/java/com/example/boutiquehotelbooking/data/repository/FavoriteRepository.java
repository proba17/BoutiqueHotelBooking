package com.example.boutiquehotelbooking.data.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.boutiquehotelbooking.data.database.AppDatabase;
import com.example.boutiquehotelbooking.data.database.dao.FavoriteDao;
import com.example.boutiquehotelbooking.data.database.entity.Favorite;
import com.example.boutiquehotelbooking.data.database.entity.Product;
import java.util.List;

public class FavoriteRepository {
    private final FavoriteDao favoriteDao;

    public FavoriteRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        favoriteDao = db.favoriteDao();
    }

    public void addToFavorites(int userId, int productId) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Favorite favorite = new Favorite(userId, productId);
            favoriteDao.insert(favorite);
        });
    }

    public void removeFromFavorites(int userId, int productId) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            favoriteDao.removeFromFavorites(userId, productId);
        });
    }

    public LiveData<Boolean> isFavorite(int userId, int productId) {
        return favoriteDao.isFavorite(userId, productId);
    }

    public LiveData<List<Product>> getFavoriteProducts(int userId) {
        return favoriteDao.getFavoriteProducts(userId);
    }

    public void clearUserFavorites(int userId) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            favoriteDao.clearUserFavorites(userId);
        });
    }
    public LiveData<List<Integer>> getFavoriteProductIds(int userId) {
        return favoriteDao.getFavoriteProductIds(userId);
    }
}