package com.example.boutiquehotelbooking.data.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.boutiquehotelbooking.data.database.entity.Product;

import java.util.List;

@Dao
public interface ProductDao {

    @Insert
    long insert(Product product);

    @Update
    void update(Product product);

    @Delete
    void delete(Product product);

    // Пользовательский каталог: только опубликованные товары.
    @Query("SELECT * FROM products WHERE isPublished = 1 ORDER BY name ASC")
    LiveData<List<Product>> getAllProducts();

    // Администратор: все товары, включая скрытые.
    @Query("SELECT * FROM products ORDER BY name ASC")
    LiveData<List<Product>> getAllProductsForAdmin();

    @Query("SELECT * FROM products WHERE id = :productId")
    LiveData<Product> getProductById(int productId);

    // В каталоге показываем только опубликованные товары категории.
    @Query("SELECT * FROM products WHERE category = :category AND isPublished = 1 ORDER BY name ASC")
    LiveData<List<Product>> getProductsByCategory(String category);

    @Query("SELECT * FROM products WHERE name LIKE '%' || :query || '%' AND isPublished = 1 ORDER BY name ASC")
    LiveData<List<Product>> searchProducts(String query);

    @Query("SELECT * FROM products WHERE id = :productId")
    Product getProductByIdSync(int productId);

    @Query("SELECT DISTINCT category FROM products WHERE isPublished = 1 ORDER BY category ASC")
    LiveData<List<String>> getAllCategories();

    @Query("SELECT COUNT(*) FROM products WHERE isPublished = 1")
    LiveData<Integer> getTotalProductsCount();

    // Административная статистика по остаткам — все товары.
    @Query("SELECT * FROM products WHERE quantity <= 5 ORDER BY quantity ASC")
    LiveData<List<Product>> getLowStockProducts();

    @Query("SELECT COUNT(*) FROM products")
    int getTotalProductsCountSync();

    // Синхронный полный список для сидера и административной логики.
    @Query("SELECT * FROM products")
    List<Product> getAllProductsSync();

    @Query("SELECT * FROM products ORDER BY name ASC")
    List<Product> getAllProductsForAdminSync();

    @Query("UPDATE products SET price = :newPrice WHERE name = :productName")
    int updatePriceByName(String productName, double newPrice);

    @Query("SELECT COUNT(*) FROM products WHERE name = :name")
    int countByName(String name);

    // Скрыть все товары заданной категории.
    @Query("UPDATE products SET isPublished = 0 WHERE category = :category")
    int hideAllByCategory(String category);

    // Опубликовать или скрыть один товар.
    @Query("UPDATE products SET isPublished = :published WHERE id = :productId")
    int setPublished(int productId, boolean published);

    @Query("UPDATE products SET isPublished = :published WHERE name = :name")
    int setPublishedByName(String name, boolean published);

}