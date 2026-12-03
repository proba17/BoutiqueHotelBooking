
package com.example.boutiquehotelbooking.ui.products;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.boutiquehotelbooking.R;
import com.example.boutiquehotelbooking.data.database.entity.Product;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class ProductAdapter
        extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private static final String TAG = "ProductAdapter";

    private List<Product> products = new ArrayList<>();
    private final Set<Integer> favoriteIds = new HashSet<>();

    private int currentUserId = -1;

    private final OnProductClickListener productClickListener;
    private final OnFavoriteClickListener favoriteClickListener;
    private final OnAddToCartClickListener addToCartClickListener;

    public interface OnProductClickListener {
        void onProductClick(Product product, ImageView imageView);
    }

    public interface OnFavoriteClickListener {
        void onFavoriteClick(Product product, int position);
    }

    /**
     * Этот обработчик теперь используется для перехода
     * к выбору дат и бронированию отеля.
     */
    public interface OnAddToCartClickListener {
        void onAddToCartClick(Product product);
    }

    public ProductAdapter(
            OnProductClickListener productClickListener,
            OnFavoriteClickListener favoriteClickListener,
            OnAddToCartClickListener addToCartClickListener
    ) {
        this.productClickListener = productClickListener;
        this.favoriteClickListener = favoriteClickListener;
        this.addToCartClickListener = addToCartClickListener;
    }

    public ProductAdapter(
            OnProductClickListener productClickListener,
            OnFavoriteClickListener favoriteClickListener
    ) {
        this(productClickListener, favoriteClickListener, null);
    }

    public void setProducts(List<Product> products) {
        this.products = products != null
                ? new ArrayList<>(products)
                : new ArrayList<>();

        notifyDataSetChanged();
    }

    public void setCurrentUserId(int userId) {
        currentUserId = userId;
    }

    public int getCurrentUserId() {
        return currentUserId;
    }

    public void updateFavoriteStates(List<Integer> favoriteProductIds) {
        favoriteIds.clear();

        if (favoriteProductIds != null) {
            favoriteIds.addAll(favoriteProductIds);
        }

        notifyDataSetChanged();
    }

    public boolean isFavorite(int productId) {
        return favoriteIds.contains(productId);
    }

    public void setFavoriteState(int productId, boolean favorite) {
        if (favorite) {
            favoriteIds.add(productId);
        } else {
            favoriteIds.remove(productId);
        }

        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId() == productId) {
                notifyItemChanged(i);
                return;
            }
        }
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);

        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ProductViewHolder holder,
            int position
    ) {
        Product product = products.get(position);

        // Название отеля.
        String name = product.getName();

        holder.tvName.setText(
                name != null && !name.trim().isEmpty()
                        ? name.trim()
                        : "Бутик-отель"
        );

        // Цена за ночь.
        holder.tvPrice.setText(
                String.format(
                        Locale.getDefault(),
                        "%,.2f BYN / ночь",
                        product.getPrice()
                )
        );

        // Категория отеля.
        String category = product.getCategory();

        if (category != null && !category.trim().isEmpty()) {
            holder.tvCategory.setText(category.trim());
            holder.tvCategory.setVisibility(View.VISIBLE);
        } else {
            holder.tvCategory.setVisibility(View.GONE);
        }

        // Количество номеров в карточке отеля.
        int quantity = product.getQuantity();

        if (quantity > 0) {
            holder.tvQuantity.setText(
                    quantity == 1
                            ? "Остался 1 свободный номер"
                            : "Свободных номеров: " + quantity
            );

            holder.tvQuantity.setAlpha(1f);
            holder.btnAddToCart.setEnabled(true);
            holder.btnAddToCart.setText("Выбрать даты");
            holder.btnAddToCart.setAlpha(1f);
        } else {
            holder.tvQuantity.setText("Нет свободных номеров");
            holder.tvQuantity.setAlpha(0.7f);
            holder.btnAddToCart.setEnabled(false);
            holder.btnAddToCart.setText("Нет мест");
            holder.btnAddToCart.setAlpha(0.6f);
        }

        // Фотография отеля.
        loadProductImage(holder, product);

        // Избранное.
        updateFavoriteIcon(holder, product.getId());

        holder.btnFavorite.setContentDescription(
                isFavorite(product.getId())
                        ? "Убрать из избранного"
                        : "Добавить в избранное"
        );

        // Нажатие на карточку открывает подробную информацию.
        holder.itemView.setOnClickListener(v -> {
            int adapterPosition = holder.getBindingAdapterPosition();

            if (adapterPosition == RecyclerView.NO_POSITION) {
                return;
            }

            Product clickedProduct = products.get(adapterPosition);

            if (productClickListener != null) {
                productClickListener.onProductClick(
                        clickedProduct,
                        holder.ivImage
                );
            }
        });

        // Кнопка открывает экран выбора дат
        holder.btnAddToCart.setOnClickListener(v -> {
            int adapterPosition = holder.getBindingAdapterPosition();

            if (adapterPosition == RecyclerView.NO_POSITION) {
                return;
            }

            Product clickedProduct = products.get(adapterPosition);

            if (clickedProduct.getQuantity() <= 0) {
                return;
            }

            if (addToCartClickListener != null) {
                addToCartClickListener.onAddToCartClick(clickedProduct);
            } else {
                Log.w(
                        TAG,
                        "Не задан обработчик перехода к бронированию"
                );
            }
        });

        // Кнопка избранного.
        holder.btnFavorite.setOnClickListener(v -> {
            int adapterPosition = holder.getBindingAdapterPosition();

            if (adapterPosition == RecyclerView.NO_POSITION) {
                return;
            }

            Product clickedProduct = products.get(adapterPosition);

            if (favoriteClickListener != null) {
                favoriteClickListener.onFavoriteClick(
                        clickedProduct,
                        adapterPosition
                );
            }
        });
    }

    private void updateFavoriteIcon(
            @NonNull ProductViewHolder holder,
            int productId
    ) {
        boolean favorite = favoriteIds.contains(productId);

        holder.btnFavorite.setImageTintList(null);
        holder.btnFavorite.clearColorFilter();

        if (favorite) {
            holder.btnFavorite.setImageResource(
                    R.drawable.ic_favorite_filled
            );
        } else {
            holder.btnFavorite.setImageResource(
                    R.drawable.ic_favorite_outline
            );
        }
    }

    private void loadProductImage(
            @NonNull ProductViewHolder holder,
            @NonNull Product product
    ) {
        ImageView imageView = holder.ivImage;

        imageView.setImageResource(R.drawable.ic_placeholder);

        String imageValue = product.getImageUrl();

        if (imageValue == null || imageValue.trim().isEmpty()) {
            return;
        }

        imageValue = imageValue.trim();

        // Сетевое изображение: загружаем в фоновом режиме.
        if (imageValue.startsWith("https://")
                || imageValue.startsWith("http://")) {

            Glide.with(imageView)
                    .load(imageValue)
                    .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                    .placeholder(R.drawable.ic_placeholder)
                    .error(R.drawable.ic_placeholder)
                    .centerCrop()
                    .into(imageView);

            return;
        }

        String base64Value = imageValue;

        if (base64Value.startsWith("data:")
                && base64Value.contains(",")) {
            base64Value = base64Value.substring(
                    base64Value.indexOf(',') + 1
            );
        }

        if (base64Value.length() > 100) {
            try {
                byte[] decodedBytes = Base64.decode(
                        base64Value,
                        Base64.DEFAULT
                );

                Bitmap bitmap = BitmapFactory.decodeByteArray(
                        decodedBytes,
                        0,
                        decodedBytes.length
                );

                if (bitmap != null) {
                    imageView.setImageBitmap(bitmap);
                    return;
                }
            } catch (IllegalArgumentException e) {
                Log.w(
                        TAG,
                        "Не удалось декодировать изображение: "
                                + product.getName(),
                        e
                );
            }
        }

        // Поддержка изображений из drawable.
        int resourceId = imageView.getContext()
                .getResources()
                .getIdentifier(
                        imageValue,
                        "drawable",
                        imageView.getContext().getPackageName()
                );

        if (resourceId != 0) {
            imageView.setImageResource(resourceId);
        }
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {

        final ImageView ivImage;
        final ImageView btnFavorite;
        final TextView tvName;
        final TextView tvPrice;
        final TextView tvQuantity;
        final TextView tvCategory;

        final MaterialButton btnAddToCart;

        ProductViewHolder(@NonNull View itemView) {
            super(itemView);

            ivImage = itemView.findViewById(R.id.iv_product_image);
            tvName = itemView.findViewById(R.id.tv_product_name);
            tvPrice = itemView.findViewById(R.id.tv_product_price);
            tvQuantity = itemView.findViewById(R.id.tv_product_quantity);
            tvCategory = itemView.findViewById(R.id.tv_product_category);

            btnFavorite = itemView.findViewById(R.id.btn_favorite);
            btnAddToCart = itemView.findViewById(R.id.btn_add_to_cart);
        }
    }
}
