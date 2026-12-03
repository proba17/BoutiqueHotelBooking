    package com.example.boutiquehotelbooking.data.database.entity;

    import androidx.room.Embedded;
    import androidx.room.Relation;

    public class CartItemWithProduct {
        @Embedded
        public CartItem cartItem;

        @Relation(
                parentColumn = "productId",
                entityColumn = "id"
        )
        public Product product;

        public CartItem getCartItem() {
            return cartItem;
        }

        public Product getProduct() {
            return product;
        }

        public int getProductId() {
            return cartItem.getProductId();
        }
    }