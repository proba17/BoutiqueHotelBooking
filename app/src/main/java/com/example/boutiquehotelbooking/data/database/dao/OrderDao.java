
package com.example.boutiquehotelbooking.data.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.boutiquehotelbooking.data.database.entity.Order;

import java.util.List;

@Dao
public interface OrderDao {

    @Insert
    long insert(Order order);

    @Update
    void update(Order order);

    @Delete
    void delete(Order order);

    @Query(
            "SELECT * FROM orders " +
                    "WHERE userId = :userId " +
                    "ORDER BY date DESC"
    )
    LiveData<List<Order>> getOrdersByUser(int userId);

    @Query("SELECT * FROM orders ORDER BY date DESC")
    LiveData<List<Order>> getAllOrders();

    @Query("SELECT * FROM orders WHERE id = :orderId")
    LiveData<Order> getOrderById(int orderId);

    @Query(
            "UPDATE orders SET status = :status " +
                    "WHERE id = :orderId"
    )
    int updateOrderStatus(int orderId, String status);

    @Query("SELECT COUNT(*) FROM orders")
    int getTotalOrdersCount();

    @Query(
            "SELECT COALESCE(SUM(totalAmount), 0) " +
                    "FROM orders WHERE status = 'Выполнен'"
    )
    double getTotalRevenue();

    @Query("SELECT * FROM orders")
    List<Order> getAllOrdersSync();

    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    Order getOrderByIdSync(int orderId);

    /**
     * Возвращает бронирования с пересекающимися датами.
     */
    @Query(
            "SELECT * FROM orders " +
                    "WHERE (status IS NULL OR LOWER(TRIM(status)) NOT IN (" +
                    "'отменён', 'отменен', 'отменено', 'отменена', " +
                    "'выполнен', 'выполнено', " +
                    "'завершён', 'завершен', 'завершено', 'завершена'" +
                    ")) " +
                    "AND checkInDate IS NOT NULL " +
                    "AND checkOutDate IS NOT NULL " +
                    "AND checkInDate != '' " +
                    "AND checkOutDate != '' " +
                    "AND checkInDate < :checkOutDate " +
                    "AND checkOutDate > :checkInDate"
    )
    List<Order> getOverlappingBookings(
            String checkInDate,
            String checkOutDate
    );

    /**
     * Отмена разрешена только владельцу нового бронирования.
     */
    @Query(
            "UPDATE orders " +
                    "SET status = 'Отменён' " +
                    "WHERE id = :orderId " +
                    "AND userId = :userId " +
                    "AND status = 'Новый'"
    )
    int cancelBooking(int orderId, int userId);
}
