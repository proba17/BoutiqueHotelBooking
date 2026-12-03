package com.example.boutiquehotelbooking.data.database.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "room_types",
        indices = {
                @androidx.room.Index("productId")
        }
)
public class RoomType {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private int productId;
    private String name;
    private int capacity;
    private double pricePerNight;
    private int quantity;

    public RoomType(
            int productId,
            String name,
            int capacity,
            double pricePerNight,
            int quantity
    ) {
        this.productId = productId;
        this.name = name;
        this.capacity = capacity;
        this.pricePerNight = pricePerNight;
        this.quantity = quantity;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public double getPricePerNight() { return pricePerNight; }
    public void setPricePerNight(double pricePerNight) {
        this.pricePerNight = pricePerNight;
    }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}