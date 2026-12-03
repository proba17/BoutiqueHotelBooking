package com.example.boutiquehotelbooking.data.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.example.boutiquehotelbooking.data.database.entity.Favorite;
import com.example.boutiquehotelbooking.data.database.entity.Product;
import java.util.List;

@Dao
public interface FavoriteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Favorite favorite);
    @Delete
    void delete(Favorite favorite);
    @Query("SELECT * FROM favorites WHERE userId = :userId")
    LiveData<List<Favorite>> getFavoritesByUser(int userId);
    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE userId = :userId AND productId = :productId)")
    LiveData<Boolean> isFavorite(int userId, int productId);
    @Query("SELECT p.* FROM products p INNER JOIN favorites f ON p.id = f.productId WHERE f.userId = :userId")
    LiveData<List<Product>> getFavoriteProducts(int userId);
    @Query("DELETE FROM favorites WHERE userId = :userId AND productId = :productId")
    void removeFromFavorites(int userId, int productId);
    @Query("DELETE FROM favorites WHERE userId = :userId")
    void clearUserFavorites(int userId);
    @Query("SELECT productId FROM favorites WHERE userId = :userId")
    LiveData<List<Integer>> getFavoriteProductIds(int userId);
}