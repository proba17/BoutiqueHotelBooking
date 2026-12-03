package com.example.boutiquehotelbooking.ui.cart;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.boutiquehotelbooking.data.database.AppDatabase;
import com.example.boutiquehotelbooking.data.database.entity.CartItem;
import com.example.boutiquehotelbooking.data.database.entity.CartItemWithProduct;
import com.example.boutiquehotelbooking.data.database.entity.Order; // Убедитесь, что импорт правильный
import com.example.boutiquehotelbooking.data.database.entity.Product;
import java.util.List;
import android.os.Handler;
import android.os.Looper;
public class CartViewModel extends AndroidViewModel {
    private final AppDatabase database;

    public CartViewModel(@NonNull Application application) {
        super(application);
        database = AppDatabase.getInstance(application);
    }

    public LiveData<List<CartItemWithProduct>> getCartItemsWithProducts(int userId) {
        return database.cartItemDao().getCartItemsWithProducts(userId);
    }


    public void updateQuantity(int userId, int productId, int newQuantity) {
        if (userId <= 0 || productId <= 0) {
            return;
        }

        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                CartItem item = database.cartItemDao()
                        .getCartItemById(userId, productId);

                if (item == null) {
                    return;
                }

                if (newQuantity <= 0) {
                    database.cartItemDao()
                            .removeFromCart(userId, productId);
                    return;
                }

                Product product = database.productDao()
                        .getProductByIdSync(productId);

                if (product == null || product.getQuantity() <= 0) {
                    return;
                }

                int allowedQuantity = Math.min(
                        newQuantity,
                        product.getQuantity()
                );

                item.setQuantity(allowedQuantity);
                database.cartItemDao().update(item);

            } catch (Exception e) {
                android.util.Log.e(
                        "CartViewModel",
                        "Ошибка изменения количества товара",
                        e
                );
            }
        });
    }


    public void removeFromCart(int userId, int productId) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            database.cartItemDao().removeFromCart(userId, productId);
        });
    }

    public void clearCart(int userId) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            database.cartItemDao().clearCart(userId);
        });
    }


    public interface CheckoutCallback {
        void onResult(boolean success, String message);
    }

    private static class CheckoutException extends RuntimeException {
        CheckoutException(String message) {
            super(message);
        }
    }

    public void checkout(int userId) {
        checkout(userId, null);
    }

    public void checkout(int userId, CheckoutCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            boolean success = false;
            String message;

            try {
                if (userId <= 0) {
                    throw new CheckoutException("Не удалось определить пользователя");
                }

                database.runInTransaction(() -> performCheckout(userId));

                success = true;
                message = "Заказ успешно оформлен";
            } catch (Exception e) {
                message = e.getMessage();

                if (message == null || message.trim().isEmpty()) {
                    message = "Не удалось оформить заказ";
                }

                android.util.Log.e(
                        "CartViewModel",
                        "Ошибка оформления заказа",
                        e
                );
            }

            final boolean result = success;
            final String resultMessage = message;

            if (callback != null) {
                new android.os.Handler(
                        android.os.Looper.getMainLooper()
                ).post(() -> callback.onResult(result, resultMessage));
            }
        });
    }

    private void performCheckout(int userId) {
        List<CartItem> cartItems =
                database.cartItemDao().getCartItemsSync(userId);

        if (cartItems == null || cartItems.isEmpty()) {
            throw new CheckoutException("Корзина пуста");
        }

        org.json.JSONArray productsArray = new org.json.JSONArray();
        double totalAmount = 0;

        for (CartItem item : cartItems) {
            if (item.getQuantity() <= 0) {
                throw new CheckoutException(
                        "Некорректное количество товара в корзине"
                );
            }

            Product product = database.productDao()
                    .getProductByIdSync(item.getProductId());

            if (product == null) {
                throw new CheckoutException(
                        "Один из товаров больше не существует"
                );
            }

            if (product.getQuantity() < item.getQuantity()) {
                throw new CheckoutException(
                        "Недостаточно товара «" + product.getName()
                                + "». Доступно: " + product.getQuantity()
                );
            }

            try {
                org.json.JSONObject productJson =
                        new org.json.JSONObject();

                productJson.put("productId", product.getId());
                productJson.put("name", product.getName());
                productJson.put("price", product.getPrice());
                productJson.put("quantity", item.getQuantity());

                productsArray.put(productJson);
            } catch (org.json.JSONException e) {
                throw new CheckoutException(
                        "Не удалось подготовить данные заказа"
                );
            }

            totalAmount += product.getPrice() * item.getQuantity();
        }

        for (CartItem item : cartItems) {
            Product product = database.productDao()
                    .getProductByIdSync(item.getProductId());

            product.setQuantity(
                    product.getQuantity() - item.getQuantity()
            );

            database.productDao().update(product);
        }

        java.text.SimpleDateFormat dateFormat =
                new java.text.SimpleDateFormat(
                        "yyyy-MM-dd HH:mm:ss",
                        java.util.Locale.getDefault()
                );

        String currentDate = dateFormat.format(new java.util.Date());

        Order order = new Order(
                userId,
                productsArray.toString(),
                totalAmount,
                currentDate,
                "Новый"
        );

        database.orderDao().insert(order);

        database.cartItemDao().clearCart(userId);
    }


    public interface AddToCartCallback {
        void onResult(boolean success, String message);
    }

    public void addToCart(int userId, Product product, AddToCartCallback callback) {
        if (userId <= 0) {
            callback.onResult(false, "Войдите в аккаунт, чтобы добавить товар");
            return;
        }

        if (product == null) {
            callback.onResult(false, "Не удалось определить товар");
            return;
        }

        AppDatabase.databaseWriteExecutor.execute(() -> {
            boolean success = false;
            String message;

            try {
                Product actualProduct = database.productDao()
                        .getProductByIdSync(product.getId());

                if (actualProduct == null) {
                    message = "Товар не найден";
                } else if (actualProduct.getQuantity() <= 0) {
                    message = "Товара нет в наличии";
                } else {
                    CartItem item = database.cartItemDao()
                            .getCartItemById(userId, actualProduct.getId());

                    int currentQuantity = item == null ? 0 : item.getQuantity();

                    if (currentQuantity >= actualProduct.getQuantity()) {
                        message = "Достигнуто максимальное количество товара";
                    } else {
                        if (item == null) {
                            database.cartItemDao().insert(
                                    new CartItem(userId, actualProduct.getId(), 1)
                            );
                        } else {
                            item.setQuantity(currentQuantity + 1);
                            database.cartItemDao().update(item);
                        }

                        success = true;
                        message = "«" + actualProduct.getName()
                                + "» добавлен в корзину";
                    }
                }
            } catch (Exception e) {
                android.util.Log.e("CartViewModel", "Ошибка добавления в корзину", e);
                message = "Не удалось добавить товар. Попробуйте ещё раз";
            }

            boolean result = success;
            String resultMessage = message;

            new Handler(Looper.getMainLooper()).post(
                    () -> callback.onResult(result, resultMessage)
            );
        });
    }

}