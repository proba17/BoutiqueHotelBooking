
package com.example.boutiquehotelbooking.ui.admin;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.boutiquehotelbooking.data.database.AppDatabase;
import com.example.boutiquehotelbooking.data.database.entity.Order;
import com.example.boutiquehotelbooking.data.database.entity.Product;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class AdminOrdersViewModel extends AndroidViewModel {

    private static final String TAG = "AdminOrdersViewModel";

    private static final String STATUS_NEW = "Новый";
    private static final String STATUS_PROCESSING = "В обработке";
    private static final String STATUS_COMPLETED = "Выполнен";
    private static final String STATUS_CANCELLED = "Отменён";

    private final AppDatabase database;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public AdminOrdersViewModel(@NonNull Application application) {
        super(application);
        database = AppDatabase.getInstance(application);
    }

    public LiveData<List<Order>> getAllOrders() {
        return database.orderDao().getAllOrders();
    }

    public interface StatusUpdateCallback {
        void onResult(boolean success, String message);
    }

    public void updateOrderStatus(int orderId, String newStatus) {
        updateOrderStatus(orderId, newStatus, null);
    }

    public void updateOrderStatus(
            int orderId,
            String newStatus,
            StatusUpdateCallback callback
    ) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            boolean[] success = {false};
            String[] resultMessage = {"Не удалось изменить статус заказа"};

            try {
                if (!isAllowedStatus(newStatus)) {
                    throw new IllegalArgumentException(
                            "Неизвестный статус заказа"
                    );
                }

                database.runInTransaction(() -> {
                    Order order = database.orderDao()
                            .getOrderByIdSync(orderId);

                    if (order == null) {
                        throw new IllegalStateException(
                                "Заказ не найден"
                        );
                    }

                    String oldStatus = order.getStatus();

                    if (newStatus.equals(oldStatus)) {
                        success[0] = true;
                        resultMessage[0] = "Статус не изменился";
                        return;
                    }

                    boolean wasCancelled =
                            STATUS_CANCELLED.equals(oldStatus);

                    boolean isCancelled =
                            STATUS_CANCELLED.equals(newStatus);

                    if (!wasCancelled && isCancelled) {
                        // Активный заказ отменяют — возвращаем товары.
                        changeStock(order, true);
                    } else if (wasCancelled && !isCancelled) {
                        // Отменённый заказ восстанавливают —
                        // сначала проверяем наличие всех товаров.
                        changeStock(order, false);
                    }

                    database.orderDao().updateOrderStatus(
                            orderId,
                            newStatus
                    );

                    success[0] = true;
                    resultMessage[0] = "Статус заказа изменён";
                });

            } catch (Exception e) {
                Log.e(TAG, "Ошибка изменения статуса заказа", e);

                resultMessage[0] = e.getMessage() != null
                        ? e.getMessage()
                        : "Не удалось изменить статус заказа";
            }

            if (callback != null) {
                boolean finalSuccess = success[0];
                String finalMessage = resultMessage[0];

                mainHandler.post(() ->
                        callback.onResult(finalSuccess, finalMessage)
                );
            }
        });
    }

    private boolean isAllowedStatus(String status) {
        return STATUS_NEW.equals(status)
                || STATUS_PROCESSING.equals(status)
                || STATUS_COMPLETED.equals(status)
                || STATUS_CANCELLED.equals(status);
    }

    private static class StockChange {
        final Product product;
        final int quantity;

        StockChange(Product product, int quantity) {
            this.product = product;
            this.quantity = quantity;
        }
    }

    private void changeStock(Order order, boolean returnToStock) {
        String productsJson = order.getProductsJson();

        if (productsJson == null || productsJson.trim().isEmpty()) {
            throw new IllegalStateException(
                    "В заказе отсутствует список товаров"
            );
        }

        try {
            JSONArray jsonArray = new JSONArray(productsJson);
            List<StockChange> changes = new ArrayList<>();

            // Сначала проверяем все позиции, ничего не изменяя.
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject productJson = jsonArray.getJSONObject(i);

                int productId = productJson.getInt("productId");
                int quantity = productJson.getInt("quantity");

                if (productId <= 0 || quantity <= 0) {
                    throw new IllegalStateException(
                            "В заказе обнаружено некорректное количество товара"
                    );
                }

                Product product = database.productDao()
                        .getProductByIdSync(productId);

                if (product == null) {
                    throw new IllegalStateException(
                            "Товар с ID " + productId + " не найден. "
                                    + "Изменение статуса отменено"
                    );
                }

                if (!returnToStock && product.getQuantity() < quantity) {
                    throw new IllegalStateException(
                            "Недостаточно товара «" + product.getName()
                                    + "». Доступно: " + product.getQuantity()
                                    + ", требуется: " + quantity
                    );
                }

                changes.add(new StockChange(product, quantity));
            }

            // Все позиции проверены — теперь меняем остатки.
            for (StockChange change : changes) {
                Product product = change.product;

                int newQuantity = returnToStock
                        ? product.getQuantity() + change.quantity
                        : product.getQuantity() - change.quantity;

                if (newQuantity < 0) {
                    throw new IllegalStateException(
                            "Остаток товара не может быть отрицательным"
                    );
                }

                product.setQuantity(newQuantity);
                database.productDao().update(product);
            }

        } catch (org.json.JSONException e) {
            throw new IllegalStateException(
                    "Не удалось прочитать состав заказа",
                    e
            );
        }
    }
}
