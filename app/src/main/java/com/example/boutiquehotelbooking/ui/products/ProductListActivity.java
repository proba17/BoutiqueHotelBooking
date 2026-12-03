package com.example.boutiquehotelbooking.ui.products;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.boutiquehotelbooking.R;
import com.example.boutiquehotelbooking.data.database.entity.Product;
import com.example.boutiquehotelbooking.ui.admin.AdminProductActivity;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductListActivity extends AppCompatActivity {

    private static final String TAG = "ProductListActivity";

    private ProductListViewModel viewModel;
    private ProductAdapter adapter;

    private int userId = -1;
    private String userRole = "";

    private String currentCategory = "Все";
    private String currentQuery = "";
    private final List<Product> allProducts = new ArrayList<>();
    private final List<String> categories = new ArrayList<>();

    private RecyclerView recyclerView;
    private ChipGroup chipGroup;
    private View emptyView;
    private EditText searchEditText;
    private ImageButton clearSearchButton;
    private FloatingActionButton addProductButton;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_product_list);
        android.widget.Toast.makeText(
                this,
                "ProductListActivity: проверка",
                android.widget.Toast.LENGTH_LONG
        ).show();
        userId = getIntent().getIntExtra("user_id", -1);
        userRole = getIntent().getStringExtra("user_role");

        if (userRole == null) {
            userRole = "";
        }

        Log.d(TAG, "Открытие каталога: userId=" + userId
                + ", role=" + userRole);

        viewModel = new ViewModelProvider(this)
                .get(ProductListViewModel.class);

        recyclerView = findViewById(R.id.rv_products);
        chipGroup = findViewById(R.id.chip_group_categories);
        emptyView = findViewById(R.id.tv_empty_products);
        searchEditText = findViewById(R.id.et_product_search);
        clearSearchButton = findViewById(R.id.btn_clear_search);
        addProductButton = findViewById(R.id.fab_add_product);

        if (recyclerView == null) {
            Toast.makeText(
                    this,
                    "Не найден список гостиниц в разметке",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);

        setupAdapter();
        setupSearch();
        setupCategoryChips();
        setupAdminButton();

        observeProducts();
        observeCategories();
        observeFavorites();
    }


    private void setupAdapter() {
        adapter = new ProductAdapter(
                (product, imageView) -> openProductDetails(product),
                (product, position) -> toggleFavorite(product),
                product -> openProductDetails(product)
        );

        adapter.setCurrentUserId(userId);
        recyclerView.setAdapter(adapter);
    }




    private void setupSearch() {
        if (searchEditText == null) {
            Log.w(TAG, "Поле поиска et_product_search не найдено");
            return;
        }

        searchEditText.setImeOptions(EditorInfo.IME_ACTION_SEARCH);

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after
            ) {
           }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count
            ) {
                currentQuery = s == null ? "" : s.toString().trim();
                applyFilters();

                if (clearSearchButton != null) {
                    clearSearchButton.setVisibility(
                            currentQuery.isEmpty()
                                    ? View.GONE
                                    : View.VISIBLE
                    );
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        if (clearSearchButton != null) {
            clearSearchButton.setOnClickListener(v ->
                    searchEditText.setText("")
            );

            clearSearchButton.setVisibility(View.GONE);
        }

        searchEditText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                applyFilters();
                return true;
            }
            return false;
        });
    }

    private void observeProducts() {
        viewModel.getAllProducts().observe(this, products -> {
            allProducts.clear();

            if (products != null) {
                allProducts.addAll(products);
            }

            applyFilters();
        });
    }

    private void observeCategories() {
        viewModel.getAllCategories().observe(this, categoryList -> {
            categories.clear();

            if (categoryList != null) {
                categories.addAll(categoryList);
            }

            updateCategoryChips(categories);
        });
    }


    private void observeFavorites() {
        if (userId <= 0) {
            return;
        }

        viewModel.getFavoriteProductIds(userId).observe(this, favoriteIds -> {
            if (adapter != null) {
                adapter.updateFavoriteStates(favoriteIds);
            }
        });
    }


    private void setupCategoryChips() {
        if (chipGroup == null) {
            Log.w(TAG, "Группа категорий не найдена");
            return;
        }

        chipGroup.setSingleSelection(true);
        chipGroup.setSelectionRequired(false);

        updateCategoryChips(categories);
    }

    private void updateCategoryChips(List<String> categoryList) {
        if (chipGroup == null) {
            return;
        }

        chipGroup.removeAllViews();

        createCategoryChip("Все");

        if (categoryList != null) {
            for (String category : categoryList) {
                if (category == null || category.trim().isEmpty()) {
                    continue;
                }

                if (!"Все".equalsIgnoreCase(category.trim())) {
                    createCategoryChip(category.trim());
                }
            }
        }

        for (int i = 0; i < chipGroup.getChildCount(); i++) {
            View child = chipGroup.getChildAt(i);

            if (child instanceof Chip) {
                Chip chip = (Chip) child;

                if (chip.getText().toString().equalsIgnoreCase(currentCategory)) {
                    chip.setChecked(true);
                    break;
                }
            }
        }
    }

    private void createCategoryChip(String category) {
        if (chipGroup == null) {
            return;
        }

        Chip chip = new Chip(this);
        chip.setText(category);
        chip.setCheckable(true);
        chip.setClickable(true);
        chip.setTextSize(14);
        chip.setEnsureMinTouchTargetSize(true);

        chip.setChecked(category.equalsIgnoreCase(currentCategory));

        chip.setOnClickListener(v -> {
            currentCategory = category;
            applyFilters();
        });

        chipGroup.addView(chip);
    }

    private void applyFilters() {
        if (adapter == null) {
            return;
        }

        List<Product> filteredProducts = new ArrayList<>();

        String query = safeLower(currentQuery);
        String selectedCategory = safeLower(currentCategory);

        for (Product product : allProducts) {
            if (product == null) {
                continue;
            }

            String name = safeLower(product.getName());
            String description = safeLower(product.getDescription());
            String category = safeLower(product.getCategory());
            String city = safeLower(extractCity(product));

            boolean matchesQuery = query.isEmpty()
                    || name.contains(query)
                    || description.contains(query)
                    || category.contains(query)
                    || city.contains(query);

            boolean matchesCategory = selectedCategory.isEmpty()
                    || selectedCategory.equals("все")
                    || category.equals(selectedCategory);

            if (matchesQuery && matchesCategory) {
                filteredProducts.add(product);
            }
        }

        adapter.setProducts(filteredProducts);

        if (emptyView != null) {
            emptyView.setVisibility(
                    filteredProducts.isEmpty()
                            ? View.VISIBLE
                            : View.GONE
            );
        }

        recyclerView.setVisibility(
                filteredProducts.isEmpty()
                        ? View.GONE
                        : View.VISIBLE
        );
    }

    private String extractCity(Product product) {
        if (product == null) {
            return "";
        }

        String description = product.getDescription();

        if (description == null) {
            return "";
        }

        return description;
    }

    private String safeLower(String value) {
        return value == null
                ? ""
                : value.toLowerCase(Locale.ROOT).trim();
    }

    private void toggleFavorite(Product product) {
        if (product == null || product.getId() <= 0) {
            return;
        }

        if (userId <= 0) {
            Toast.makeText(
                    this,
                    "Не удалось определить пользователя",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        boolean newFavoriteState = !adapter.isFavorite(product.getId());

        adapter.setFavoriteState(product.getId(), newFavoriteState);

        if (newFavoriteState) {
            viewModel.addToFavorites(userId, product.getId());
        } else {
            viewModel.removeFromFavorites(userId, product.getId());
        }
    }

    private void openProductDetails(Product product) {
        openProductDetails(product, null);
    }

    private void openProductDetails(Product product, android.widget.ImageView imageView) {
        if (product == null) {
            return;
        }

        Intent intent = new Intent(
                ProductListActivity.this,
                ProductDetailActivity.class
        );

        intent.putExtra("product_id", product.getId());
        intent.putExtra("user_id", userId);
        intent.putExtra("user_role", userRole);

        startActivity(intent);
    }

    private void setupAdminButton() {
        if (addProductButton == null) {
            return;
        }

        boolean isAdmin = "ADMIN".equalsIgnoreCase(userRole);

        addProductButton.setVisibility(
                isAdmin ? View.VISIBLE : View.GONE
        );

        if (isAdmin) {
            addProductButton.setOnClickListener(v -> {
                Intent intent = new Intent(
                        ProductListActivity.this,
                        AdminProductActivity.class
                );

                intent.putExtra("user_id", userId);
                intent.putExtra("user_role", userRole);

                startActivity(intent);
            });
        }
    }
}
