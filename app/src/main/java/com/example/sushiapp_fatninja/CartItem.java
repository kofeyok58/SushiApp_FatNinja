package com.example.sushiapp_fatninja;

public class CartItem {
    private String title;
    private int price;
    private int quantity;
    private String imageUrl;

    public CartItem(String title, int price, int quantity, String imageUrl) {
        this.title = title;
        this.price = price;
        this.quantity = quantity;
        this.imageUrl = imageUrl;
    }

    // Геттеры
    public String getTitle() { return title; }
    public int getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public String getImageUrl() { return imageUrl; }

    // Сеттеры
    public void setQuantity(int quantity) { this.quantity = quantity; }

    // Метод для получения общей стоимости
    public int getTotalPrice() {
        return price * quantity;
    }
}