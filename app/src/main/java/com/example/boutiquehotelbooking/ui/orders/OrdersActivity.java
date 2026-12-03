
package com.example.boutiquehotelbooking.ui.orders;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.boutiquehotelbooking.R;
import com.example.boutiquehotelbooking.data.database.entity.Order;

import java.util.List;
import java.util.concurrent.Future;

public class OrdersActivity extends AppCompatActivity {

    private OrderViewModel viewModel;
    private OrderAdapter adapter;

    private int userId;
    private String userRole;

    private RecyclerView rvOrders;
    private TextView tvOrdersTitle;
    private android.view.View emptyOrdersView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders);

        userId = getIntent().getIntExtra("user_id", -1);
        userRole = getIntent().getStringExtra("user_role");

        boolean isAdmin = "ADMIN".equals(userRole);

        rvOrders = findViewById(R.id.rv_orders);
        tvOrdersTitle = findViewById(R.id.tv_orders_title);
        emptyOrdersView = findViewById(R.id.layout_empty_orders);

        tvOrdersTitle.setText(
                isAdmin
                        ? "Управление бронированиями"
                        : "Мои бронирования"
        );

        rvOrders.setLayoutManager(new LinearLayoutManager(this));

        adapter = new OrderAdapter();
        adapter.setAdmin(isAdmin);
        adapter.setListener(this::showStatusChangeDialog);
        adapter.setCancelListener(this::showCancelConfirmation);
        rvOrders.setAdapter(adapter);

        viewModel = new ViewModelProvider(this)
                .get(OrderViewModel.class);

        if (isAdmin) {
            viewModel.getAllOrders().observe(this, this::displayOrders);
        } else if (userId > 0) {
            viewModel.getOrdersByUser(userId)
                    .observe(this, this::displayOrders);
        } else {
            displayOrders(null);

            Toast.makeText(
                    this,
                    "Не удалось определить пользователя. Войдите в аккаунт повторно.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void displayOrders(List<Order> orders) {
        adapter.setOrders(orders);

        boolean isEmpty = orders == null || orders.isEmpty();

        emptyOrdersView.setVisibility(
                isEmpty ? android.view.View.VISIBLE : android.view.View.GONE
        );

        rvOrders.setVisibility(
                isEmpty ? android.view.View.GONE : android.view.View.VISIBLE
        );
    }

    private void showCancelConfirmation(Order order) {
        if ("ADMIN".equals(userRole) || userId <= 0) {
            return;
        }

        if (!"Новый".equals(order.getStatus())) {
            Toast.makeText(
                    this,
                    "Это бронирование уже нельзя отменить",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Отмена бронирования")
                .setMessage(
                        "Вы действительно хотите отменить бронирование №"
                                + order.getId() + "?"
                )
                .setPositiveButton("Отменить бронирование", (dialog, which) -> {
                    cancelBooking(order);
                })
                .setNegativeButton("Назад", null)
                .show();
    }

    private void cancelBooking(Order order) {
        final Future<Integer> future;

        try {
            future = viewModel.cancelBooking(order.getId(), userId);
        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Не удалось запустить отмену бронирования",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        new Thread(() -> {
            int changedRows = 0;
            boolean failed = false;

            try {
                changedRows = future.get();
            } catch (Exception e) {
                failed = true;
            }

            final int result = changedRows;
            final boolean error = failed;

            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }

                if (error) {
                    Toast.makeText(
                            this,
                            "Ошибка при отмене бронирования",
                            Toast.LENGTH_LONG
                    ).show();
                } else if (result == 1) {
                    Toast.makeText(
                            this,
                            "Бронирование отменено",
                            Toast.LENGTH_SHORT
                    ).show();

                } else {
                    Toast.makeText(
                            this,
                            "Бронирование уже изменено или недоступно для отмены",
                            Toast.LENGTH_LONG
                    ).show();
                }
            });
        }).start();
    }


    private void showStatusChangeDialog(Order order) {
        if (!"ADMIN".equals(userRole)) {
            return;
        }

        String[] statuses = {
                "Новый",
                "Ожидает подтверждения",
                "Подтверждён",
                "Ожидает оплаты",
                "Оплачен",
                "Заселён",
                "Выполнен",
                "Отменён"
        };

        new AlertDialog.Builder(this)
                .setTitle("Бронирование №" + order.getId())
                .setItems(statuses, (dialog, which) -> {
                    String newStatus = statuses[which];

                    if (newStatus.equals(order.getStatus())) {
                        Toast.makeText(
                                this,
                                "Этот статус уже установлен",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    updateBookingStatus(order, newStatus);
                })
                .setNegativeButton("Закрыть", null)
                .show();
    }

    private void updateBookingStatus(Order order, String newStatus) {
        final Future<Integer> future;

        try {
            future = viewModel.updateOrderStatus(order.getId(), newStatus);
        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Не удалось изменить статус бронирования",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        new Thread(() -> {
            int result = 0;
            boolean failed = false;

            try {
                result = future.get();
            } catch (Exception e) {
                failed = true;
            }

            final int updatedRows = result;
            final boolean error = failed;

            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }

                if (error) {
                    Toast.makeText(
                            this,
                            "Ошибка при изменении статуса",
                            Toast.LENGTH_LONG
                    ).show();
                } else if (updatedRows == 1) {
                    Toast.makeText(
                            this,
                            "Статус изменён на «" + newStatus + "»",
                            Toast.LENGTH_SHORT
                    ).show();
                } else {
                    Toast.makeText(
                            this,
                            "Бронирование не найдено или статус не изменён",
                            Toast.LENGTH_LONG
                    ).show();
                }
            });
        }).start();
    }
}
