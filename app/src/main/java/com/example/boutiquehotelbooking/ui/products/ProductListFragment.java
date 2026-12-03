
package com.example.boutiquehotelbooking.ui.products;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.boutiquehotelbooking.R;
import com.example.boutiquehotelbooking.data.database.AppDatabase;
import com.example.boutiquehotelbooking.data.database.entity.Order;
import com.example.boutiquehotelbooking.data.database.entity.Product;
import com.example.boutiquehotelbooking.data.database.entity.RoomType;
import com.example.boutiquehotelbooking.ui.admin.AdminProductActivity;
import com.example.boutiquehotelbooking.ui.cart.CartViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProductListFragment extends Fragment {

    private static final String TAG = "BOOKING_DEBUG";

    private ProductListViewModel viewModel;
    private CartViewModel cartViewModel;
    private ProductAdapter adapter;

    private long checkInMillis = -1L;
    private long checkOutMillis = -1L;

    private String userRole;
    private int userId = -1;

    private String currentCity = "Все города";

    private static final String[] CITIES = {
            "Все города",
            "Минск",
            "Витебск",
            "Гродно",
            "Брест",
            "Гомель",
            "Могилёв"
    };    private String searchQuery = "";

    private final List<Product> allProducts = new ArrayList<>();
    private final List<Product> sourceProducts = new ArrayList<>();

    private ChipGroup chipGroup;
    private View emptyProductsLayout;
    private TextView emptyProductsView;

    private final ExecutorService availabilityExecutor =
            Executors.newSingleThreadExecutor();

    private final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    private int availabilityRequestId = 0;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(
                R.layout.fragment_product_list,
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

        Bundle args = getArguments();

        if (args != null) {
            userId = args.getInt("user_id", -1);
            userRole = args.getString("user_role");
        }

        Log.d(TAG, "Каталог открыт. userId=" + userId
                + ", userRole=" + userRole);

        viewModel = new ViewModelProvider(this)
                .get(ProductListViewModel.class);

        cartViewModel = new ViewModelProvider(this)
                .get(CartViewModel.class);

        RecyclerView recyclerView =
                view.findViewById(R.id.rv_products);

        emptyProductsLayout =
                view.findViewById(R.id.layout_empty_products);

        emptyProductsView =
                view.findViewById(R.id.tv_empty_products);

        if (recyclerView == null) {
            Log.e(TAG, "RecyclerView rv_products не найден");
            return;
        }

        recyclerView.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

                adapter = new ProductAdapter(

                // Нажатие на карточку отеля — открыть подробности.
                (product, imageView) -> openHotelDetails(product),

                // Добавление и удаление из избранного.
                (product, position) -> {
                    if (userId <= 0) {
                        Toast.makeText(
                                requireContext(),
                                "Войдите в аккаунт, чтобы сохранять избранное",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    int productId = product.getId();

                    boolean newFavoriteState =
                            !adapter.isFavorite(productId);

                    adapter.setFavoriteState(
                            productId,
                            newFavoriteState
                    );

                    if (newFavoriteState) {
                        viewModel.addToFavorites(userId, productId);

                        Toast.makeText(
                                requireContext(),
                                "Добавлено в избранное",
                                Toast.LENGTH_SHORT
                        ).show();
                    } else {
                        viewModel.removeFromFavorites(userId, productId);

                        Toast.makeText(
                                requireContext(),
                                "Удалено из избранного",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                },

                // Кнопка «Выбрать даты» — открыть экран бронирования,
                product -> openHotelDetails(product)
        );

        adapter.setCurrentUserId(userId);
        recyclerView.setAdapter(adapter);

        setupCityChips(view);
        setupSearch(view);
        setupAddProductButton(view);
        setupDateSelection(view);

        viewModel.getAllProducts().observe(
                getViewLifecycleOwner(),
                products -> {
                    allProducts.clear();

                    if (products != null) {
                        allProducts.addAll(products);
                    }

                    sourceProducts.clear();
                    sourceProducts.addAll(allProducts);

                    applyFilters();
                }
        );

        // Загрузка избранного пользователя.
        if (userId > 0) {
            viewModel.getFavoriteProductIds(userId).observe(
                    getViewLifecycleOwner(),
                    favoriteIds -> {
                        if (adapter == null) {
                            return;
                        }

                        adapter.updateFavoriteStates(
                                favoriteIds != null
                                        ? new ArrayList<>(favoriteIds)
                                        : new ArrayList<>()
                        );
                    }
            );
        } else {
            adapter.updateFavoriteStates(new ArrayList<>());
        }
    }

    /**
     * Выбор дат заезда и выезда.
     */
    private void setupDateSelection(View view) {
        View datesButton = view.findViewById(R.id.btn_select_dates);

        if (datesButton == null) {
            Log.e(TAG, "Кнопка btn_select_dates не найдена");
            return;
        }

        datesButton.setOnClickListener(v -> {
            if (!isAdded()) {
                return;
            }

            Calendar today = Calendar.getInstance();

            Calendar defaultCheckIn = Calendar.getInstance();
            defaultCheckIn.add(Calendar.DAY_OF_MONTH, 1);

            Calendar defaultCheckOut =
                    (Calendar) defaultCheckIn.clone();
            defaultCheckOut.add(Calendar.DAY_OF_MONTH, 1);

            Calendar initialCheckIn = Calendar.getInstance();

            if (checkInMillis > 0) {
                initialCheckIn.setTimeInMillis(checkInMillis);
            } else {
                initialCheckIn = defaultCheckIn;
            }

            DatePickerDialog checkInDialog =
                    new DatePickerDialog(
                            requireContext(),
                            (datePicker, year, month, day) -> {
                                Calendar selectedCheckIn =
                                        Calendar.getInstance();

                                selectedCheckIn.set(
                                        year, month, day, 0, 0, 0
                                );
                                selectedCheckIn.set(
                                        Calendar.MILLISECOND, 0
                                );

                                checkInMillis =
                                        selectedCheckIn.getTimeInMillis();

                                Calendar nextDay =
                                        (Calendar) selectedCheckIn.clone();
                                nextDay.add(Calendar.DAY_OF_MONTH, 1);

                                Calendar initialCheckOut =
                                        Calendar.getInstance();

                                if (checkOutMillis > checkInMillis) {
                                    initialCheckOut.setTimeInMillis(
                                            checkOutMillis
                                    );
                                } else {
                                    initialCheckOut.setTimeInMillis(
                                            nextDay.getTimeInMillis()
                                    );
                                }

                                DatePickerDialog checkOutDialog =
                                        new DatePickerDialog(
                                                requireContext(),
                                                (picker, outYear,
                                                 outMonth, outDay) -> {
                                                    Calendar selectedCheckOut =
                                                            Calendar.getInstance();

                                                    selectedCheckOut.set(
                                                            outYear,
                                                            outMonth,
                                                            outDay,
                                                            0,
                                                            0,
                                                            0
                                                    );
                                                    selectedCheckOut.set(
                                                            Calendar.MILLISECOND,
                                                            0
                                                    );

                                                    checkOutMillis =
                                                            selectedCheckOut
                                                                    .getTimeInMillis();

                                                    updateDateButton(datesButton);
                                                },
                                                initialCheckOut.get(
                                                        Calendar.YEAR
                                                ),
                                                initialCheckOut.get(
                                                        Calendar.MONTH
                                                ),
                                                initialCheckOut.get(
                                                        Calendar.DAY_OF_MONTH
                                                )
                                        );

                                checkOutDialog.getDatePicker().setMinDate(
                                        nextDay.getTimeInMillis()
                                );

                                checkOutDialog.setTitle(
                                        "Выберите дату выезда"
                                );
                                checkOutDialog.show();
                            },
                            initialCheckIn.get(Calendar.YEAR),
                            initialCheckIn.get(Calendar.MONTH),
                            initialCheckIn.get(Calendar.DAY_OF_MONTH)
                    );

            checkInDialog.getDatePicker().setMinDate(
                    today.getTimeInMillis()
            );

            checkInDialog.setTitle("Выберите дату заезда");
            checkInDialog.show();
        });
    }

    /**
     * Показывает выбранный период на кнопке и обновляет каталог.
     */
    private void updateDateButton(View datesButton) {
        if (checkInMillis <= 0 || checkOutMillis <= checkInMillis) {
            return;
        }

        SimpleDateFormat formatter = new SimpleDateFormat(
                "dd.MM.yyyy",
                Locale.getDefault()
        );

        String checkIn = formatter.format(new Date(checkInMillis));
        String checkOut = formatter.format(new Date(checkOutMillis));

        if (datesButton instanceof
                com.google.android.material.button.MaterialButton) {
            ((com.google.android.material.button.MaterialButton) datesButton)
                    .setText(checkIn + " — " + checkOut);
        }

        // Пересчитываем доступность после выбора дат.
        applyFilters();
    }

    /*
     * Настройка поиска и кнопки очистки.
     */
    private void setupSearch(View view) {
        EditText searchInput =
                view.findViewById(R.id.et_product_search);

        ImageButton clearButton =
                view.findViewById(R.id.btn_clear_search);

        if (searchInput == null || clearButton == null) {
            Log.e(TAG, "Элементы поиска не найдены");
            return;
        }

        clearButton.setVisibility(
                searchInput.getText().length() > 0
                        ? View.VISIBLE
                        : View.GONE
        );

        clearButton.setOnClickListener(v -> {
            searchInput.setText("");
            searchInput.requestFocus();
        });

        searchInput.addTextChangedListener(new TextWatcher() {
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
                searchQuery = s == null
                        ? ""
                        : s.toString().trim();

                clearButton.setVisibility(
                        searchQuery.isEmpty()
                                ? View.GONE
                                : View.VISIBLE
                );

                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    /**
     * Создание начальной категории «Все».
     */
    /**
     * Создаёт фильтры городов.
     */
    private void setupCityChips(View view) {
        chipGroup = view.findViewById(R.id.chip_group_categories);

        if (chipGroup == null) {
            Log.e(TAG, "Группа фильтров городов не найдена");
            return;
        }

        chipGroup.removeAllViews();

        for (String city : CITIES) {
            Chip chip = createCategoryChip(city);

            chip.setChecked(city.equals(currentCity));
            chip.setOnClickListener(v -> selectCity(city));

            chipGroup.addView(chip);
        }
    }

    /**
     * Применяет выбранный город.
     */
    private void selectCity(String city) {
        currentCity = city;

        sourceProducts.clear();
        sourceProducts.addAll(allProducts);

        if (chipGroup != null) {
            for (int i = 0; i < chipGroup.getChildCount(); i++) {
                View child = chipGroup.getChildAt(i);

                if (child instanceof Chip) {
                    Chip chip = (Chip) child;
                    chip.setChecked(city.equals(chip.getText().toString()));
                }
            }
        }

        applyFilters();
    }
    /**
     * Внешний вид категории.
     */
    private Chip createCategoryChip(String title) {
        Chip chip = new Chip(requireContext());

        chip.setText(title);
        chip.setCheckable(true);
        chip.setClickable(true);
        chip.setEnsureMinTouchTargetSize(false);

        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        chip.setChipMinHeight(dp(36));
        chip.setChipCornerRadius(dp(12));
        chip.setChipStrokeWidth(dp(1));

        chip.setChipStrokeColor(
                ColorStateList.valueOf(
                        ContextCompat.getColor(
                                requireContext(),
                                R.color.border_light
                        )
                )
        );

        chip.setChipBackgroundColor(
                new ColorStateList(
                        new int[][]{
                                new int[]{android.R.attr.state_checked},
                                new int[]{}
                        },
                        new int[]{
                                ContextCompat.getColor(
                                        requireContext(),
                                        R.color.primary
                                ),
                                ContextCompat.getColor(
                                        requireContext(),
                                        R.color.surface
                                )
                        }
                )
        );

        chip.setTextColor(
                new ColorStateList(
                        new int[][]{
                                new int[]{android.R.attr.state_checked},
                                new int[]{}
                        },
                        new int[]{
                                ContextCompat.getColor(
                                        requireContext(),
                                        android.R.color.white
                                ),
                                ContextCompat.getColor(
                                        requireContext(),
                                        R.color.text_primary
                                )
                        }
                )
        );

        chip.setRippleColor(
                ColorStateList.valueOf(
                        ContextCompat.getColor(
                                requireContext(),
                                R.color.primary_light
                        )
                )
        );

        return chip;
    }

    private int dp(float value) {
        return (int) (
                value * getResources().getDisplayMetrics().density + 0.5f
        );
    }

    /**
     * Выбор категории.
     */

    /**
     * Проверяет, относится ли отель к выбранному городу.
     * Город ищется в названии и описании.
     */
    private boolean matchesCity(Product product, String city) {
        if (product == null) {
            return false;
        }

        if ("Все города".equals(city)) {
            return true;
        }

        String name = product.getName() == null
                ? ""
                : product.getName().toLowerCase(Locale.ROOT);

        String description = product.getDescription() == null
                ? ""
                : product.getDescription().toLowerCase(Locale.ROOT);

        String text = name + " " + description;

        switch (city) {
            case "Минск":
                return text.contains("минск");

            case "Витебск":
                return text.contains("витебск");

            case "Гродно":
                return text.contains("гродно")
                        || text.contains("гроднен");

            case "Брест":
                return text.contains("брест");

            case "Гомель":
                return text.contains("гомел");

            case "Могилёв":
                return text.contains("могил")
                        || text.contains("могилев");

            default:
                return false;
        }
    }
    /**
     * Фильтрация по поисковому запросу и свободным номерам.
     *
     * Если даты ещё не выбраны, отображаются все отели,
     * подходящие под поисковый запрос и категорию.
     */
    private void applyFilters() {
        if (adapter == null || getView() == null) {
            return;
        }

        final int requestId = ++availabilityRequestId;
        final String query = searchQuery.toLowerCase(Locale.ROOT);
        final List<Product> candidates =
                new ArrayList<>(sourceProducts);

        // Без выбранного периода фильтруем только по названию и категории.
        if (checkInMillis <= 0 || checkOutMillis <= checkInMillis) {
            displayFilteredProducts(
                    candidates,
                    query,
                    null,
                    false
            );
            return;
        }

        final String checkInDate = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
        ).format(new Date(checkInMillis));

        final String checkOutDate = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
        ).format(new Date(checkOutMillis));

        final AppDatabase database =
                AppDatabase.getInstance(requireContext());

        availabilityExecutor.execute(() -> {
            try {
                // Получаем бронирования, пересекающиеся с выбранным периодом.
                List<Order> overlappingBookings =
                        database.orderDao().getOverlappingBookings(
                                checkInDate,
                                checkOutDate
                        );

                // Получаем все типы номеров и их общее количество.
                List<RoomType> roomTypes =
                        database.roomTypeDao().getAllRoomTypesSync();

                Map<Integer, Integer> occupiedCounts = new HashMap<>();

                for (Order order : overlappingBookings) {
                    countBookedRoomTypes(
                            order.getProductsJson(),
                            roomTypes,
                            occupiedCounts
                    );
                }

                // Собираем отели, у которых остался хотя бы один свободный номер.
                Set<Integer> availableProductIds = new HashSet<>();

                for (RoomType roomType : roomTypes) {
                    int occupied = occupiedCounts.getOrDefault(
                            roomType.getId(),
                            0
                    );

                    int freeRooms = roomType.getQuantity() - occupied;

                    if (freeRooms > 0) {
                        availableProductIds.add(roomType.getProductId());
                    }
                }

                mainHandler.post(() -> {
                    if (!isAdded()
                            || getView() == null
                            || requestId != availabilityRequestId) {
                        return;
                    }

                    displayFilteredProducts(
                            candidates,
                            query,
                            availableProductIds,
                            true
                    );
                });

            } catch (Exception e) {
                Log.e(TAG, "Ошибка проверки свободных номеров", e);

                mainHandler.post(() -> {
                    if (!isAdded()
                            || getView() == null
                            || requestId != availabilityRequestId) {
                        return;
                    }

                    Toast.makeText(
                            requireContext(),
                            "Не удалось проверить доступность отелей",
                            Toast.LENGTH_SHORT
                    ).show();
                });
            }
        });
    }

    /**
     * Подсчитывает занятые типы номеров по сохранённым бронированиям.
     */
    private void countBookedRoomTypes(
            String productsJson,
            List<RoomType> roomTypes,
            Map<Integer, Integer> occupiedCounts
    ) {
        if (productsJson == null || productsJson.trim().isEmpty()) {
            return;
        }

        try {
            Object parsed = new JSONTokener(productsJson).nextValue();

            if (parsed instanceof JSONObject) {
                countBookingItem(
                        (JSONObject) parsed,
                        roomTypes,
                        occupiedCounts
                );
            } else if (parsed instanceof JSONArray) {
                JSONArray items = (JSONArray) parsed;

                for (int i = 0; i < items.length(); i++) {
                    Object item = items.opt(i);

                    if (item instanceof JSONObject) {
                        countBookingItem(
                                (JSONObject) item,
                                roomTypes,
                                occupiedCounts
                        );
                    }
                }
            }

        } catch (JSONException e) {
            Log.e(TAG, "Не удалось прочитать состав бронирования", e);
        }
    }

    /**
     * Учитывает один элемент бронирования.
     */
    private void countBookingItem(
            JSONObject item,
            List<RoomType> roomTypes,
            Map<Integer, Integer> occupiedCounts
    ) {
        int productId = item.optInt("productId", -1);
        int roomTypeId = item.optInt("roomTypeId", -1);

        if (productId <= 0) {
            return;
        }

        if (roomTypeId > 0) {
            for (RoomType roomType : roomTypes) {
                if (roomType.getProductId() == productId
                        && roomType.getId() == roomTypeId) {

                    int currentCount = occupiedCounts.getOrDefault(
                            roomTypeId,
                            0
                    );

                    occupiedCounts.put(roomTypeId, currentCount + 1);
                    return;
                }
            }
        } else {
            /*
             * Старое бронирование без roomTypeId.
             * Чтобы не показать отель ошибочно как доступный,
             * считаем по одному занятому номеру каждого его типа.
             */
            for (RoomType roomType : roomTypes) {
                if (roomType.getProductId() == productId) {
                    int id = roomType.getId();

                    int currentCount = occupiedCounts.getOrDefault(
                            id,
                            0
                    );

                    occupiedCounts.put(id, currentCount + 1);
                }
            }
        }
    }

    /**
     * Применяет поисковый запрос, фильтр города
     * и, при необходимости, доступность номеров.
     */
    private void displayFilteredProducts(
            List<Product> candidates,
            String query,
            Set<Integer> availableProductIds,
            boolean filterAvailability
    ) {
        if (adapter == null || getView() == null) {
            return;
        }

        List<Product> filtered = new ArrayList<>();

        for (Product product : candidates) {
            String name = product.getName() == null
                    ? ""
                    : product.getName().toLowerCase(Locale.ROOT);

            String description = product.getDescription() == null
                    ? ""
                    : product.getDescription().toLowerCase(Locale.ROOT);

            boolean matchesQuery = query.isEmpty()
                    || name.contains(query)
                    || description.contains(query);

            boolean matchesSelectedCity =
                    matchesCity(product, currentCity);

            boolean hasAvailableRooms = !filterAvailability
                    || (availableProductIds != null
                    && availableProductIds.contains(product.getId()));

            if (matchesQuery
                    && matchesSelectedCity
                    && hasAvailableRooms) {
                filtered.add(product);
            }
        }

        adapter.setProducts(filtered);

        // Счётчик отелей.
        TextView productsCountView =
                getView().findViewById(R.id.tv_products_count);

        if (productsCountView != null) {
            int count = filtered.size();

            if (count == 1) {
                productsCountView.setText("1 отель");
            } else if (count % 10 >= 2
                    && count % 10 <= 4
                    && !(count % 100 >= 12 && count % 100 <= 14)) {
                productsCountView.setText(count + " отеля");
            } else {
                productsCountView.setText(count + " отелей");
            }
        }

        // Пустое состояние каталога.
        boolean isEmpty = filtered.isEmpty();

        if (emptyProductsLayout != null) {
            emptyProductsLayout.setVisibility(
                    isEmpty ? View.VISIBLE : View.GONE
            );
        }

        if (emptyProductsView != null && isEmpty) {
            if (filterAvailability) {
                if (!query.isEmpty()) {
                    emptyProductsView.setText(
                            "На выбранные даты нет доступных отелей "
                                    + "по вашему запросу. Попробуйте изменить "
                                    + "даты или поисковый запрос."
                    );
                } else {
                    emptyProductsView.setText(
                            "На выбранные даты нет доступных отелей. "
                                    + "Попробуйте изменить даты."
                    );
                }
            } else if (!query.isEmpty()) {
                emptyProductsView.setText(
                        "Ничего не найдено. Попробуйте изменить запрос "
                                + "или выбрать другой город."
                );
            } else {
                emptyProductsView.setText(
                        "В городе «" + currentCity
                                + "» пока нет подходящих бутик-отелей."
                );
            }
        }
    }

    /**
     * Кнопка добавления гостиницы для администратора.
     */
    private void setupAddProductButton(View view) {
        FloatingActionButton fab =
                view.findViewById(R.id.fab_add_product);

        if (fab == null) {
            return;
        }

        if ("ADMIN".equals(userRole)) {
            fab.setVisibility(View.VISIBLE);

            fab.setOnClickListener(v -> {
                Intent intent = new Intent(
                        requireContext(),
                        AdminProductActivity.class
                );

                intent.putExtra("user_id", userId);
                intent.putExtra("user_role", userRole);

                startActivity(intent);
            });
        } else {
            fab.setVisibility(View.GONE);
        }
    }


    private void openHotelDetails(Product product) {
        if (product == null || !isAdded()) {
            return;
        }

        Intent intent = new Intent(
                requireContext(),
                ProductDetailActivity.class
        );

        intent.putExtra("product_id", product.getId());
        intent.putExtra("user_id", userId);
        intent.putExtra("user_role", userRole);

        // Передаём даты в формате yyyy-MM-dd,
        if (checkInMillis > 0 && checkOutMillis > checkInMillis) {
            SimpleDateFormat formatter =
                    new SimpleDateFormat("yyyy-MM-dd", Locale.US);

            intent.putExtra(
                    "check_in_date",
                    formatter.format(new Date(checkInMillis))
            );

            intent.putExtra(
                    "check_out_date",
                    formatter.format(new Date(checkOutMillis))
            );
        }

        startActivity(intent);
    }

    @Override
    public void onDestroyView() {
        availabilityRequestId++;

        chipGroup = null;
        emptyProductsLayout = null;
        emptyProductsView = null;
        adapter = null;

        super.onDestroyView();
    }

    @Override
    public void onDestroy() {
        availabilityExecutor.shutdownNow();
        mainHandler.removeCallbacksAndMessages(null);

        super.onDestroy();
    }
}
