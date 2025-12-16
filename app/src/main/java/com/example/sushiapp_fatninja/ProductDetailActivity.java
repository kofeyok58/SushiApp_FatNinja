package com.example.sushiapp_fatninja;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

public class ProductDetailActivity extends AppCompatActivity {
    private int quantity = 1;
    private int productPrice;
    private String productTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        ImageButton btnBack = findViewById(R.id.btnBack);
        ImageView image = findViewById(R.id.imageProduct);
        TextView title = findViewById(R.id.textTitle);
        TextView desc = findViewById(R.id.textDescription);
        TextView price = findViewById(R.id.textPrice);
        TextView quantityText = findViewById(R.id.textQuantity);
        Button btnDecrease = findViewById(R.id.btnDecrease);
        Button btnIncrease = findViewById(R.id.btnIncrease);
        Button btnAddToCart = findViewById(R.id.btnAddToCart);

        // Получаем данные из Intent
        Intent intent = getIntent();
        productTitle = intent.getStringExtra("title");
        String description = intent.getStringExtra("description");
        productPrice = intent.getIntExtra("price", 0);
        String imageUrl = intent.getStringExtra("image");
        // Устанавливаем данные
        title.setText(productTitle);
        desc.setText(description);
        updatePriceDisplay(price);

        // Загружаем изображение
        Glide.with(this)
                .load(imageUrl)
                .into(image);

        // Кнопка "Назад"
        btnBack.setOnClickListener(v -> finish());

        // Уменьшение количества
        btnDecrease.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                quantityText.setText(String.valueOf(quantity));
                updatePriceDisplay(price);
            }
        });

        // Увеличение количества
        btnIncrease.setOnClickListener(v -> {
            if (quantity < 99) {
                quantity++;
                quantityText.setText(String.valueOf(quantity));
                updatePriceDisplay(price);
            }
        });

        // Добавление в корзину
        btnAddToCart.setOnClickListener(v -> {
            CartItem cartItem = new CartItem(
                    productTitle,
                    productPrice,
                    quantity,
                    imageUrl
            );

            CartManager.getInstance().addToCart(cartItem);

            Toast.makeText(this,
                    "Добавлено в корзину: " + quantity + " шт.",
                    Toast.LENGTH_SHORT).show();

        });
    }

    private void updatePriceDisplay(TextView priceView) {
        int totalPrice = productPrice * quantity;
        priceView.setText(totalPrice + " ₽");
    }
}
