
package com.example.boutiquehotelbooking.data.database.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "orders",
        foreignKeys = {
                @ForeignKey(
                        entity = User.class,
                        parentColumns = "id",
                        childColumns = "userId",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {@Index("userId")}
)
public class Order {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private int userId;
    private String productsJson;
    private double totalAmount;
    private String date;
    private String status;
    private String checkInDate;
    private String checkOutDate;
    private int nights;

    public Order() {
    }

    public Order(
            int userId,
            String productsJson,
            double totalAmount,
            String date,
            String status
    ) {
        this.userId = userId;
        this.productsJson = productsJson;
        this.totalAmount = totalAmount;
        this.date = date;
        this.status = status;
        this.checkInDate = "";
        this.checkOutDate = "";
        this.nights = 0;
    }

    // Новый конструктор для бронирования
    public Order(
            int userId,
            String productsJson,
            double totalAmount,
            String date,
            String status,
            String checkInDate,
            String checkOutDate,
            int nights
    ) {
        this.userId = userId;
        this.productsJson = productsJson;
        this.totalAmount = totalAmount;
        this.date = date;
        this.status = status;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.nights = nights;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getProductsJson() {
        return productsJson;
    }

    public void setProductsJson(String productsJson) {
        this.productsJson = productsJson;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCheckInDate() {
        return checkInDate;
    }

    public void setCheckInDate(String checkInDate) {
        this.checkInDate = checkInDate;
    }

    public String getCheckOutDate() {
        return checkOutDate;
    }

    public void setCheckOutDate(String checkOutDate) {
        this.checkOutDate = checkOutDate;
    }

    public int getNights() {
        return nights;
    }

    public void setNights(int nights) {
        this.nights = nights;
    }
}
