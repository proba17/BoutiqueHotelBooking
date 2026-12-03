package com.example.boutiquehotelbooking.data.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.boutiquehotelbooking.data.database.AppDatabase;
import com.example.boutiquehotelbooking.data.database.dao.ProductDao;
import com.example.boutiquehotelbooking.data.database.entity.Product;
import java.util.List;
import java.util.concurrent.Future;

public class ProductRepository {
    private final ProductDao productDao;
    private final LiveData<List<Product>> allProducts;

    public ProductRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        productDao = db.productDao();
        allProducts = productDao.getAllProducts();
    }

    public Future<Long> insert(Product product) {
        return AppDatabase.databaseWriteExecutor.submit(() -> productDao.insert(product));
    }

    public void update(Product product) {
        AppDatabase.databaseWriteExecutor.execute(() -> productDao.update(product));
    }

    public void delete(Product product) {
        AppDatabase.databaseWriteExecutor.execute(() -> productDao.delete(product));
    }

    public LiveData<List<Product>> getAllProducts() {
        return allProducts;
    }

    public LiveData<Product> getProductById(int id) {
        return productDao.getProductById(id);
    }

    public LiveData<List<Product>> searchProducts(String query) {
        return productDao.searchProducts(query);
    }

    public Product getProductByIdSync(int id) {
        return productDao.getProductByIdSync(id);
    }

    public LiveData<List<Product>> getProductsByCategory(String category) {
        return productDao.getProductsByCategory(category);
    }

    public LiveData<List<String>> getAllCategories() {
        return productDao.getAllCategories();
    }

    public LiveData<Integer> getTotalProductsCount() {
        return productDao.getTotalProductsCount();
    }

    public LiveData<List<Product>> getLowStockProducts() {
        return productDao.getLowStockProducts();
    }

    public int getTotalProductsCountSync() {
        return productDao.getTotalProductsCountSync();
    }
}

