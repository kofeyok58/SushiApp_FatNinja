package com.example.sushiapp_fatninja;

public class Product {

    private int id;
    private String title;
    private int price;
    private String image;
    private String category;
    private String description;

    public int getId() { return id; }
    public String getTitle() { return title; }
    public int getPrice() { return price; }
    public String getImage() { return image; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }

    // Добавим сеттеры (если их нет)
    public void setId(int id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setPrice(int price) { this.price = price; }
    public void setImage(String image) { this.image = image; }
    public void setCategory(String category) { this.category = category; }
    public void setDescription(String description) { this.description = description; }
}

