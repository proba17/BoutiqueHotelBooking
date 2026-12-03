package com.example.boutiquehotelbooking.ui.orders;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.boutiquehotelbooking.data.database.AppDatabase;
import com.example.boutiquehotelbooking.data.database.entity.Order;
import com.example.boutiquehotelbooking.data.repository.OrderRepository;
import java.util.List;
import java.util.concurrent.Future;

public class OrderViewModel extends AndroidViewModel {
    private final OrderRepository repository;

    public Future<Integer> cancelBooking(int orderId, int userId) {
        return repository.cancelBooking(orderId, userId);
    }

    public OrderViewModel(Application application) {
        super(application);
        repository = new OrderRepository(application);

    }

    public LiveData<List<Order>> getOrdersByUser(int userId) {
        return repository.getOrdersByUser(userId);
    }

    public LiveData<List<Order>> getAllOrders() {
        return repository.getAllOrders();
    }

    public void createOrder(Order order) {
        AppDatabase.databaseWriteExecutor.execute(() -> repository.insert(order));
    }

    public Future<Integer> updateOrderStatus(int orderId, String status) {
        return repository.updateOrderStatus(orderId, status);
    }
}