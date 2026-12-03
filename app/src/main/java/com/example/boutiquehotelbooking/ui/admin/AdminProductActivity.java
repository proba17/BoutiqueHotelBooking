
package com.example.boutiquehotelbooking.ui.admin;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import com.example.boutiquehotelbooking.utils.AdminAccess;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.boutiquehotelbooking.R;
import com.example.boutiquehotelbooking.data.database.entity.Product;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class AdminProductActivity extends AppCompatActivity {

    private static final String TAG = "AdminProductActivity";

    private static final String[] CITIES = {
            "Минск",
            "Витебск",
            "Гродно",
            "Брест",
            "Гомель",
            "Могилёв"
    };

    private AdminViewModel viewModel;
    private AdminProductAdapter adapter;
    private String currentImageBase64 = "";
    private ImageView currentDialogImageView;
    private String selectedCategory = "Минск";

    private final ActivityResultLauncher<Intent> imagePickerLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() != RESULT_OK
                                || result.getData() == null
                                || currentDialogImageView == null) {
                            return;
                        }

                        Uri imageUri = result.getData().getData();

                        if (imageUri == null) {
                            showToast("Не удалось выбрать фотографию");
                            return;
                        }

                        try {
                            Bitmap bitmap;

                            if (android.os.Build.VERSION.SDK_INT
                                    >= android.os.Build.VERSION_CODES.P) {

                                android.graphics.ImageDecoder.Source source =
                                        android.graphics.ImageDecoder.createSource(
                                                getContentResolver(),
                                                imageUri
                                        );

                                bitmap = android.graphics.ImageDecoder.decodeBitmap(
                                        source
                                );
                            } else {
                                bitmap = MediaStore.Images.Media.getBitmap(
                                        getContentResolver(),
                                        imageUri
                                );
                            }

                            if (bitmap == null) {
                                showToast("Не удалось загрузить фотографию");
                                return;
                            }

                            Bitmap compressedBitmap = compressBitmap(bitmap, 700);

                            currentDialogImageView.setImageBitmap(compressedBitmap);
                            currentImageBase64 = encodeToBase64(compressedBitmap);

                            Log.d(
                                    TAG,
                                    "Изображение выбрано, размер Base64: "
                                            + currentImageBase64.length()
                            );

                            showToast("Фото выбрано");

                        } catch (Exception e) {
                            Log.e(TAG, "Ошибка загрузки фотографии", e);
                            showToast("Ошибка загрузки фото");
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!AdminAccess.requireAdmin(this)) {
            return;
        }
        setContentView(R.layout.activity_admin_products);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this)
                .get(AdminViewModel.class);

        RecyclerView rvProducts = findViewById(R.id.rv_products);
        FloatingActionButton fabAdd = findViewById(R.id.fab_add_product);

        rvProducts.setLayoutManager(new LinearLayoutManager(this));

        adapter = new AdminProductAdapter(
                new AdminProductAdapter.OnProductActionListener() {
                    @Override
                    public void onEditProduct(Product product) {
                        showProductDialog(product);
                    }

                    @Override
                    public void onDeleteProduct(Product product) {
                        confirmDeleteProduct(product);
                    }
                }
        );

        rvProducts.setAdapter(adapter);

        viewModel.getAllProducts().observe(this, products -> {
            adapter.setProducts(products);
        });

        fabAdd.setOnClickListener(v -> showProductDialog(null));
    }

    private void showProductDialog(Product product) {
        boolean isEdit = product != null;

        currentImageBase64 = isEdit && product.getImageUrl() != null
                ? product.getImageUrl()
                : "";

        // При редактировании используем сохранённый город.
        selectedCategory = isEdit
                && product.getCategory() != null
                && !product.getCategory().trim().isEmpty()
                ? product.getCategory().trim()
                : "Минск";

        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        builder.setTitle(
                isEdit ? "Редактировать бутик-отель" : "Добавить бутик-отель"
        );

        View dialogView = getLayoutInflater().inflate(
                R.layout.dialog_product,
                null
        );

        builder.setView(dialogView);

        currentDialogImageView =
                dialogView.findViewById(R.id.iv_dialog_product_image);

        TextInputEditText etName =
                dialogView.findViewById(R.id.et_product_name);

        TextInputEditText etPrice =
                dialogView.findViewById(R.id.et_product_price);

        TextInputEditText etQuantity =
                dialogView.findViewById(R.id.et_product_quantity);

        TextInputEditText etDescription =
                dialogView.findViewById(R.id.et_product_description);

        Spinner spinnerCategory =
                dialogView.findViewById(R.id.spinner_category);

        List<String> cities = Arrays.asList(CITIES);

        ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                cities
        );

        cityAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerCategory.setAdapter(cityAdapter);

        int cityPosition = -1;

        for (int i = 0; i < CITIES.length; i++) {
            if (CITIES[i].equalsIgnoreCase(selectedCategory)
                    || (CITIES[i].equals("Могилёв")
                    && selectedCategory.equalsIgnoreCase("Могилев"))) {
                cityPosition = i;
                break;
            }
        }

        // по умолчанию устанавливаем Минск.
        if (cityPosition < 0) {
            cityPosition = 0;
        }

        spinnerCategory.setSelection(cityPosition);

        // Заполнение полей при редактировании.
        if (isEdit) {
            etName.setText(product.getName());

            etPrice.setText(
                    String.format(
                            Locale.US,
                            "%.2f",
                            product.getPrice()
                    )
            );

            etQuantity.setText(
                    String.valueOf(product.getQuantity())
            );

            etDescription.setText(
                    product.getDescription() != null
                            ? product.getDescription()
                            : ""
            );
        }

        // Загрузка существующей фотографии.
        loadDialogImage();

        // Выбор новой фотографии.
        currentDialogImageView.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");

            imagePickerLauncher.launch(
                    Intent.createChooser(intent, "Выберите фотографию")
            );
        });

        builder.setPositiveButton("Сохранить", null);

        builder.setNegativeButton(
                "Отмена",
                (dialog, which) -> currentDialogImageView = null
        );

        AlertDialog dialog = builder.create();

        dialog.setOnShowListener(ignored -> {
            android.widget.Button saveButton =
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE);

            saveButton.setOnClickListener(v -> {
                String name = getText(etName);
                String priceString = getText(etPrice);
                String quantityString = getText(etQuantity);
                String description = getText(etDescription);

                if (name.isEmpty()) {
                    etName.setError("Введите название бутик-отеля");
                    etName.requestFocus();
                    return;
                }

                if (priceString.isEmpty()) {
                    etPrice.setError("Введите цену");
                    etPrice.requestFocus();
                    return;
                }

                if (quantityString.isEmpty()) {
                    etQuantity.setError("Введите количество");
                    etQuantity.requestFocus();
                    return;
                }

                final double price;
                final int quantity;

                try {
                    price = Double.parseDouble(
                            priceString.replace(',', '.')
                    );
                    quantity = Integer.parseInt(quantityString);
                } catch (NumberFormatException e) {
                    showToast("Проверьте цену и количество");
                    return;
                }

                if (!Double.isFinite(price) || price < 0) {
                    etPrice.setError(
                            "Цена должна быть неотрицательной"
                    );
                    etPrice.requestFocus();
                    return;
                }

                if (quantity < 0) {
                    etQuantity.setError(
                            "Количество не может быть отрицательным"
                    );
                    etQuantity.requestFocus();
                    return;
                }

                // Сохраняем выбранный город в существующее поле category.
                final String finalCategory =
                        spinnerCategory.getSelectedItem() != null
                                ? spinnerCategory.getSelectedItem().toString()
                                : "Минск";

                saveButton.setEnabled(false);

                AdminViewModel.OperationCallback callback =
                        new AdminViewModel.OperationCallback() {
                            @Override
                            public void onSuccess() {
                                showToast(
                                        isEdit
                                                ? "Данные бутик-отеля обновлены"
                                                : "Бутик-отель добавлен"
                                );

                                dialog.dismiss();
                            }

                            @Override
                            public void onError(Exception error) {
                                Log.e(
                                        TAG,
                                        isEdit
                                                ? "Ошибка обновления отеля"
                                                : "Ошибка добавления отеля",
                                        error
                                );

                                saveButton.setEnabled(true);

                                showToast(
                                        "Не удалось сохранить изменения: "
                                                + (error.getMessage() != null
                                                ? error.getMessage()
                                                : "неизвестная ошибка")
                                );
                            }
                        };

                if (isEdit) {
                    product.setName(name);
                    product.setDescription(description);
                    product.setPrice(price);
                    product.setQuantity(quantity);
                    product.setCategory(finalCategory);
                    product.setImageUrl(currentImageBase64);

                    viewModel.updateProduct(product, callback);
                } else {
                    Product newProduct = new Product(
                            name,
                            description,
                            price,
                            quantity,
                            finalCategory,
                            currentImageBase64
                    );

                    viewModel.insertProduct(newProduct, callback);
                }
            });
        });

        dialog.setOnDismissListener(d -> currentDialogImageView = null);

        dialog.show();
    }

    private String getText(TextInputEditText editText) {
        return editText.getText() == null
                ? ""
                : editText.getText().toString().trim();
    }

    private void loadDialogImage() {
        if (currentDialogImageView == null) {
            return;
        }

        boolean imageLoaded = false;

        if (currentImageBase64 != null
                && !currentImageBase64.trim().isEmpty()) {

            try {
                byte[] decoded = Base64.decode(
                        currentImageBase64,
                        Base64.DEFAULT
                );

                Bitmap bitmap = BitmapFactory.decodeByteArray(
                        decoded,
                        0,
                        decoded.length
                );

                if (bitmap != null) {
                    currentDialogImageView.setImageBitmap(bitmap);
                    imageLoaded = true;
                }
            } catch (IllegalArgumentException e) {
                Log.d(TAG, "Изображение не является Base64");
            }

            if (!imageLoaded) {
                int resourceId = getResources().getIdentifier(
                        currentImageBase64,
                        "drawable",
                        getPackageName()
                );

                if (resourceId != 0) {
                    currentDialogImageView.setImageResource(resourceId);
                    imageLoaded = true;
                }
            }
        }

        if (!imageLoaded) {
            currentDialogImageView.setImageResource(
                    android.R.drawable.ic_menu_gallery
            );
        }
    }

    private void confirmDeleteProduct(Product product) {
        new AlertDialog.Builder(this)
                .setTitle("Удаление бутик-отеля")
                .setMessage(
                        "Удалить бутик-отель «"
                                + product.getName()
                                + "»?\n\n"
                                + "Связанные типы номеров также будут удалены."
                )
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Удалить", (dialog, which) -> {
                    viewModel.deleteProduct(
                            product,
                            new AdminViewModel.OperationCallback() {
                                @Override
                                public void onSuccess() {
                                    showToast("Бутик-отель удалён");
                                }

                                @Override
                                public void onError(Exception error) {
                                    Log.e(
                                            TAG,
                                            "Ошибка удаления отеля",
                                            error
                                    );

                                    showToast("Не удалось удалить отель");
                                }
                            }
                    );
                })
                .show();
    }

    private Bitmap compressBitmap(Bitmap bitmap, int maxSize) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();

        if (width <= 0 || height <= 0) {
            return bitmap;
        }

        float scale = Math.min(
                1f,
                (float) maxSize / Math.max(width, height)
        );

        int newWidth = Math.max(1, Math.round(width * scale));
        int newHeight = Math.max(1, Math.round(height * scale));

        if (newWidth == width && newHeight == height) {
            return bitmap;
        }

        return Bitmap.createScaledBitmap(
                bitmap,
                newWidth,
                newHeight,
                true
        );
    }

    private String encodeToBase64(Bitmap bitmap) {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();

        bitmap.compress(
                Bitmap.CompressFormat.JPEG,
                75,
                stream
        );

        return Base64.encodeToString(
                stream.toByteArray(),
                Base64.DEFAULT
        );
    }

    private void showToast(String message) {
        Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }
}
