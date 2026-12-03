package com.example.boutiquehotelbooking.ui.admin;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.boutiquehotelbooking.R;
import com.example.boutiquehotelbooking.data.database.entity.Product;
import java.util.ArrayList;
import java.util.List;

public class AdminProductAdapter extends RecyclerView.Adapter<AdminProductAdapter.ProductViewHolder> {
    private static final String TAG = "AdminProductAdapter";
    private List<Product> products = new ArrayList<>();
    private final OnProductActionListener listener;

    public interface OnProductActionListener {
        void onEditProduct(Product product);
        void onDeleteProduct(Product product);
    }

    public AdminProductAdapter(OnProductActionListener listener) {
        this.listener = listener;
    }

    public void setProducts(List<Product> products) {
        this.products = products != null ? products : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = products.get(position);

        holder.tvName.setText(product.getName());
        holder.tvPrice.setText(String.format("%.2f BYN.", product.getPrice()));
        holder.tvQuantity.setText("В наличии: " + product.getQuantity() + " шт.");

        // Загрузка фото
        String imageUrl = product.getImageUrl();
        boolean imageLoaded = false;

        if (imageUrl != null && !imageUrl.isEmpty()) {
            // 1. Сначала пробуем загрузить как Base64
            if (imageUrl.length() > 100) {
                try {
                    byte[] decodedString = Base64.decode(imageUrl, Base64.DEFAULT);
                    Bitmap decodedBitmap = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    if (decodedBitmap != null) {
                        holder.ivImage.setImageBitmap(decodedBitmap);
                        imageLoaded = true;
                        Log.d(TAG, "Loaded Base64 image for: " + product.getName());
                    }
                } catch (Exception e) {
                    Log.w(TAG, "Not Base64 for: " + product.getName());
                }
            }

            // 2. Если не Base64, пробуем загрузить как имя ресурса
            if (!imageLoaded) {
                try {
                    int resId = holder.itemView.getContext().getResources().getIdentifier(
                            imageUrl, "drawable", holder.itemView.getContext().getPackageName());
                    if (resId != 0) {
                        holder.ivImage.setImageResource(resId);
                        imageLoaded = true;
                        Log.d(TAG, "Loaded resource image: " + imageUrl + " for: " + product.getName());
                    }
                } catch (Exception e) {
                    Log.w(TAG, "Not a resource for: " + product.getName());
                }
            }
        }

        // 3. Если ничего не подошло, ставим заглушку
        if (!imageLoaded) {
            holder.ivImage.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEditProduct(product);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteProduct(product);
        });
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvName, tvPrice, tvQuantity;
        ImageButton btnEdit, btnDelete;

        ProductViewHolder(View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.iv_product_image);
            tvName = itemView.findViewById(R.id.tv_product_name);
            tvPrice = itemView.findViewById(R.id.tv_product_price);
            tvQuantity = itemView.findViewById(R.id.tv_product_quantity);
            btnEdit = itemView.findViewById(R.id.btn_edit_product);
            btnDelete = itemView.findViewById(R.id.btn_delete_product);
        }
    }
}