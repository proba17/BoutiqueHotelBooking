package com.example.boutiquehotelbooking.ui.admin;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.boutiquehotelbooking.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import com.example.boutiquehotelbooking.data.database.entity.PopularProduct;
public class PopularProductAdapter
        extends RecyclerView.Adapter<PopularProductAdapter.ViewHolder> {

    private final List<PopularProduct> products = new ArrayList<>();

    public void setProducts(List<PopularProduct> newProducts) {
        products.clear();

        if (newProducts != null) {
            products.addAll(newProducts);
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_popular_product, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ) {
        PopularProduct product = products.get(position);

        holder.tvName.setText(product.getProductName());

        holder.tvQuantity.setText(
                "Бронирований: " + product.getTotalQuantity()
        );

        holder.tvRevenue.setText(
                String.format(
                        Locale.getDefault(),
                        "Сумма бронирований: %.2f BYN",
                        product.getTotalRevenue()
                )
        );
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        final TextView tvName;
        final TextView tvQuantity;
        final TextView tvRevenue;

        ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvName = itemView.findViewById(
                    R.id.tv_popular_product_name
            );

            tvQuantity = itemView.findViewById(
                    R.id.tv_popular_product_quantity
            );

            tvRevenue = itemView.findViewById(
                    R.id.tv_popular_product_revenue
            );
        }
    }
}
