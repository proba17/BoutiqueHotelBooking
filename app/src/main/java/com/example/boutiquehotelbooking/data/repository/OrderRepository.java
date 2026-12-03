package com.example.boutiquehotelbooking.data.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.boutiquehotelbooking.data.database.AppDatabase;
import com.example.boutiquehotelbooking.data.database.dao.OrderDao;
import com.example.boutiquehotelbooking.data.database.entity.Order;
import java.util.List;
import java.util.concurrent.Future;

public class OrderRepository {
    private final OrderDao orderDao;

    public OrderRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        orderDao = db.orderDao();
    }

    public Future<Long> insert(Order order) {
        return AppDatabase.databaseWriteExecutor.submit(() -> orderDao.insert(order));
    }

    public void update(Order order) {
        AppDatabase.databaseWriteExecutor.execute(() -> orderDao.update(order));
    }

    public void delete(Order order) {
        AppDatabase.databaseWriteExecutor.execute(() -> orderDao.delete(order));
    }

    public LiveData<List<Order>> getOrdersByUser(int userId) {
        return orderDao.getOrdersByUser(userId);
    }

    public LiveData<List<Order>> getAllOrders() {
        return orderDao.getAllOrders();
    }

    public LiveData<Order> getOrderById(int orderId) {
        return orderDao.getOrderById(orderId);
    }

    public Future<Integer> updateOrderStatus(int orderId, String status) {
        return AppDatabase.databaseWriteExecutor.submit(
                () -> orderDao.updateOrderStatus(orderId, status)
        );
    }

    public int getTotalOrdersCountSync() {
        return orderDao.getTotalOrdersCount();
    }

    public double getTotalRevenueSync() {
        Double result = orderDao.getTotalRevenue();
        return result != null ? result : 0.0;
    }

    public Future<Integer> cancelBooking(int orderId, int userId) {
        return AppDatabase.databaseWriteExecutor.submit(
                () -> orderDao.cancelBooking(orderId, userId)
        );
    }

}