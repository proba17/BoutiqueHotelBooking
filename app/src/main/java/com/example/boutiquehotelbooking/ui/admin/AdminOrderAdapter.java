package com.example.boutiquehotelbooking.ui.admin;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.boutiquehotelbooking.R;
import com.example.boutiquehotelbooking.data.database.entity.Order;
import java.util.ArrayList;
import java.util.List;

public class AdminOrderAdapter extends RecyclerView.Adapter<AdminOrderAdapter.OrderViewHolder> {
    private List<Order> orders = new ArrayList<>();
    private final OnStatusChangedListener listener;
    private final String[] statuses;

    public interface OnStatusChangedListener {
        void onStatusChanged(int orderId, String newStatus);
    }

    public AdminOrderAdapter(OnStatusChangedListener listener, String[] statuses) {
        this.listener = listener;
        this.statuses = statuses;
    }

    public void setOrders(List<Order> orders) {
        this.orders = orders != null ? orders : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orders.get(position);

        holder.tvId.setText("Заказ #" + order.getId());
        holder.tvDate.setText(order.getDate() != null ? order.getDate() : "");
        holder.tvTotal.setText(String.format("%.2f BYN.", order.getTotalAmount()));

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                holder.itemView.getContext(),
                android.R.layout.simple_dropdown_item_1line,
                statuses
        );
        holder.spinnerStatus.setAdapter(adapter);
        holder.spinnerStatus.setText(order.getStatus() != null ? order.getStatus() : "", false);

        // Обработка изменения статуса
        holder.spinnerStatus.setOnItemClickListener((parent, view, position1, id) -> {
            String newStatus = parent.getItemAtPosition(position1).toString();
            if (listener != null && !newStatus.equals(order.getStatus())) {
                listener.onStatusChanged(order.getId(), newStatus);
            }
        });
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvId, tvDate, tvTotal;
        AutoCompleteTextView spinnerStatus;

        OrderViewHolder(View itemView) {
            super(itemView);
            tvId = itemView.findViewById(R.id.tv_order_id);
            tvDate = itemView.findViewById(R.id.tv_order_date);
            tvTotal = itemView.findViewById(R.id.tv_order_total);
            spinnerStatus = itemView.findViewById(R.id.spinner_order_status);
        }
    }
}