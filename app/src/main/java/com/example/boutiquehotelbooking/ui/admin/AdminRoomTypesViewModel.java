
package com.example.boutiquehotelbooking.ui.admin;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.boutiquehotelbooking.data.database.AppDatabase;
import com.example.boutiquehotelbooking.data.database.entity.Order;
import com.example.boutiquehotelbooking.data.database.entity.Product;
import com.example.boutiquehotelbooking.data.database.entity.RoomType;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

public class AdminRoomTypesViewModel extends AndroidViewModel {

    private final AppDatabase database;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface Callback {
        void onSuccess();
        void onError(String message);
    }

    public AdminRoomTypesViewModel(@NonNull Application application) {
        super(application);
        database = AppDatabase.getInstance(application);
    }

    public LiveData<List<Product>> getHotels() {
        return database.productDao().getAllProducts();
    }

    public LiveData<List<RoomType>> getRoomTypes(int hotelId) {
        return database.roomTypeDao().getRoomTypesByProduct(hotelId);
    }

    public void saveRoomType(
            RoomType roomType,
            boolean isNew,
            Callback callback
    ) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                validate(roomType);

                database.runInTransaction(() -> {
                    Product hotel = database.productDao()
                            .getProductByIdSync(roomType.getProductId());

                    if (hotel == null) {
                        throw new IllegalStateException("Выбранный отель не найден.");
                    }

                    if (isNew) {
                        long id = database.roomTypeDao().insert(roomType);
                        if (id <= 0) {
                            throw new IllegalStateException(
                                    "Не удалось добавить тип номера."
                            );
                        }
                    } else {
                        int updated = database.roomTypeDao().update(roomType);
                        if (updated == 0) {
                            throw new IllegalStateException(
                                    "Тип номера не найден или уже удалён."
                            );
                        }
                    }
                });

                success(callback);
            } catch (Exception e) {
                error(callback, messageOf(e));
            }
        });
    }

    public void deleteRoomType(RoomType roomType, Callback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                database.runInTransaction(() -> {
                    RoomType existing = database.roomTypeDao()
                            .getRoomTypeByIdSync(roomType.getId());

                    if (existing == null) {
                        throw new IllegalStateException(
                                "Тип номера уже удалён или не найден."
                        );
                    }

                    List<Order> orders = database.orderDao().getAllOrdersSync();

                    for (Order order : orders) {
                        String json = order.getProductsJson();

                        if (json == null || json.trim().isEmpty()) {
                            continue;
                        }

                        try {
                            Object root = new org.json.JSONTokener(json).nextValue();

                            if (containsRoomTypeId(root, existing.getId())) {
                                throw new IllegalStateException(
                                        "Нельзя удалить тип номера «"
                                                + existing.getName()
                                                + "»: он используется в истории бронирований."
                                );
                            }
                        } catch (JSONException e) {
                            throw new IllegalStateException(
                                    "Не удалось проверить историю бронирований. "
                                            + "Удаление отменено для сохранения данных."
                            );
                        }
                    }

                    int deleted = database.roomTypeDao().delete(existing);
                    if (deleted == 0) {
                        throw new IllegalStateException(
                                "Не удалось удалить тип номера."
                        );
                    }
                });

                success(callback);
            } catch (Exception e) {
                error(callback, messageOf(e));
            }
        });
    }

    private void validate(RoomType roomType) {
        if (roomType.getName() == null || roomType.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Укажите название типа номера.");
        }

        if (roomType.getCapacity() < 1) {
            throw new IllegalArgumentException(
                    "Вместимость должна быть не меньше 1 человека."
            );
        }

        double price = roomType.getPricePerNight();
        if (Double.isNaN(price) || Double.isInfinite(price) || price < 0) {
            throw new IllegalArgumentException(
                    "Цена за ночь должна быть неотрицательным числом."
            );
        }

        if (roomType.getQuantity() < 0) {
            throw new IllegalArgumentException(
                    "Количество номеров не может быть отрицательным."
            );
        }
    }

    private boolean containsRoomTypeId(Object value, int roomTypeId)
            throws JSONException {
        if (value instanceof JSONArray) {
            JSONArray array = (JSONArray) value;

            for (int i = 0; i < array.length(); i++) {
                if (containsRoomTypeId(array.get(i), roomTypeId)) {
                    return true;
                }
            }
        } else if (value instanceof JSONObject) {
            JSONObject object = (JSONObject) value;

            String[] keys = {"roomTypeId", "room_type_id"};
            for (String key : keys) {
                if (object.has(key) && !object.isNull(key)) {
                    Object idValue = object.get(key);

                    try {
                        if (Integer.parseInt(String.valueOf(idValue)) == roomTypeId) {
                            return true;
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }

            java.util.Iterator<String> keysIterator = object.keys();
            while (keysIterator.hasNext()) {
                String key = keysIterator.next();

                if (containsRoomTypeId(object.get(key), roomTypeId)) {
                    return true;
                }
            }
        }

        return false;
    }

    private String messageOf(Exception e) {
        String message = e.getMessage();
        return message == null || message.trim().isEmpty()
                ? "Произошла ошибка при работе с типами номеров."
                : message;
    }

    private void success(Callback callback) {
        if (callback != null) {
            mainHandler.post(callback::onSuccess);
        }
    }

    private void error(Callback callback, String message) {
        if (callback != null) {
            mainHandler.post(() -> callback.onError(message));
        }
    }
}
