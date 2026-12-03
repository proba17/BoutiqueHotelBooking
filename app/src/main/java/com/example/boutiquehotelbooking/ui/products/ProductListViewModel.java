package com.example.boutiquehotelbooking.ui.products;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.boutiquehotelbooking.data.database.entity.Product;
import com.example.boutiquehotelbooking.data.repository.FavoriteRepository;
import com.example.boutiquehotelbooking.data.repository.ProductRepository;
import java.util.List;

public class ProductListViewModel extends AndroidViewModel {
    private final ProductRepository productRepository;
    private final FavoriteRepository favoriteRepository;
    private final LiveData<List<Product>> allProducts;
    private final LiveData<List<String>> allCategories;

    public ProductListViewModel(Application application) {
        super(application);
        productRepository = new ProductRepository(application);
        favoriteRepository = new FavoriteRepository(application);
        allProducts = productRepository.getAllProducts();
        allCategories = productRepository.getAllCategories();
    }

    public LiveData<List<Product>> getAllProducts() { return allProducts; }
    public LiveData<List<String>> getAllCategories() { return allCategories; }

    public LiveData<List<Product>> getProductsByCategory(String category) {
        return productRepository.getProductsByCategory(category);
    }

    public LiveData<List<Product>> searchProducts(String query) {
        return productRepository.searchProducts(query);
    }

    public void addToFavorites(int userId, int productId) {
        favoriteRepository.addToFavorites(userId, productId);
    }

    public void removeFromFavorites(int userId, int productId) {
        favoriteRepository.removeFromFavorites(userId, productId);
    }

    public LiveData<List<Integer>> getFavoriteProductIds(int userId) {
        return favoriteRepository.getFavoriteProductIds(userId);
    }

    public LiveData<List<Product>> getFavoriteProducts(int userId) {
        return favoriteRepository.getFavoriteProducts(userId);
    }

    public void insert(Product product) { productRepository.insert(product); }
    public void update(Product product) { productRepository.update(product); }
    public void delete(Product product) { productRepository.delete(product); }

}