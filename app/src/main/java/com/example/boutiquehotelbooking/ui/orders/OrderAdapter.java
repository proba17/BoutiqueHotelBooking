package com.example.boutiquehotelbooking.ui.orders;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.boutiquehotelbooking.R;
import com.example.boutiquehotelbooking.data.database.entity.Order;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private final List<Order> orders = new ArrayList<>();
    private boolean isAdmin = false;

    private OnOrderActionListener listener;
    private OnCancelBookingListener cancelListener;

    public interface OnOrderActionListener {
        void onStatusChangeClick(Order order);
    }

    public interface OnCancelBookingListener {
        void onCancelBookingClick(Order order);
    }

    public void setListener(OnOrderActionListener listener) {
        this.listener = listener;
    }

    public void setCancelListener(OnCancelBookingListener cancelListener) {
        this.cancelListener = cancelListener;
    }

    public void setAdmin(boolean admin) {
        isAdmin = admin;
        notifyDataSetChanged();
    }

    public void setOrders(List<Order> newOrders) {
        orders.clear();

        if (newOrders != null) {
            orders.addAll(newOrders);
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);

        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull OrderViewHolder holder,
            int position
    ) {
        Order order = orders.get(position);

        holder.tvOrderId.setText("Бронирование № " + order.getId());

        holder.tvOrderDate.setText(
                "Дата оформления: "
                        + safeText(order.getDate(), "не указана")
        );

        BookingDetails booking = parseBooking(order.getProductsJson());

        holder.tvOrderProducts.setText(booking.title);

        String checkIn = firstNonEmpty(
                order.getCheckInDate(),
                booking.checkInDate
        );

        String checkOut = firstNonEmpty(
                order.getCheckOutDate(),
                booking.checkOutDate
        );

        int bookingNights = order.getNights() > 0
                ? order.getNights()
                : booking.nights;

        StringBuilder stayInfo = new StringBuilder();

        stayInfo.append("Заезд: ")
                .append(formatDate(checkIn));

        stayInfo.append("\nВыезд: ")
                .append(formatDate(checkOut));

        if (bookingNights > 0) {
            stayInfo.append("\nНочей: ")
                    .append(bookingNights);
        }

        stayInfo.append("\nГостей: ")
                .append(Math.max(1, booking.guests));

        holder.tvOrderStay.setText(stayInfo.toString());
        holder.tvOrderStay.setVisibility(View.VISIBLE);

        holder.tvOrderTotal.setText(
                String.format(
                        Locale.getDefault(),
                        "%.2f BYN",
                        order.getTotalAmount()
                )
        );

        String status = safeText(order.getStatus(), "Новый");

        holder.tvOrderStatus.setText(status);
        styleStatus(holder.tvOrderStatus, status);

        holder.btnChangeStatus.setVisibility(
                isAdmin ? View.VISIBLE : View.GONE
        );

        holder.btnChangeStatus.setOnClickListener(null);

        if (isAdmin) {
            holder.btnChangeStatus.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onStatusChangeClick(order);
                }
            });
        }

        boolean canCancel = !isAdmin && "Новый".equals(status);

        holder.btnCancelBooking.setVisibility(
                canCancel ? View.VISIBLE : View.GONE
        );

        holder.btnCancelBooking.setOnClickListener(null);

        if (canCancel) {
            holder.btnCancelBooking.setOnClickListener(v -> {
                if (cancelListener != null) {
                    cancelListener.onCancelBookingClick(order);
                }
            });
        }
    }

    private BookingDetails parseBooking(String json) {
        BookingDetails details = new BookingDetails();

        if (json == null || json.trim().isEmpty()) {
            return details;
        }

        try {
            JSONArray array = new JSONArray(json);

            if (array.length() == 0) {
                return details;
            }

            JSONObject booking = array.optJSONObject(0);

            if (booking == null) {
                return details;
            }

            String hotelName = booking.optString("hotelName", "");
            String roomName = booking.optString("roomTypeName", "");

            if (hotelName.trim().isEmpty()) {
                hotelName = "Гостиница";
            }

            if (roomName.trim().isEmpty()) {
                details.title = hotelName;
            } else {
                details.title = hotelName + " — " + roomName;
            }

            details.guests = Math.max(
                    1,
                    booking.optInt("guests", 1)
            );

            details.checkInDate = booking.optString(
                    "checkInDate",
                    ""
            );

            details.checkOutDate = booking.optString(
                    "checkOutDate",
                    ""
            );

            details.nights = Math.max(
                    0,
                    booking.optInt("nights", 0)
            );

        } catch (JSONException e) {
            details.title = "Бронирование гостиницы";
        }

        return details;
    }

    private void styleStatus(TextView view, String status) {
        int backgroundColor;

        switch (status) {
            case "Выполнен":
            case "Оплачен":
                backgroundColor = Color.rgb(46, 125, 50);
                break;

            case "Отменён":
            case "Отменен":
            case "Отменено":
                backgroundColor = Color.rgb(198, 40, 40);
                break;

            case "Заселён":
            case "Заселен":
            case "Подтверждён":
            case "Подтвержден":
                backgroundColor = Color.rgb(21, 101, 192);
                break;

            case "Ожидает оплаты":
                backgroundColor = Color.rgb(230, 126, 34);
                break;

            default:
                backgroundColor = Color.rgb(96, 125, 139);
                break;
        }

        GradientDrawable background = new GradientDrawable();
        background.setColor(backgroundColor);
        background.setCornerRadius(dp(view, 8));

        view.setBackground(background);
        view.setTextColor(Color.WHITE);
        view.setPadding(
                dp(view, 10),
                dp(view, 5),
                dp(view, 10),
                dp(view, 5)
        );
    }

    private String formatDate(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "не указана";
        }

        try {
            SimpleDateFormat inputFormat =
                    new SimpleDateFormat("yyyy-MM-dd", Locale.US);

            inputFormat.setLenient(false);

            Date date = inputFormat.parse(value);

            if (date != null) {
                SimpleDateFormat outputFormat =
                        new SimpleDateFormat(
                                "dd.MM.yyyy",
                                Locale.getDefault()
                        );

                return outputFormat.format(date);
            }
        } catch (ParseException ignored) {
        }

        return value;
    }

    private String firstNonEmpty(String first, String second) {
        if (first != null && !first.trim().isEmpty()) {
            return first;
        }

        return second == null ? "" : second;
    }

    private String safeText(String value, String fallback) {
        return value == null || value.trim().isEmpty()
                ? fallback
                : value;
    }

    private int dp(View view, int value) {
        return (int) (
                value * view.getResources()
                        .getDisplayMetrics().density + 0.5f
        );
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    private static class BookingDetails {
        String title = "Бронирование гостиницы";
        String checkInDate = "";
        String checkOutDate = "";
        int guests = 1;
        int nights = 0;
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {

        TextView tvOrderId;
        TextView tvOrderDate;
        TextView tvOrderProducts;
        TextView tvOrderStay;
        TextView tvOrderTotal;
        TextView tvOrderStatus;

        Button btnChangeStatus;
        Button btnCancelBooking;

        OrderViewHolder(@NonNull View itemView) {
            super(itemView);

            tvOrderId = itemView.findViewById(R.id.tv_order_id);
            tvOrderDate = itemView.findViewById(R.id.tv_order_date);
            tvOrderProducts = itemView.findViewById(R.id.tv_order_products);
            tvOrderStay = itemView.findViewById(R.id.tv_order_stay);
            tvOrderTotal = itemView.findViewById(R.id.tv_order_total);
            tvOrderStatus = itemView.findViewById(R.id.tv_order_status);

            btnChangeStatus = itemView.findViewById(R.id.btn_change_status);
            btnCancelBooking = itemView.findViewById(R.id.btn_cancel_booking);
        }
    }
}