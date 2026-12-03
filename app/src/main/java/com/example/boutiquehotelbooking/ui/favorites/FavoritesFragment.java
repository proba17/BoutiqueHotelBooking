
package com.example.boutiquehotelbooking.ui.favorites;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.boutiquehotelbooking.R;
import com.example.boutiquehotelbooking.data.database.entity.Product;
import com.example.boutiquehotelbooking.ui.products.ProductAdapter;
import com.example.boutiquehotelbooking.ui.products.ProductDetailActivity;

import java.util.List;

public class FavoritesFragment extends Fragment {

    private FavoritesViewModel viewModel;
    private ProductAdapter adapter;

    private RecyclerView rvFavorites;
    private View emptyState;

    private int userId = -1;
    private String userRole = "";

    public FavoritesFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(
                R.layout.fragment_favorites,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        readArguments();

        rvFavorites = view.findViewById(R.id.rv_favorites);
        emptyState = view.findViewById(R.id.empty_state);

        rvFavorites.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        viewModel = new ViewModelProvider(this)
                .get(FavoritesViewModel.class);

        configureAdapter();
        observeFavorites();
    }

    private void readArguments() {
        Bundle arguments = getArguments();

        if (arguments != null) {
            userId = arguments.getInt("user_id", -1);

            String role = arguments.getString("user_role");
            userRole = role != null ? role : "";
        }
    }

    private void configureAdapter() {
        adapter = new ProductAdapter(

                // 1. Нажатие на карточку отеля:
                // открываем подробную информацию.
                (product, imageView) -> {
                    if (product == null || !isAdded()) {
                        return;
                    }

                    openProductDetails(product, imageView);
                },

                // 2. Удаление отеля из избранного.
                (product, position) -> {
                    if (product == null || !isAdded()) {
                        return;
                    }

                    viewModel.removeFromFavorites(
                            userId,
                            product.getId()
                    );

                    Toast.makeText(
                            requireContext(),
                            "Отель удалён из избранного",
                            Toast.LENGTH_SHORT
                    ).show();
                },

                // 3. Кнопка «Выбрать даты»:
                // открываем экран бронирования.
                product -> {
                    if (product == null || !isAdded()) {
                        return;
                    }

                    if (userId <= 0) {
                        Toast.makeText(
                                requireContext(),
                                "Войдите в аккаунт, чтобы забронировать номер",
                                Toast.LENGTH_LONG
                        ).show();
                        return;
                    }

                    openProductDetails(product, null);
                }
        );

        adapter.setCurrentUserId(userId);

        rvFavorites.setAdapter(adapter);
    }

    private void openProductDetails(
            @NonNull Product product,
            @Nullable ImageView imageView
    ) {
        if (!isAdded()) {
            return;
        }

        Intent intent = new Intent(
                requireContext(),
                ProductDetailActivity.class
        );

        intent.putExtra("product_id", product.getId());
        intent.putExtra("user_id", userId);
        intent.putExtra("user_role", userRole);

        // Если у карточки есть изображение,
        // открываем экран с анимацией перехода.
        if (imageView != null
                && android.os.Build.VERSION.SDK_INT >=
                android.os.Build.VERSION_CODES.LOLLIPOP) {

            try {
                android.app.ActivityOptions options =
                        android.app.ActivityOptions.makeSceneTransitionAnimation(
                                requireActivity(),
                                imageView,
                                "product_image"
                        );

                startActivity(intent, options.toBundle());
                return;

            } catch (Exception e) {
                // Если переход с анимацией недоступен,
                // открываем экран обычным способом.
            }
        }

        startActivity(intent);
    }

    private void observeFavorites() {
        if (userId <= 0) {
            showEmptyState(true);
            return;
        }

        // Список отелей пользователя.
        viewModel.getFavoriteProducts(userId)
                .observe(getViewLifecycleOwner(), products -> {
                    if (!isAdded()) {
                        return;
                    }

                    List<Product> favoriteProducts = products;

                    adapter.setProducts(favoriteProducts);

                    showEmptyState(
                            favoriteProducts == null
                                    || favoriteProducts.isEmpty()
                    );
                });

        // Состояние значков избранного.
        viewModel.getFavoriteProductIds(userId)
                .observe(getViewLifecycleOwner(), favoriteIds -> {
                    if (!isAdded()) {
                        return;
                    }

                    adapter.updateFavoriteStates(favoriteIds);
                });
    }

    private void showEmptyState(boolean isEmpty) {
        if (rvFavorites != null) {
            rvFavorites.setVisibility(
                    isEmpty ? View.GONE : View.VISIBLE
            );
        }

        if (emptyState != null) {
            emptyState.setVisibility(
                    isEmpty ? View.VISIBLE : View.GONE
            );
        }
    }
}
