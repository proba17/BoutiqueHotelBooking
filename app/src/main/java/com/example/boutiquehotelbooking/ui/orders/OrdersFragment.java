
package com.example.boutiquehotelbooking.ui.orders;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.boutiquehotelbooking.R;
import com.example.boutiquehotelbooking.data.database.entity.Order;

import java.util.List;
import java.util.concurrent.Future;

public class OrdersFragment extends Fragment {

    private OrderViewModel viewModel;
    private OrderAdapter adapter;

    private int userId;
    private String userRole;

    private RecyclerView rvOrders;
    private View emptyOrdersView;
    private TextView tvOrdersTitle;

    public OrdersFragment() {
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Bundle args = getArguments();

        if (args != null) {
            userId = args.getInt("user_id", -1);
            userRole = args.getString("user_role");
        }
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(
                R.layout.activity_orders,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        boolean isAdmin = "ADMIN".equals(userRole);

        rvOrders = view.findViewById(R.id.rv_orders);
        tvOrdersTitle = view.findViewById(R.id.tv_orders_title);
        emptyOrdersView = view.findViewById(R.id.layout_empty_orders);

        tvOrdersTitle.setText(
                isAdmin ? "Управление бронированиями" : "Мои бронирования"
        );

        rvOrders.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        adapter = new OrderAdapter();
        adapter.setAdmin(isAdmin);
        adapter.setListener(this::showStatusChangeDialog);
        adapter.setCancelListener(this::showCancelConfirmation);
        rvOrders.setAdapter(adapter);

        viewModel = new ViewModelProvider(this)
                .get(OrderViewModel.class);

        if (isAdmin) {
            viewModel.getAllOrders().observe(
                    getViewLifecycleOwner(),
                    this::displayOrders
            );
        } else if (userId > 0) {
            viewModel.getOrdersByUser(userId).observe(
                    getViewLifecycleOwner(),
                    this::displayOrders
            );
        } else {
            displayOrders(null);

            showMessage(
                    "Не удалось определить пользователя. " +
                            "Войдите в аккаунт повторно."
            );
        }
    }

    private void displayOrders(List<Order> orders) {
        if (adapter == null
                || rvOrders == null
                || emptyOrdersView == null) {
            return;
        }

        adapter.setOrders(orders);

        boolean isEmpty = orders == null || orders.isEmpty();

        emptyOrdersView.setVisibility(
                isEmpty ? View.VISIBLE : View.GONE
        );

        rvOrders.setVisibility(
                isEmpty ? View.GONE : View.VISIBLE
        );
    }

    // ОТМЕНА БРОНИРОВАНИЯ ПОЛЬЗОВАТЕЛЕМ
    private void showCancelConfirmation(Order order) {
        if (!isAdded()
                || "ADMIN".equals(userRole)
                || userId <= 0) {
            return;
        }

        if (!"Новый".equals(order.getStatus())) {
            showMessage("Это бронирование уже нельзя отменить");
            return;
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Отмена бронирования")
                .setMessage(
                        "Вы действительно хотите отменить бронирование №"
                                + order.getId() + "?"
                )
                .setPositiveButton(
                        "Отменить бронирование",
                        (dialog, which) -> cancelBooking(order)
                )
                .setNegativeButton("Назад", null)
                .show();
    }

    private void cancelBooking(Order order) {
        if (!isAdded() || viewModel == null) {
            return;
        }

        final Future<Integer> future;

        try {
            future = viewModel.cancelBooking(order.getId(), userId);
        } catch (Exception e) {
            showMessage("Не удалось запустить отмену бронирования");
            return;
        }

        new Thread(() -> {
            int result = 0;
            boolean error = false;

            try {
                result = future.get();
            } catch (Exception e) {
                error = true;
            }

            final int changedRows = result;
            final boolean failed = error;

            if (!isAdded()) {
                return;
            }

            requireActivity().runOnUiThread(() -> {
                if (!isAdded()) {
                    return;
                }

                if (failed) {
                    showMessage("Ошибка при отмене бронирования");
                } else if (changedRows == 1) {
                    showMessage("Бронирование отменено");
                } else {
                    showMessage(
                            "Бронирование уже изменено или " +
                                    "недоступно для отмены"
                    );
                }
            });
        }).start();
    }

    // ИЗМЕНЕНИЕ СТАТУСА БРОНИРОВАНИЯ АДМИНИСТРАТОРОМ
    private void showStatusChangeDialog(Order order) {
        if (!isAdded() || !"ADMIN".equals(userRole)) {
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

        new AlertDialog.Builder(requireContext())
                .setTitle("Бронирование №" + order.getId())
                .setItems(statuses, (dialog, which) -> {
                    String newStatus = statuses[which];

                    if (newStatus.equals(order.getStatus())) {
                        showMessage("Этот статус уже установлен");
                        return;
                    }

                    new AlertDialog.Builder(requireContext())
                            .setTitle("Подтвердить изменение")
                            .setMessage(
                                    "Изменить статус бронирования №"
                                            + order.getId()
                                            + " на «" + newStatus + "»?"
                            )
                            .setPositiveButton("Изменить", (d, w) ->
                                    updateBookingStatus(order, newStatus))
                            .setNegativeButton("Назад", null)
                            .show();
                })
                .setNegativeButton("Закрыть", null)
                .show();
    }

    private void updateBookingStatus(Order order, String newStatus) {
        if (!isAdded() || viewModel == null) {
            return;
        }

        final Future<Integer> future;

        try {
            future = viewModel.updateOrderStatus(
                    order.getId(),
                    newStatus
            );
        } catch (Exception e) {
            showMessage("Не удалось изменить статус бронирования");
            return;
        }

        new Thread(() -> {
            int result = 0;
            boolean error = false;

            try {
                result = future.get();
            } catch (Exception e) {
                error = true;
            }

            final int updatedRows = result;
            final boolean failed = error;

            if (!isAdded()) {
                return;
            }

            requireActivity().runOnUiThread(() -> {
                if (!isAdded()) {
                    return;
                }

                if (failed) {
                    showMessage("Ошибка при изменении статуса");
                } else if (updatedRows == 1) {
                    showMessage(
                            "Статус изменён на «" + newStatus + "»"
                    );
                } else {
                    showMessage(
                            "Бронирование не найдено или статус не изменён"
                    );
                }
            });
        }).start();
    }
    private void showMessage(String message) {
        if (!isAdded()) {
            return;
        }

        Toast.makeText(
                requireContext(),
                message,
                Toast.LENGTH_LONG
        ).show();
    }
}
