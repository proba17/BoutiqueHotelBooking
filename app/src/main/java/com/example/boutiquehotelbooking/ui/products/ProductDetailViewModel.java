package com.example.boutiquehotelbooking.ui.products;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.boutiquehotelbooking.data.database.entity.Product;
import com.example.boutiquehotelbooking.data.repository.ProductRepository;

public class ProductDetailViewModel extends AndroidViewModel {
    private final ProductRepository repository;

    public ProductDetailViewModel(Application application) {
        super(application);
        repository = new ProductRepository(application);
    }

    public LiveData<Product> getProductById(int productId) {
        return repository.getProductById(productId);
    }
}