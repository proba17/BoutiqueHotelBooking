
package com.example.boutiquehotelbooking.ui.admin;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.boutiquehotelbooking.data.database.AppDatabase;
import com.example.boutiquehotelbooking.data.database.entity.Product;

import java.util.List;

public class AdminViewModel extends AndroidViewModel {

    private final AppDatabase database;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface OperationCallback {
        void onSuccess();
        void onError(Exception error);
    }

    public AdminViewModel(@NonNull Application application) {
        super(application);
        database = AppDatabase.getInstance(application);
    }

    public LiveData<List<Product>> getAllProducts() {
        return database.productDao().getAllProducts();
    }

    public LiveData<Product> getProductById(int productId) {
        return database.productDao().getProductById(productId);
    }

    public void insertProduct(Product product, OperationCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                database.runInTransaction(() -> {
                    long id = database.productDao().insert(product);

                    if (id <= 0) {
                        throw new IllegalStateException(
                                "Не удалось добавить отель в базу данных"
                        );
                    }
                });

                notifySuccess(callback);
            } catch (Exception e) {
                notifyError(callback, e);
            }
        });
    }

    public void updateProduct(Product product, OperationCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                database.runInTransaction(() -> {
                    Product existing = database.productDao()
                            .getProductByIdSync(product.getId());

                    if (existing == null) {
                        throw new IllegalStateException(
                                "Отель не найден. Возможно, он уже удалён."
                        );
                    }

                    database.productDao().update(product);
                });

                notifySuccess(callback);
            } catch (Exception e) {
                notifyError(callback, e);
            }
        });
    }

    public void deleteProduct(Product product, OperationCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                database.runInTransaction(() -> {
                    Product existing = database.productDao()
                            .getProductByIdSync(product.getId());

                    if (existing == null) {
                        throw new IllegalStateException(
                                "Отель уже удалён или не найден."
                        );
                    }

                    // Сначала удаляем типы номеров этого отеля.
                    database.roomTypeDao()
                            .deleteByProductId(product.getId());

                    // Затем удаляем сам отель.
                    database.productDao().delete(existing);
                });

                notifySuccess(callback);
            } catch (Exception e) {
                notifyError(callback, e);
            }
        });
    }

    private void notifySuccess(OperationCallback callback) {
        if (callback != null) {
            mainHandler.post(callback::onSuccess);
        }
    }

    private void notifyError(
            OperationCallback callback,
            Exception error
    ) {
        if (callback != null) {
            mainHandler.post(() -> callback.onError(error));
        }
    }
}
