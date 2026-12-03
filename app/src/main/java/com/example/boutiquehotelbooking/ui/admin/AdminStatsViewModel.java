package com.example.boutiquehotelbooking.ui.admin;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.boutiquehotelbooking.data.database.AppDatabase;
import com.example.boutiquehotelbooking.data.database.entity.Order;
import com.example.boutiquehotelbooking.data.database.entity.PopularProduct;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AdminStatsViewModel extends AndroidViewModel {

    private final AppDatabase database;

    private final MutableLiveData<Integer> totalOrders =
            new MutableLiveData<>(0);

    private final MutableLiveData<Double> totalRevenue =
            new MutableLiveData<>(0.0);

    private final MutableLiveData<Integer> totalProducts =
            new MutableLiveData<>(0);

    private final MutableLiveData<List<PopularProduct>> popularProducts =
            new MutableLiveData<>(new ArrayList<>());

    public AdminStatsViewModel(@NonNull Application application) {
        super(application);
        database = AppDatabase.getInstance(application);
    }

    public LiveData<Integer> getTotalOrders() {
        return totalOrders;
    }

    public LiveData<Double> getTotalRevenue() {
        return totalRevenue;
    }

    public LiveData<Integer> getTotalProducts() {
        return totalProducts;
    }

    public LiveData<List<PopularProduct>> getPopularProducts() {
        return popularProducts;
    }

    public void refresh() {
        loadStats();
    }

    private void loadStats() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                List<Order> orders =
                        database.orderDao().getAllOrdersSync();

                int ordersCount = orders == null ? 0 : orders.size();
                double revenue = 0.0;

                Map<Integer, PopularProduct> hotelStats =
                        new HashMap<>();

                if (orders != null) {
                    for (Order order : orders) {
                        if (order == null) {
                            continue;
                        }

                        String status = normalizeStatus(order.getStatus());

                        // Выручка только по выполненным бронированиям.
                        if (isCompleted(status)) {
                            revenue += order.getTotalAmount();
                        }

                        // Отменённые бронирования не влияют на популярность.
                        if (isCancelled(status)) {
                            continue;
                        }

                        String json = order.getProductsJson();

                        if (json == null || json.trim().isEmpty()) {
                            continue;
                        }

                        try {
                            JSONArray items = new JSONArray(json);

                            for (int i = 0; i < items.length(); i++) {
                                JSONObject item = items.optJSONObject(i);

                                if (item == null) {
                                    continue;
                                }

                                int hotelId = item.optInt(
                                        "productId",
                                        item.optInt("product_id", -1)
                                );

                                if (hotelId <= 0) {
                                    continue;
                                }

                                String hotelName = item.optString(
                                        "hotelName",
                                        "Бутик-отель №" + hotelId
                                );

                                if (hotelName.trim().isEmpty()
                                        || "null".equalsIgnoreCase(hotelName)) {
                                    hotelName = "Бутик-отель №" + hotelId;
                                }

                                int bookingQuantity = Math.max(
                                        1,
                                        item.optInt("quantity", 1)
                                );

                                double bookingAmount = item.optDouble(
                                        "totalPrice",
                                        0.0
                                );

                                PopularProduct existing =
                                        hotelStats.get(hotelId);

                                if (existing == null) {
                                    hotelStats.put(
                                            hotelId,
                                            new PopularProduct(
                                                    hotelId,
                                                    hotelName,
                                                    bookingQuantity,
                                                    bookingAmount
                                            )
                                    );
                                } else {
                                    hotelStats.put(
                                            hotelId,
                                            new PopularProduct(
                                                    hotelId,
                                                    existing.getProductName(),
                                                    existing.getTotalQuantity()
                                                            + bookingQuantity,
                                                    existing.getTotalRevenue()
                                                            + bookingAmount
                                            )
                                    );
                                }
                            }
                        } catch (Exception e) {
                        }
                    }
                }

                List<PopularProduct> sortedHotels =
                        new ArrayList<>(hotelStats.values());

                sortedHotels.sort((first, second) ->
                        Integer.compare(
                                second.getTotalQuantity(),
                                first.getTotalQuantity()
                        )
                );

                if (sortedHotels.size() > 10) {
                    sortedHotels = new ArrayList<>(
                            sortedHotels.subList(0, 10)
                    );
                }

                int hotelCount = database.productDao()
                        .getTotalProductsCountSync();

                totalOrders.postValue(ordersCount);
                totalRevenue.postValue(revenue);
                totalProducts.postValue(hotelCount);
                popularProducts.postValue(sortedHotels);

            } catch (Exception e) {
                totalOrders.postValue(0);
                totalRevenue.postValue(0.0);
                totalProducts.postValue(0);
                popularProducts.postValue(new ArrayList<>());
            }
        });
    }

    private String normalizeStatus(String status) {
        return status == null
                ? ""
                : status.trim().toLowerCase(Locale.ROOT);
    }

    private boolean isCancelled(String status) {
        return "отменён".equals(status)
                || "отменен".equals(status)
                || "отменено".equals(status)
                || "отменена".equals(status);
    }

    private boolean isCompleted(String status) {
        return "выполнен".equals(status)
                || "выполнено".equals(status)
                || "завершён".equals(status)
                || "завершен".equals(status)
                || "завершено".equals(status)
                || "завершена".equals(status);
    }
}