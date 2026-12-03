
package com.example.boutiquehotelbooking.ui.admin;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.boutiquehotelbooking.data.database.entity.RoomType;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdminRoomTypeAdapter
        extends RecyclerView.Adapter<AdminRoomTypeAdapter.RoomTypeViewHolder> {

    public interface Listener {
        void onEdit(RoomType roomType);
        void onDelete(RoomType roomType);
    }

    private final List<RoomType> items = new ArrayList<>();
    private final Listener listener;

    public AdminRoomTypeAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<RoomType> roomTypes) {
        items.clear();

        if (roomTypes != null) {
            items.addAll(roomTypes);
        }

        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    @NonNull
    @Override
    public RoomTypeViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        LinearLayout card = new LinearLayout(parent.getContext());
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(parent, 16), dp(parent, 14),
                dp(parent, 16), dp(parent, 14));

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(dp(parent, 14));
        background.setStroke(dp(parent, 1), Color.rgb(225, 229, 235));
        card.setBackground(background);

        RecyclerView.LayoutParams cardParams =
                new RecyclerView.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(
                dp(parent, 12),
                dp(parent, 6),
                dp(parent, 12),
                dp(parent, 6)
        );

        card.setLayoutParams(cardParams);

        TextView name = new TextView(parent.getContext());
        name.setTextColor(Color.rgb(32, 40, 52));
        name.setTextSize(18);
        name.setTypeface(null, Typeface.BOLD);

        TextView details = new TextView(parent.getContext());
        details.setTextColor(Color.rgb(95, 105, 120));
        details.setTextSize(14);
        details.setPadding(0, dp(parent, 8), 0, dp(parent, 12));

        LinearLayout buttons = new LinearLayout(parent.getContext());
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.END);

        Button editButton = new Button(parent.getContext());
        editButton.setText("Изменить");
        editButton.setAllCaps(false);

        Button deleteButton = new Button(parent.getContext());
        deleteButton.setText("Удалить");
        deleteButton.setAllCaps(false);

        buttons.addView(editButton);
        buttons.addView(deleteButton);

        card.addView(name);
        card.addView(details);
        card.addView(buttons);

        return new RoomTypeViewHolder(
                card, name, details, editButton, deleteButton
        );
    }

    @Override
    public void onBindViewHolder(
            @NonNull RoomTypeViewHolder holder,
            int position
    ) {
        RoomType roomType = items.get(position);

        holder.name.setText(roomType.getName());

        holder.details.setText(String.format(
                Locale.getDefault(),
                "Вместимость: %d чел.\nЦена за ночь: %.2f\nКоличество: %d",
                roomType.getCapacity(),
                roomType.getPricePerNight(),
                roomType.getQuantity()
        ));

        holder.editButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEdit(roomType);
            }
        });

        holder.deleteButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDelete(roomType);
            }
        });
    }

    private static int dp(View view, int value) {
        return (int) (value * view.getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    static class RoomTypeViewHolder extends RecyclerView.ViewHolder {

        final TextView name;
        final TextView details;
        final Button editButton;
        final Button deleteButton;

        RoomTypeViewHolder(
                @NonNull View itemView,
                TextView name,
                TextView details,
                Button editButton,
                Button deleteButton
        ) {
            super(itemView);
            this.name = name;
            this.details = details;
            this.editButton = editButton;
            this.deleteButton = deleteButton;
        }
    }
}
