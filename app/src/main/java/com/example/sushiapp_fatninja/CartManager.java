package com.example.sushiapp_fatninja;

import java.util.ArrayList;
import java.util.List;

public class CartManager {
    private static CartManager instance;
    private List<CartItem> cartItems = new ArrayList<>();

    public interface CartUpdateListener {
        void onCartUpdated();
    }

    private List<CartUpdateListener> listeners = new ArrayList<>();

    private CartManager() {}

    public static CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    public void addListener(CartUpdateListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(CartUpdateListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners() {
        for (CartUpdateListener listener : listeners) {
            listener.onCartUpdated();
        }
    }

    public void addToCart(CartItem item) {
        // Проверяем, есть ли уже такой товар
        for (CartItem cartItem : cartItems) {
            if (cartItem.getTitle().equals(item.getTitle())) {
                cartItem.setQuantity(cartItem.getQuantity() + item.getQuantity());
                notifyListeners();
                return;
            }
        }
        cartItems.add(item);
        notifyListeners();
    }

    public void removeFromCart(int position) {
        if (position >= 0 && position < cartItems.size()) {
            cartItems.remove(position);
            notifyListeners();
        }
    }

    public void updateQuantity(int position, int newQuantity) {
        if (position >= 0 && position < cartItems.size()) {
            if (newQuantity > 0) {
                cartItems.get(position).setQuantity(newQuantity);
            } else {
                cartItems.remove(position);
            }
            notifyListeners();
        }
    }

    public List<CartItem> getCartItems() {
        return new ArrayList<>(cartItems);
    }

    public int getTotalItems() {
        int total = 0;
        for (CartItem item : cartItems) {
            total += item.getQuantity();
        }
        return total;
    }

    public int getTotalPrice() {
        int total = 0;
        for (CartItem item : cartItems) {
            total += item.getTotalPrice();
        }
        return total;
    }

    public boolean isEmpty() {
        return cartItems.isEmpty();
    }

    public void clearCart() {
        cartItems.clear();
        notifyListeners();
    }
}