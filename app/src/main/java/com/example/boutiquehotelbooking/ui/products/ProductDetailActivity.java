
package com.example.boutiquehotelbooking.ui.products;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.util.Pair;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.boutiquehotelbooking.R;
import com.example.boutiquehotelbooking.data.database.AppDatabase;
import com.example.boutiquehotelbooking.data.database.entity.Order;
import com.example.boutiquehotelbooking.data.database.entity.Product;
import com.example.boutiquehotelbooking.data.database.entity.RoomType;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointForward;
import com.google.android.material.datepicker.MaterialDatePicker;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ProductDetailActivity extends AppCompatActivity {

    private static final String TAG = "ProductDetailActivity";
    private static final String DATE_PATTERN = "yyyy-MM-dd";
    private static final String DATE_PICKER_TAG = "booking_date_range";

    private ImageView ivDetailImage;

    private TextView tvDetailName;
    private TextView tvDetailCategory;
    private TextView tvDetailDescription;
    private TextView tvDetailPrice;
    private TextView tvDetailQuantity;

    private TextView tvRoomAvailabilityStatus;
    private TextView tvCheckInDate;
    private TextView tvCheckOutDate;
    private TextView tvNightsCount;
    private TextView tvTotalPrice;
    private TextView tvGuestCount;

    private MaterialButton btnCheckIn;
    private MaterialButton btnCheckOut;
    private MaterialButton btnConfirmBooking;
    private MaterialButton btnGuestMinus;
    private MaterialButton btnGuestPlus;

    private Spinner spinnerRoomType;

    private AppDatabase database;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat(DATE_PATTERN, Locale.US);

    private Product product;

    private List<RoomType> roomTypes = new ArrayList<>();
    private RoomType selectedRoomType;

    private int productId = -1;
    private int userId = -1;

    private String userRole = "";

    private Calendar checkInCalendar;
    private Calendar checkOutCalendar;

    private int guests = 2;
    private int nights = 1;

    private double totalAmount = 0.0;

    private int availableRooms = -1;
    private boolean availabilityChecked = false;

    private int availabilityRequestId = 0;
    private boolean isLoading = false;
    private boolean suppressRoomSelection = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        database = AppDatabase.getInstance(getApplicationContext());

        dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));

        productId = getIntent().getIntExtra("product_id", -1);
        userId = getIntent().getIntExtra("user_id", -1);

        userRole = getIntent().getStringExtra("user_role");

        if (userRole == null) {
            userRole = "";
        }

        bindViews();
        initializeDates();
        configureToolbar();
        configureListeners();

        updateDateLabels();
        updateGuestCount();
        setBookingEnabled(false);

        if (productId <= 0) {
            Toast.makeText(
                    this,
                    "Не удалось определить отель",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        loadProduct();
    }

    private void bindViews() {
        ivDetailImage = findViewById(R.id.iv_detail_image);

        tvDetailName = findViewById(R.id.tv_detail_name);
        tvDetailCategory = findViewById(R.id.tv_detail_category);
        tvDetailDescription = findViewById(R.id.tv_detail_description);
        tvDetailPrice = findViewById(R.id.tv_detail_price);
        tvDetailQuantity = findViewById(R.id.tv_detail_quantity);

        tvRoomAvailabilityStatus =
                findViewById(R.id.tv_room_availability_status);

        tvCheckInDate = findViewById(R.id.tv_check_in_date);
        tvCheckOutDate = findViewById(R.id.tv_check_out_date);
        tvNightsCount = findViewById(R.id.tv_nights_count);
        tvTotalPrice = findViewById(R.id.tv_total_price);
        tvGuestCount = findViewById(R.id.tv_guest_count);

        btnCheckIn = findViewById(R.id.btn_check_in);
        btnCheckOut = findViewById(R.id.btn_check_out);

        btnConfirmBooking =
                findViewById(R.id.btn_confirm_booking);

        btnGuestMinus = findViewById(R.id.btn_guest_minus);
        btnGuestPlus = findViewById(R.id.btn_guest_plus);

        spinnerRoomType = findViewById(R.id.spinner_room_type);
    }

    private void configureToolbar() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Информация об отеле");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void initializeDates() {
        Calendar today = todayUtc();

        checkInCalendar = (Calendar) today.clone();

        checkOutCalendar = (Calendar) today.clone();
        checkOutCalendar.add(Calendar.DAY_OF_MONTH, 1);

        String initialCheckIn =
                getIntent().getStringExtra("check_in_date");

        String initialCheckOut =
                getIntent().getStringExtra("check_out_date");

        if (initialCheckIn != null) {
            Calendar parsed = parseDate(initialCheckIn);

            if (parsed != null && !parsed.before(today)) {
                checkInCalendar = parsed;
            }
        }

        if (initialCheckOut != null) {
            Calendar parsed = parseDate(initialCheckOut);

            if (parsed != null && parsed.after(checkInCalendar)) {
                checkOutCalendar = parsed;
            }
        }

        if (!checkOutCalendar.after(checkInCalendar)) {
            checkOutCalendar = (Calendar) checkInCalendar.clone();
            checkOutCalendar.add(Calendar.DAY_OF_MONTH, 1);
        }
    }

    private void configureListeners() {
        if (btnCheckIn != null) {
            btnCheckIn.setOnClickListener(
                    v -> showDateRangePicker()
            );
        }

        if (btnCheckOut != null) {
            btnCheckOut.setOnClickListener(
                    v -> showDateRangePicker()
            );
        }

        if (tvCheckInDate != null) {
            tvCheckInDate.setOnClickListener(
                    v -> showDateRangePicker()
            );
        }

        if (tvCheckOutDate != null) {
            tvCheckOutDate.setOnClickListener(
                    v -> showDateRangePicker()
            );
        }

        if (btnConfirmBooking != null) {
            btnConfirmBooking.setOnClickListener(
                    v -> createBooking()
            );
        }

        if (btnGuestMinus != null) {
            btnGuestMinus.setOnClickListener(v -> {
                if (guests > 1) {
                    guests--;
                    updateGuestCount();
                    updateBookingSummary();
                }
            });
        }

        if (btnGuestPlus != null) {
            btnGuestPlus.setOnClickListener(v -> {
                int capacity = selectedRoomType != null
                        ? selectedRoomType.getCapacity()
                        : Integer.MAX_VALUE;

                if (guests < capacity) {
                    guests++;
                    updateGuestCount();
                    updateBookingSummary();
                } else {
                    Toast.makeText(
                            this,
                            "Достигнута вместимость выбранного номера",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        }

        if (spinnerRoomType != null) {
            spinnerRoomType.setOnItemSelectedListener(
                    new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(
                                AdapterView<?> parent,
                                View view,
                                int position,
                                long id
                        ) {
                            if (suppressRoomSelection) {
                                return;
                            }

                            if (position >= 0
                                    && position < roomTypes.size()) {

                                selectedRoomType =
                                        roomTypes.get(position);

                                if (guests > selectedRoomType.getCapacity()) {
                                    guests =
                                            selectedRoomType.getCapacity();
                                }

                                if (guests < 1) {
                                    guests = 1;
                                }

                                updateGuestCount();
                                updateBookingSummary();
                            }
                        }

                        @Override
                        public void onNothingSelected(
                                AdapterView<?> parent
                        ) {
                            selectedRoomType = null;
                            updateBookingSummary();
                        }
                    }
            );
        }
    }

    private void showDateRangePicker() {
        if (isFinishing() || isDestroyed()) {
            return;
        }

        Calendar today = todayUtc();

        CalendarConstraints constraints =
                new CalendarConstraints.Builder()
                        .setStart(today.getTimeInMillis())
                        .setValidator(
                                DateValidatorPointForward.from(
                                        today.getTimeInMillis()
                                )
                        )
                        .build();

        MaterialDatePicker<Pair<Long, Long>> picker =
                MaterialDatePicker.Builder.dateRangePicker()
                        .setTitleText("Выберите даты проживания")
                        .setCalendarConstraints(constraints)
                        .setSelection(
                                Pair.create(
                                        checkInCalendar.getTimeInMillis(),
                                        checkOutCalendar.getTimeInMillis()
                                )
                        )
                        .setPositiveButtonText("Применить")
                        .setNegativeButtonText("Отмена")
                        .build();

        picker.addOnPositiveButtonClickListener(selection -> {
            if (selection == null
                    || selection.first == null
                    || selection.second == null) {

                Toast.makeText(
                        this,
                        "Выберите дату заезда и дату выезда",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            Calendar selectedCheckIn =
                    calendarFromUtcMillis(selection.first);

            Calendar selectedCheckOut =
                    calendarFromUtcMillis(selection.second);

            if (selectedCheckIn.before(todayUtc())) {
                Toast.makeText(
                        this,
                        "Дата заезда не может быть в прошлом",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            if (!selectedCheckOut.after(selectedCheckIn)) {
                Toast.makeText(
                        this,
                        "Дата выезда должна быть позже даты заезда",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            checkInCalendar = selectedCheckIn;
            checkOutCalendar = selectedCheckOut;

            updateDateLabels();
            updateBookingSummary();
        });

        picker.show(
                getSupportFragmentManager(),
                DATE_PICKER_TAG
        );
    }

    private Calendar todayUtc() {
        Calendar calendar = Calendar.getInstance(
                TimeZone.getTimeZone("UTC"),
                Locale.US
        );

        normalizeDate(calendar);
        return calendar;
    }

    private Calendar calendarFromUtcMillis(long millis) {
        Calendar calendar = Calendar.getInstance(
                TimeZone.getTimeZone("UTC"),
                Locale.US
        );

        calendar.setTimeInMillis(millis);
        normalizeDate(calendar);

        return calendar;
    }

    private void loadProduct() {
        setBookingEnabled(false);

        executor.execute(() -> {
            try {
                Product loadedProduct =
                        database.productDao()
                                .getProductByIdSync(productId);

                List<RoomType> loadedRoomTypes =
                        database.roomTypeDao()
                                .getRoomTypesByProductSync(productId);

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    product = loadedProduct;

                    roomTypes = loadedRoomTypes != null
                            ? loadedRoomTypes
                            : new ArrayList<>();

                    if (product == null) {
                        Toast.makeText(
                                this,
                                "Отель не найден",
                                Toast.LENGTH_LONG
                        ).show();

                        finish();
                        return;
                    }

                    displayProduct();
                    configureRoomTypes();
                    updateDateLabels();
                    updateBookingSummary();
                });

            } catch (Exception e) {
                Log.e(TAG, "Ошибка загрузки отеля", e);

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    Toast.makeText(
                            this,
                            "Не удалось загрузить информацию об отеле",
                            Toast.LENGTH_LONG
                    ).show();

                    finish();
                });
            }
        });
    }


    private void setBookingEnabled(boolean enabled) {
        if (btnConfirmBooking != null) {
            btnConfirmBooking.setEnabled(enabled);
            btnConfirmBooking.setAlpha(enabled ? 1.0f : 0.5f);
        }
    }

    private void displayProduct() {
        if (product == null) {
            return;
        }

        if (tvDetailName != null) {
            tvDetailName.setText(product.getName());
        }

        if (tvDetailCategory != null) {
            tvDetailCategory.setText(product.getCategory());
        }

        if (tvDetailDescription != null) {
            String description = product.getDescription();

            tvDetailDescription.setText(
                    description == null || description.trim().isEmpty()
                            ? "Описание отсутствует"
                            : description
            );
        }

        if (tvDetailPrice != null) {
            tvDetailPrice.setText(
                    String.format(
                            Locale.getDefault(),
                            "От %.2f BYN за ночь",
                            product.getPrice()
                    )
            );
        }

        if (tvDetailQuantity != null) {
            tvDetailQuantity.setText(
                    "Всего номеров в отеле: "
                            + Math.max(0, product.getQuantity())
            );
        }

        if (ivDetailImage != null) {
            loadProductImage(
                    ivDetailImage,
                    product.getImageUrl()
            );
        }
    }

    private void configureRoomTypes() {
        if (spinnerRoomType == null) {
            return;
        }

        List<String> roomNames = new ArrayList<>();

        for (RoomType roomType : roomTypes) {
            roomNames.add(
                    roomType.getName()
                            + " — "
                            + String.format(
                            Locale.getDefault(),
                            "%.2f BYN/ночь",
                            roomType.getPricePerNight()
                    )
                            + " · до "
                            + roomType.getCapacity()
                            + " гостей"
            );
        }

        if (roomNames.isEmpty()) {
            roomNames.add("Нет доступных типов номеров");
            selectedRoomType = null;
        } else {
            selectedRoomType = roomTypes.get(0);

            guests = Math.min(
                    guests,
                    Math.max(1, selectedRoomType.getCapacity())
            );
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                roomNames
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        suppressRoomSelection = true;
        spinnerRoomType.setAdapter(adapter);
        spinnerRoomType.setEnabled(!roomTypes.isEmpty());
        spinnerRoomType.setSelection(0);
        suppressRoomSelection = false;
    }

    private void updateDateLabels() {
        String checkIn =
                dateFormat.format(checkInCalendar.getTime());

        String checkOut =
                dateFormat.format(checkOutCalendar.getTime());

        if (tvCheckInDate != null) {
            tvCheckInDate.setText(checkIn);
        }

        if (tvCheckOutDate != null) {
            tvCheckOutDate.setText(checkOut);
        }

        if (btnCheckIn != null) {
            btnCheckIn.setText("Заезд: " + checkIn);
        }

        if (btnCheckOut != null) {
            btnCheckOut.setText("Выезд: " + checkOut);
        }
    }

    private void updateGuestCount() {
        if (tvGuestCount != null) {
            tvGuestCount.setText(String.valueOf(guests));
        }

        if (btnGuestMinus != null) {
            btnGuestMinus.setEnabled(
                    guests > 1 && !isLoading
            );
        }

        if (btnGuestPlus != null) {
            int capacity = selectedRoomType != null
                    ? selectedRoomType.getCapacity()
                    : Integer.MAX_VALUE;

            btnGuestPlus.setEnabled(
                    guests < capacity && !isLoading
            );
        }
    }

    private void updateBookingSummary() {
        nights = calculateNights();

        if (tvNightsCount != null) {
            tvNightsCount.setText(formatNights(nights));
        }

        if (selectedRoomType == null) {
            totalAmount = 0.0;

            if (tvTotalPrice != null) {
                tvTotalPrice.setText("0.00 BYN");
            }

            if (tvRoomAvailabilityStatus != null) {
                tvRoomAvailabilityStatus.setText(
                        "Выберите тип номера"
                );
            }

            refreshAvailability();
            updateGuestCount();
            updateBookingButtonState();

            return;
        }

        int capacity = selectedRoomType.getCapacity();

        if (capacity > 0 && guests > capacity) {
            guests = capacity;
        }

        if (guests < 1) {
            guests = 1;
        }

        double pricePerNight =
                selectedRoomType.getPricePerNight();

        totalAmount = pricePerNight * nights;

        if (tvDetailPrice != null) {
            tvDetailPrice.setText(
                    String.format(
                            Locale.getDefault(),
                            "%.2f BYN / ночь",
                            pricePerNight
                    )
            );
        }

        if (tvTotalPrice != null) {
            tvTotalPrice.setText(
                    String.format(
                            Locale.getDefault(),
                            "%.2f BYN",
                            totalAmount
                    )
            );
        }

        updateGuestCount();
        refreshAvailability();
    }

    private String formatNights(int count) {
        int lastTwoDigits = count % 100;
        int lastDigit = count % 10;

        String word;

        if (lastTwoDigits >= 11 && lastTwoDigits <= 14) {
            word = "ночей";
        } else if (lastDigit == 1) {
            word = "ночь";
        } else if (lastDigit >= 2 && lastDigit <= 4) {
            word = "ночи";
        } else {
            word = "ночей";
        }

        return count + " " + word;
    }

    private int calculateNights() {
        long difference =
                checkOutCalendar.getTimeInMillis()
                        - checkInCalendar.getTimeInMillis();

        long days = TimeUnit.MILLISECONDS.toDays(difference);

        return (int) Math.max(1, days);
    }

    /**
     * Пересчитывает количество свободных номеров для
     * выбранного типа и интервала проживания.
     */
    private void refreshAvailability() {
        final int requestId = ++availabilityRequestId;

        availabilityChecked = false;
        availableRooms = -1;

        if (tvRoomAvailabilityStatus != null) {
            tvRoomAvailabilityStatus.setText(
                    "Проверяем доступность..."
            );

            tvRoomAvailabilityStatus.setTextColor(
                    getColor(R.color.text_secondary)
            );
        }

        updateBookingButtonState();

        if (selectedRoomType == null) {
            if (tvRoomAvailabilityStatus != null) {
                tvRoomAvailabilityStatus.setText(
                        "Выберите тип номера"
                );
            }

            return;
        }

        final int roomTypeId = selectedRoomType.getId();

        final int totalRooms = Math.max(
                0,
                selectedRoomType.getQuantity()
        );

        final String checkIn =
                dateFormat.format(checkInCalendar.getTime());

        final String checkOut =
                dateFormat.format(checkOutCalendar.getTime());

        executor.execute(() -> {
            try {
                List<Order> orders =
                        database.orderDao().getAllOrdersSync();

                int bookedRooms = countOverlappingBookings(
                        orders,
                        roomTypeId,
                        checkIn,
                        checkOut
                );

                final int freeRooms = Math.max(
                        0,
                        totalRooms - bookedRooms
                );

                runOnUiThread(() -> {
                    if (requestId != availabilityRequestId
                            || isFinishing()
                            || isDestroyed()) {
                        return;
                    }

                    availableRooms = freeRooms;
                    availabilityChecked = true;

                    if (tvRoomAvailabilityStatus != null) {
                        if (freeRooms > 0) {
                            tvRoomAvailabilityStatus.setText(
                                    freeRooms == 1
                                            ? "Свободен 1 номер"
                                            : "Свободных номеров: "
                                            + freeRooms
                            );

                            tvRoomAvailabilityStatus.setTextColor(
                                    getColor(R.color.primary)
                            );
                        } else {
                            tvRoomAvailabilityStatus.setText(
                                    "На выбранные даты свободных номеров нет"
                            );

                            tvRoomAvailabilityStatus.setTextColor(
                                    getColor(R.color.text_secondary)
                            );
                        }
                    }

                    updateBookingButtonState();
                });

            } catch (Exception e) {
                Log.e(
                        TAG,
                        "Ошибка проверки доступности номеров",
                        e
                );

                runOnUiThread(() -> {
                    if (requestId != availabilityRequestId
                            || isFinishing()
                            || isDestroyed()) {
                        return;
                    }

                    availabilityChecked = false;
                    availableRooms = -1;

                    if (tvRoomAvailabilityStatus != null) {
                        tvRoomAvailabilityStatus.setText(
                                "Не удалось проверить доступность. "
                                        + "Повторите попытку."
                        );

                        tvRoomAvailabilityStatus.setTextColor(
                                getColor(R.color.text_secondary)
                        );
                    }

                    updateBookingButtonState();
                });
            }
        });
    }

    private void updateBookingButtonState() {
        boolean datesValid =
                checkInCalendar != null
                        && checkOutCalendar != null
                        && !checkInCalendar.before(todayUtc())
                        && checkOutCalendar.after(checkInCalendar);

        boolean validRoom =
                selectedRoomType != null
                        && selectedRoomType.getQuantity() > 0
                        && guests >= 1
                        && guests <= selectedRoomType.getCapacity();

        boolean enabled =
                !isLoading
                        && userId > 0
                        && product != null
                        && validRoom
                        && datesValid
                        && availabilityChecked
                        && availableRooms > 0;

        setBookingEnabled(enabled);
    }

    private void createBooking() {
        if (isLoading) {
            return;
        }

        if (userId <= 0) {
            Toast.makeText(
                    this,
                    "Войдите в аккаунт, чтобы забронировать номер",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        if (product == null || selectedRoomType == null) {
            Toast.makeText(
                    this,
                    "Выберите тип номера",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (!availabilityChecked) {
            Toast.makeText(
                    this,
                    "Дождитесь проверки доступности номеров",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (availableRooms <= 0) {
            Toast.makeText(
                    this,
                    "На выбранные даты свободных номеров нет",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        if (checkInCalendar.before(todayUtc())) {
            Toast.makeText(
                    this,
                    "Дата заезда не может быть в прошлом",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        if (!checkOutCalendar.after(checkInCalendar)) {
            Toast.makeText(
                    this,
                    "Дата выезда должна быть позже даты заезда",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        if (guests < 1
                || guests > selectedRoomType.getCapacity()) {
            Toast.makeText(
                    this,
                    "Количество гостей превышает вместимость номера",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        nights = calculateNights();

        totalAmount =
                selectedRoomType.getPricePerNight() * nights;

        final String checkIn =
                dateFormat.format(checkInCalendar.getTime());

        final String checkOut =
                dateFormat.format(checkOutCalendar.getTime());

        final int selectedRoomId = selectedRoomType.getId();

        final int selectedRoomQuantity =
                selectedRoomType.getQuantity();

        final int selectedCapacity =
                selectedRoomType.getCapacity();

        final double pricePerNight =
                selectedRoomType.getPricePerNight();

        final int bookingNights = nights;
        final double bookingTotal = totalAmount;
        final int bookingGuests = guests;

        final String hotelName = product.getName();
        final String roomName = selectedRoomType.getName();

        final int bookingProductId = productId;
        final int bookingUserId = userId;

        final String itemsJson;

        try {
            itemsJson = bookingItemsJson(
                    bookingProductId,
                    hotelName,
                    selectedRoomId,
                    roomName,
                    selectedCapacity,
                    bookingGuests,
                    checkIn,
                    checkOut,
                    pricePerNight,
                    bookingNights,
                    bookingTotal
            );

        } catch (Exception e) {
            Log.e(
                    TAG,
                    "Ошибка формирования данных бронирования",
                    e
            );

            Toast.makeText(
                    this,
                    "Не удалось подготовить бронирование",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        isLoading = true;
        setBookingEnabled(false);
        updateGuestCount();

        executor.execute(() -> {
            try {
                boolean created = createBookingAtomically(
                        bookingUserId,
                        selectedRoomId,
                        selectedRoomQuantity,
                        checkIn,
                        checkOut,
                        itemsJson,
                        bookingTotal,
                        bookingNights
                );

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    isLoading = false;
                    updateGuestCount();

                    if (created) {
                        Toast.makeText(
                                this,
                                "Бронирование успешно создано",
                                Toast.LENGTH_LONG
                        ).show();

                        finish();

                    } else {
                        Toast.makeText(
                                this,
                                "На выбранные даты свободных номеров нет",
                                Toast.LENGTH_LONG
                        ).show();

                        refreshAvailability();
                    }
                });

            } catch (Exception e) {
                Log.e(TAG, "Ошибка создания бронирования", e);

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    isLoading = false;
                    updateGuestCount();

                    Toast.makeText(
                            this,
                            "Не удалось создать бронирование",
                            Toast.LENGTH_LONG
                    ).show();

                    refreshAvailability();
                });
            }
        });
    }

    private String bookingItemsJson(
            int hotelId,
            String hotelName,
            int roomTypeId,
            String roomName,
            int capacity,
            int guests,
            String checkIn,
            String checkOut,
            double pricePerNight,
            int bookingNights,
            double bookingTotal
    ) throws Exception {

        JSONArray items = new JSONArray();
        JSONObject booking = new JSONObject();

        booking.put("productId", hotelId);
        booking.put("product_id", hotelId);
        booking.put("hotelName", hotelName);
        booking.put("roomTypeId", roomTypeId);
        booking.put("roomTypeName", roomName);
        booking.put("roomCapacity", capacity);
        booking.put("guests", guests);
        booking.put("checkInDate", checkIn);
        booking.put("checkOutDate", checkOut);
        booking.put("pricePerNight", pricePerNight);
        booking.put("nights", bookingNights);
        booking.put("quantity", 1);
        booking.put("totalPrice", bookingTotal);

        items.put(booking);

        return items.toString();
    }

    /**
     * Проверка пересечений и создание бронирования
     * выполняются внутри одной транзакции Room.
     */
    private boolean createBookingAtomically(
            int bookingUserId,
            int roomTypeId,
            int roomQuantity,
            String checkIn,
            String checkOut,
            String productsJson,
            double bookingTotal,
            int bookingNights
    ) {
        final boolean[] created = {false};

        database.runInTransaction(() -> {
            List<Order> orders =
                    database.orderDao().getAllOrdersSync();

            int bookedRooms = countOverlappingBookings(
                    orders,
                    roomTypeId,
                    checkIn,
                    checkOut
            );

            if (bookedRooms >= roomQuantity) {
                return;
            }

            String createdAt =
                    dateFormat.format(new Date());

            Order order = new Order(
                    bookingUserId,
                    productsJson,
                    bookingTotal,
                    createdAt,
                    "Новый",
                    checkIn,
                    checkOut,
                    bookingNights
            );

            database.orderDao().insert(order);
            created[0] = true;
        });

        return created[0];
    }

    private int countOverlappingBookings(
            @Nullable List<Order> orders,
            int roomTypeId,
            String requestedCheckIn,
            String requestedCheckOut
    ) {
        if (orders == null || orders.isEmpty()) {
            return 0;
        }

        int count = 0;

        for (Order order : orders) {
            if (order == null) {
                continue;
            }

            String status = order.getStatus();

            if (isInactiveBookingStatus(status)) {
                continue;
            }

            try {
                String json = order.getProductsJson();

                if (json == null || json.trim().isEmpty()) {
                    continue;
                }

                JSONArray items = new JSONArray(json);

                for (int i = 0; i < items.length(); i++) {
                    JSONObject item = items.optJSONObject(i);

                    if (item == null) {
                        continue;
                    }

                    int itemRoomTypeId = item.optInt(
                            "roomTypeId",
                            item.optInt("room_type_id", -1)
                    );

                    if (itemRoomTypeId != roomTypeId) {
                        continue;
                    }

                    String bookedCheckIn = item.optString(
                            "checkInDate",
                            item.optString("check_in_date", "")
                    );

                    String bookedCheckOut = item.optString(
                            "checkOutDate",
                            item.optString("check_out_date", "")
                    );

                    if (bookedCheckIn.isEmpty()) {
                        bookedCheckIn = order.getCheckInDate();
                    }

                    if (bookedCheckOut.isEmpty()) {
                        bookedCheckOut = order.getCheckOutDate();
                    }

                    if (bookedCheckIn == null
                            || bookedCheckOut == null
                            || bookedCheckIn.isEmpty()
                            || bookedCheckOut.isEmpty()) {
                        continue;
                    }

                    boolean overlaps =
                            requestedCheckIn.compareTo(bookedCheckOut) < 0
                                    && requestedCheckOut.compareTo(
                                    bookedCheckIn
                            ) > 0;

                    if (overlaps) {
                        count += Math.max(
                                1,
                                item.optInt("quantity", 1)
                        );
                    }
                }

            } catch (Exception e) {
                Log.w(
                        TAG,
                        "Ошибка разбора данных бронирования",
                        e
                );
            }
        }

        return count;
    }

    private boolean isInactiveBookingStatus(
            @Nullable String status
    ) {
        if (status == null) {
            return false;
        }

        String normalized =
                status.trim().toLowerCase(Locale.ROOT);

        return normalized.equals("отменён")
                || normalized.equals("отменен")
                || normalized.equals("отменено")
                || normalized.equals("отменена")
                || normalized.equals("выполнен")
                || normalized.equals("выполнено")
                || normalized.equals("завершён")
                || normalized.equals("завершен")
                || normalized.equals("завершено")
                || normalized.equals("завершена");
    }

    @Nullable
    private Calendar parseDate(String value) {
        try {
            Date parsed = dateFormat.parse(value);

            if (parsed == null) {
                return null;
            }

            Calendar calendar = Calendar.getInstance(
                    TimeZone.getTimeZone("UTC"),
                    Locale.US
            );

            calendar.setTime(parsed);
            normalizeDate(calendar);

            return calendar;

        } catch (Exception e) {
            Log.w(TAG, "Некорректная дата: " + value, e);
            return null;
        }
    }

    private void normalizeDate(Calendar calendar) {
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
    }

    private void loadProductImage(
            ImageView imageView,
            @Nullable String imageData
    ) {
        if (imageView == null) {
            Log.e(TAG, "ImageView фотографии отеля не найден");
            return;
        }

        imageView.setImageResource(R.drawable.ic_placeholder);

        if (imageData == null || imageData.trim().isEmpty()) {
            Log.e(TAG, "У отеля пустое поле imageUrl");
            return;
        }

        String value = imageData.trim();

        Log.d(TAG, "Загрузка фото. imageUrl=" +
                (value.length() > 150
                        ? value.substring(0, 150)
                        : value));

        // 1. Изображение по HTTP/HTTPS.
        if (value.startsWith("https://")
                || value.startsWith("http://")) {

            Glide.with(imageView)
                    .load(value)
                    .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                    .placeholder(R.drawable.ic_placeholder)
                    .error(R.drawable.ic_placeholder)
                    .fitCenter()
                    .into(imageView);

            return;
        }

        // 2. Поддержка data:image/...;base64,...
        String base64Value = value;

        if (base64Value.startsWith("data:")
                && base64Value.contains(",")) {
            base64Value = base64Value.substring(
                    base64Value.indexOf(',') + 1
            );
        }

        // 3. Base64.
        if (base64Value.length() > 100) {
            try {
                byte[] bytes = Base64.decode(
                        base64Value,
                        Base64.DEFAULT
                );

                Bitmap bitmap = BitmapFactory.decodeByteArray(
                        bytes, 0, bytes.length
                );

                if (bitmap != null) {
                    imageView.setImageBitmap(bitmap);
                    Log.d(TAG, "Фото загружено из Base64");
                    return;
                }
            } catch (IllegalArgumentException e) {
                Log.w(TAG, "Строка не является корректным Base64", e);
            }
        }

        // 4. Изображение из drawable.
        String resourceName = value;

        if (resourceName.startsWith("drawable:")) {
            resourceName = resourceName.substring(
                    "drawable:".length()
            );
        }

        int dot = resourceName.lastIndexOf('.');
        if (dot > 0) {
            resourceName = resourceName.substring(0, dot);
        }

        int resourceId = imageView.getResources().getIdentifier(
                resourceName,
                "drawable",
                imageView.getContext().getPackageName()
        );

        if (resourceId != 0) {
            imageView.setImageResource(resourceId);
            Log.d(TAG, "Фото загружено из drawable: " + resourceName);
        } else {
            Log.e(TAG, "Фото не найдено. imageUrl=" + value
                    + ", resourceName=" + resourceName);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        availabilityRequestId++;
        executor.shutdown();
        super.onDestroy();
    }
}
