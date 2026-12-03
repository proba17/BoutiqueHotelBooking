package com.example.boutiquehotelbooking.data.database.entity;

public class PopularProduct {
    private int productId;
    private String productName;
    private int totalQuantity;
    private double totalRevenue;

    public PopularProduct(int productId, String productName, int totalQuantity, double totalRevenue) {
        this.productId = productId;
        this.productName = productName;
        this.totalQuantity = totalQuantity;
        this.totalRevenue = totalRevenue;
    }

    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getTotalQuantity() { return totalQuantity; }
    public double getTotalRevenue() { return totalRevenue; }
}