package com.example.sushiapp_fatninja;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CartActivity extends AppCompatActivity implements CartAdapter.OnCartItemListener {

    private RecyclerView recyclerView;
    private CartAdapter adapter;
    private LinearLayout layoutEmptyCart;
    private TextView textTotalAmount;
    private Button btnCheckout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        initViews();
        setupRecyclerView();
        setupButtons();
        updateUI();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerCart);
        layoutEmptyCart = findViewById(R.id.layoutEmptyCart);
        textTotalAmount = findViewById(R.id.textTotalAmount);
        btnCheckout = findViewById(R.id.btnCheckout);

        ImageButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CartAdapter(CartManager.getInstance().getCartItems(), this);
        recyclerView.setAdapter(adapter);
    }

    private void setupButtons() {
        if (btnCheckout != null) {
            btnCheckout.setOnClickListener(v -> {
                int totalPrice = CartManager.getInstance().getTotalPrice();
                if (totalPrice > 0) {
                    Toast.makeText(this,
                            "Заказ на " + totalPrice + " ₽ оформлен!",
                            Toast.LENGTH_LONG).show();
                    CartManager.getInstance().clearCart();
                    adapter.updateCartItems(CartManager.getInstance().getCartItems());
                    updateUI();
                }
            });
        }

        Button btnClearCart = findViewById(R.id.btnClearCart);
        if (btnClearCart != null) {
            btnClearCart.setOnClickListener(v -> {
                CartManager.getInstance().clearCart();
                adapter.updateCartItems(CartManager.getInstance().getCartItems());
                updateUI();

                Toast.makeText(this, "Корзина очищена", Toast.LENGTH_SHORT).show();
            });
        }

        Button btnGoToMenu = findViewById(R.id.btnGoToMenu);
        if (btnGoToMenu != null) {
            btnGoToMenu.setOnClickListener(v -> finish());
        }
    }

    private void updateUI() {
        List<CartItem> cartItems = CartManager.getInstance().getCartItems();
        int totalPrice = CartManager.getInstance().getTotalPrice();

        // Уведомляем адаптер об изменениях
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }

        // Обновляем общую сумму
        if (textTotalAmount != null) {
            textTotalAmount.setText(totalPrice + " ₽");
        }

        // Проверяем, пуста ли корзина
        boolean isEmpty = cartItems.isEmpty();

        if (isEmpty) {
            // Показываем сообщение о пустой корзине
            if (layoutEmptyCart != null) {
                layoutEmptyCart.setVisibility(View.VISIBLE);
            }
            if (recyclerView != null) {
                recyclerView.setVisibility(View.GONE);
            }
            if (btnCheckout != null) {
                btnCheckout.setEnabled(false);
                btnCheckout.setText("ОФОРМИТЬ ЗАКАЗ");
            }
        } else {
            // Показываем список товаров
            if (layoutEmptyCart != null) {
                layoutEmptyCart.setVisibility(View.GONE);
            }
            if (recyclerView != null) {
                recyclerView.setVisibility(View.VISIBLE);
            }
            if (btnCheckout != null) {
                btnCheckout.setEnabled(true);
                btnCheckout.setText("ОФОРМИТЬ ЗАКАЗ (" + totalPrice + " ₽)");
            }
        }
    }

    @Override
    public void onQuantityChanged(int position, int newQuantity) {
        CartManager.getInstance().updateQuantity(position, newQuantity);
        updateUI();
    }

    @Override
    public void onItemDeleted(int position) {
        CartManager.getInstance().removeFromCart(position);

        // Обновляем адаптер после удаления
        adapter.updateCartItems(CartManager.getInstance().getCartItems());
        updateUI();

        Toast.makeText(this, "Товар удален из корзины", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Обновляем адаптер и UI при возвращении на экран
        if (adapter != null) {
            adapter.updateCartItems(CartManager.getInstance().getCartItems());
        }
        updateUI();
    }
}