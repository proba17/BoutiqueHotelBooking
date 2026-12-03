
package com.example.boutiquehotelbooking.ui.products;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.boutiquehotelbooking.R;
import com.example.boutiquehotelbooking.data.database.entity.Product;
import com.example.boutiquehotelbooking.ui.cart.CartViewModel;

import java.util.ArrayList;

public class FavoritesActivity extends AppCompatActivity {

    private static final String TAG = "FavoritesActivity";

    private ProductListViewModel viewModel;
    private CartViewModel cartViewModel;
    private ProductAdapter adapter;

    private int userId;
    private String userRole;

    private RecyclerView recyclerView;
    private TextView tvEmpty;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        findViewById(R.id.btn_favorites_back)
                .setOnClickListener(v -> finish());

        SharedPreferences prefs =
                getSharedPreferences("app_prefs", MODE_PRIVATE);

        userId = getIntent().getIntExtra(
                "user_id",
                prefs.getInt("current_user_id", -1)
        );

        userRole = getIntent().getStringExtra("user_role");

        if (userRole == null) {
            userRole = prefs.getString("current_user_role", "BUYER");
        }

        if (userId <= 0) {
            Toast.makeText(
                    this,
                    "Не удалось определить пользователя",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        recyclerView = findViewById(R.id.rv_favorite_products);
        tvEmpty = findViewById(R.id.tv_empty_favorites);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        viewModel = new ViewModelProvider(this)
                .get(ProductListViewModel.class);

        cartViewModel = new ViewModelProvider(this)
                .get(CartViewModel.class);

        adapter = new ProductAdapter(
                // Открытие карточки товара
                (product, imageView) -> openProduct(product, imageView),
                // Удаление товара из избранного
                (product, position) -> removeFavorite(product),
                // Добавление товара в корзину
                product -> {
                    if (product == null) {
                        Toast.makeText(
                                FavoritesActivity.this,
                                "Не удалось определить товар",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    Log.d(TAG, "Нажата кнопка корзины: " + product.getName());

                    cartViewModel.addToCart(
                            userId,
                            product,
                            (success, message) -> {
                                Log.d(
                                        TAG,
                                        "Результат добавления: success="
                                                + success
                                                + ", message="
                                                + message
                                );

                                Toast.makeText(
                                        FavoritesActivity.this,
                                        message,
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                    );
                }
        );

        adapter.setCurrentUserId(userId);
        recyclerView.setAdapter(adapter);
        // Загружаем товары из избранного
        viewModel.getFavoriteProducts(userId).observe(this, products -> {
            adapter.setProducts(products);
            boolean isEmpty = products == null || products.isEmpty();
            tvEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            recyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        });
        // Обновляем состояние значков избранного
        viewModel.getFavoriteProductIds(userId).observe(this, favoriteIds -> {
            adapter.updateFavoriteStates(
                    favoriteIds != null
                            ? favoriteIds
                            : new ArrayList<>()
            );
        });
    }
    private void openProduct(Product product, View imageView) {
        if (product == null) {
            return;
        }

        Intent intent = new Intent(
                FavoritesActivity.this,
                ProductDetailActivity.class
        );

        intent.putExtra("product_id", product.getId());
        intent.putExtra("user_id", userId);
        intent.putExtra("user_role", userRole);

        startActivity(intent);
    }

    private void removeFavorite(Product product) {
        if (product == null) {
            return;
        }

        viewModel.removeFromFavorites(userId, product.getId());

        Toast.makeText(
                this,
                "Товар удалён из избранного",
                Toast.LENGTH_SHORT
        ).show();
    }
}
