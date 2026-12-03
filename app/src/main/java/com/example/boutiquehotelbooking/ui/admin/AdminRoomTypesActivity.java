
package com.example.boutiquehotelbooking.ui.admin;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.boutiquehotelbooking.R;
import com.example.boutiquehotelbooking.data.database.AppDatabase;
import com.example.boutiquehotelbooking.data.database.entity.Product;
import com.example.boutiquehotelbooking.data.database.entity.RoomType;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdminRoomTypesActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;
    private Spinner spinnerHotels;
    private RecyclerView rvRoomTypes;
    private TextView tvEmpty;
    private FloatingActionButton fabAdd;

    private AppDatabase database;
    private AdminRoomTypeAdapter adapter;

    private final List<Product> hotels = new ArrayList<>();
    private final List<String> hotelNames = new ArrayList<>();

    private ArrayAdapter<String> hotelsSpinnerAdapter;
    private LiveData<List<RoomType>> currentRoomTypesLiveData;
    private Observer<List<RoomType>> roomTypesObserver;

    private int selectedHotelId = -1;
    private boolean spinnerInitialized = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_room_types);

        database = AppDatabase.getInstance(getApplicationContext());

        initViews();
        setupToolbar();
        setupRecyclerView();
        setupHotelSpinner();
        setupListeners();
        loadHotels();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar_room_types);
        spinnerHotels = findViewById(R.id.spinner_hotels);
        rvRoomTypes = findViewById(R.id.rv_room_types);
        tvEmpty = findViewById(R.id.tv_room_types_empty);
        fabAdd = findViewById(R.id.fab_add_room_type);
    }

    private void setupToolbar() {
        if (toolbar != null) {
            toolbar.setTitle("Типы номеров");
            toolbar.setNavigationOnClickListener(v -> finish());
        }
    }

    private void setupRecyclerView() {
        rvRoomTypes.setLayoutManager(new LinearLayoutManager(this));

        adapter = new AdminRoomTypeAdapter(new AdminRoomTypeAdapter.Listener() {
            @Override
            public void onEdit(RoomType roomType) {
                showRoomTypeDialog(roomType);
            }

            @Override
            public void onDelete(RoomType roomType) {
                confirmDelete(roomType);
            }
        });

        rvRoomTypes.setAdapter(adapter);
    }

    private void setupHotelSpinner() {
        hotelsSpinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                hotelNames
        );
        hotelsSpinnerAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );
        spinnerHotels.setAdapter(hotelsSpinnerAdapter);

        spinnerHotels.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {
                        if (position < 0 || position >= hotels.size()) {
                            selectedHotelId = -1;
                            adapter.setItems(new ArrayList<>());
                            updateEmptyState();
                            return;
                        }

                        Product hotel = hotels.get(position);
                        selectedHotelId = hotel.getId();
                        observeRoomTypes(selectedHotelId);
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent
                    ) {
                        selectedHotelId = -1;
                        adapter.setItems(new ArrayList<>());
                        updateEmptyState();
                    }
                }
        );
    }

    private void setupListeners() {
        fabAdd.setOnClickListener(v -> {
            if (selectedHotelId <= 0) {
                Toast.makeText(
                        this,
                        "Сначала выберите отель",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            showRoomTypeDialog(null);
        });
    }

    private void loadHotels() {
        database.productDao().getAllProducts().observe(this, products -> {
            hotels.clear();
            hotelNames.clear();

            if (products != null) {
                for (Product product : products) {
                    if (product == null) {
                        continue;
                    }

                    // Если в базе хранятся только отели, добавляем все товары.
                    // Если есть другие категории, здесь можно добавить фильтр.
                    hotels.add(product);

                    String name = product.getName();
                    if (name == null || name.trim().isEmpty()) {
                        name = "Отель #" + product.getId();
                    }

                    hotelNames.add(name);
                }
            }

            hotelsSpinnerAdapter.notifyDataSetChanged();

            if (hotels.isEmpty()) {
                selectedHotelId = -1;
                adapter.setItems(new ArrayList<>());
                updateEmptyState();

                Toast.makeText(
                        this,
                        "Отели не найдены. Сначала добавьте отель.",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            if (!spinnerInitialized) {
                spinnerInitialized = true;
                spinnerHotels.setSelection(0);
            } else {
                int index = findHotelIndex(selectedHotelId);
                spinnerHotels.setSelection(Math.max(index, 0));
            }
        });
    }

    private int findHotelIndex(int hotelId) {
        for (int i = 0; i < hotels.size(); i++) {
            if (hotels.get(i).getId() == hotelId) {
                return i;
            }
        }
        return 0;
    }

    private void observeRoomTypes(int hotelId) {
        if (currentRoomTypesLiveData != null && roomTypesObserver != null) {
            currentRoomTypesLiveData.removeObserver(roomTypesObserver);
        }

        currentRoomTypesLiveData =
                database.roomTypeDao().getRoomTypesByProduct(hotelId);

        roomTypesObserver = roomTypes -> {
            adapter.setItems(
                    roomTypes == null
                            ? new ArrayList<>()
                            : new ArrayList<>(roomTypes)
            );
            updateEmptyState();
        };

        currentRoomTypesLiveData.observe(this, roomTypesObserver);
    }

    private void updateEmptyState() {
        boolean empty = adapter == null || adapter.getItemCount() == 0;

        if (tvEmpty != null) {
            tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            tvEmpty.setText(
                    selectedHotelId > 0
                            ? "Для этого отеля пока нет типов номеров"
                            : "Сначала добавьте или выберите отель"
            );
        }

        if (rvRoomTypes != null) {
            rvRoomTypes.setVisibility(empty ? View.GONE : View.VISIBLE);
        }
    }

    private void showRoomTypeDialog(@Nullable RoomType existingRoomType) {
        if (selectedHotelId <= 0) {
            Toast.makeText(
                    this,
                    "Сначала выберите отель",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        boolean isEditing = existingRoomType != null;

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);

        int horizontalPadding = dp(24);
        int verticalPadding = dp(8);

        container.setPadding(
                horizontalPadding,
                verticalPadding,
                horizontalPadding,
                0
        );

        EditText etName = createInput(
                "Название (например, Стандарт)",
                InputType.TYPE_CLASS_TEXT
        );

        EditText etCapacity = createInput(
                "Вместимость, человек",
                InputType.TYPE_CLASS_NUMBER
        );

        EditText etPrice = createInput(
                "Цена за ночь",
                InputType.TYPE_CLASS_NUMBER
                        | InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        EditText etQuantity = createInput(
                "Количество таких номеров",
                InputType.TYPE_CLASS_NUMBER
        );

        container.addView(etName);
        container.addView(etCapacity);
        container.addView(etPrice);
        container.addView(etQuantity);

        if (isEditing) {
            etName.setText(existingRoomType.getName());
            etCapacity.setText(
                    String.valueOf(existingRoomType.getCapacity())
            );
            etPrice.setText(
                    String.format(
                            Locale.US,
                            "%.2f",
                            existingRoomType.getPricePerNight()
                    )
            );
            etQuantity.setText(
                    String.valueOf(existingRoomType.getQuantity())
            );
        } else {
            etCapacity.setText("2");
            etPrice.setText("0");
            etQuantity.setText("1");
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(isEditing
                        ? "Редактирование типа номера"
                        : "Добавление типа номера")
                .setView(container)
                .setNegativeButton("Отмена", null)
                .setPositiveButton(
                        isEditing ? "Сохранить" : "Добавить",
                        null
                )
                .create();

        dialog.setOnShowListener(ignored -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {
                        String name = etName.getText()
                                .toString()
                                .trim();

                        String capacityText = etCapacity.getText()
                                .toString()
                                .trim();

                        String priceText = etPrice.getText()
                                .toString()
                                .trim()
                                .replace(',', '.');

                        String quantityText = etQuantity.getText()
                                .toString()
                                .trim();

                        if (name.isEmpty()) {
                            etName.setError("Введите название");
                            return;
                        }

                        int capacity;
                        double price;
                        int quantity;

                        try {
                            capacity = Integer.parseInt(capacityText);
                            price = Double.parseDouble(priceText);
                            quantity = Integer.parseInt(quantityText);
                        } catch (NumberFormatException e) {
                            Toast.makeText(
                                    this,
                                    "Проверьте введённые числовые значения",
                                    Toast.LENGTH_SHORT
                            ).show();
                            return;
                        }

                        if (capacity < 1) {
                            etCapacity.setError(
                                    "Вместимость должна быть не менее 1"
                            );
                            return;
                        }

                        if (!Double.isFinite(price) || price < 0) {
                            etPrice.setError(
                                    "Цена должна быть неотрицательной"
                            );
                            return;
                        }

                        if (quantity < 0) {
                            etQuantity.setError(
                                    "Количество не может быть отрицательным"
                            );
                            return;
                        }

                        RoomType roomType;

                        if (isEditing) {
                            roomType = existingRoomType;
                            roomType.setName(name);
                            roomType.setCapacity(capacity);
                            roomType.setPricePerNight(price);
                            roomType.setQuantity(quantity);
                        } else {
                            roomType = new RoomType(
                                    selectedHotelId,
                                    name,
                                    capacity,
                                    price,
                                    quantity
                            );
                        }

                        saveRoomType(roomType, !isEditing, dialog);
                    });
        });

        dialog.show();
    }

    private EditText createInput(String hint, int inputType) {
        EditText editText = new EditText(this);
        editText.setHint(hint);
        editText.setInputType(inputType);
        editText.setSingleLine(true);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.bottomMargin = dp(8);
        editText.setLayoutParams(params);

        return editText;
    }

    private void saveRoomType(
            RoomType roomType,
            boolean isNew,
            AlertDialog dialog
    ) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                if (isNew) {
                    database.roomTypeDao().insert(roomType);
                } else {
                    database.roomTypeDao().update(roomType);
                }

                runOnUiThread(() -> {
                    dialog.dismiss();

                    Toast.makeText(
                            this,
                            isNew
                                    ? "Тип номера добавлен"
                                    : "Изменения сохранены",
                            Toast.LENGTH_SHORT
                    ).show();
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(
                        this,
                        "Не удалось сохранить тип номера: "
                                + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show());
            }
        });
    }

    private void confirmDelete(RoomType roomType) {
        new AlertDialog.Builder(this)
                .setTitle("Удаление типа номера")
                .setMessage(
                        "Удалить тип номера «"
                                + roomType.getName()
                                + "»?\n\n"
                                + "Если он используется в истории заказов, "
                                + "удаление должно быть запрещено."
                )
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Удалить", (dialog, which) ->
                        deleteRoomType(roomType))
                .show();
    }

    private void deleteRoomType(RoomType roomType) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                runOnUiThread(() -> Toast.makeText(
                        this,
                        "Для безопасного удаления подключите проверку истории заказов в AdminRoomTypesViewModel.",
                        Toast.LENGTH_LONG
                ).show());
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(
                        this,
                        "Ошибка удаления: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show());
            }
        });
    }

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density + 0.5f);
    }
}
