package com.example.boutiquehotelbooking.data.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;
import com.example.boutiquehotelbooking.data.database.entity.CartItem;
import com.example.boutiquehotelbooking.data.database.entity.CartItemWithProduct;
import java.util.List;

@Dao
public interface CartItemDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(CartItem cartItem);

    @Update
    void update(CartItem cartItem);

    @Delete
    void delete(CartItem cartItem);

    @Query("SELECT * FROM cart_items WHERE userId = :userId")
    LiveData<List<CartItem>> getCartByUser(int userId);

    @Query("DELETE FROM cart_items WHERE userId = :userId AND productId = :productId")
    void removeFromCart(int userId, int productId);

    @Query("DELETE FROM cart_items WHERE userId = :userId")
    void clearCart(int userId);

    @Query("SELECT * FROM cart_items WHERE userId = :userId AND productId = :productId LIMIT 1")
    CartItem getCartItemById(int userId, int productId);

    // === ДОБАВЛЕННЫЙ МЕТОД: получить количество товара в корзине ===
    @Query("SELECT COALESCE(SUM(quantity), 0) FROM cart_items WHERE userId = :userId AND productId = :productId")
    int getCartItemQuantity(int userId, int productId);

    @Query("SELECT * FROM cart_items WHERE userId = :userId")
    List<CartItem> getCartItemsSync(int userId);
    @Transaction
    @Query("SELECT * FROM cart_items WHERE userId = :userId")
    LiveData<List<CartItemWithProduct>> getCartItemsWithProducts(int userId);
}