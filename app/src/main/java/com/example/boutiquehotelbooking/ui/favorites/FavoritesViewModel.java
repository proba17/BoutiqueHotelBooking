package com.example.boutiquehotelbooking.ui.favorites;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.boutiquehotelbooking.data.database.entity.Product;
import com.example.boutiquehotelbooking.data.repository.FavoriteRepository;
import java.util.List;

public class FavoritesViewModel extends AndroidViewModel {
    private final FavoriteRepository repository;

    public FavoritesViewModel(Application application) {
        super(application);
        repository = new FavoriteRepository(application);
    }

    public LiveData<List<Product>> getFavoriteProducts(int userId) {
        return repository.getFavoriteProducts(userId);
    }

    public LiveData<List<Integer>> getFavoriteProductIds(int userId) {
        return repository.getFavoriteProductIds(userId);
    }

    public void removeFromFavorites(int userId, int productId) {
        repository.removeFromFavorites(userId, productId);
    }
}