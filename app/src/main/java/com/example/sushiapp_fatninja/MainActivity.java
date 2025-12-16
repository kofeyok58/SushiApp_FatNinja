package com.example.sushiapp_fatninja;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager; // Импортируем LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity implements CartManager.CartUpdateListener {

    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private List<Product> allProducts = new ArrayList<>();
    private List<Product> filteredProducts = new ArrayList<>();
    private TextView cartBadge;
    private EditText editSearch;
    private ChipGroup chipGroup;
    private FrameLayout btnCartContainer;

    private ImageButton btnCart;
    private ProgressBar progressBar;

    private ExecutorService executorService = Executors.newFixedThreadPool(2);

    private static final String CATEGORY_ALL = "all";
    private static final String CATEGORY_SUSHI = "sushi";
    private static final String CATEGORY_ROLLS = "rolls";
    private static final String CATEGORY_DRINKS = "drinks";
    private static final String CATEGORY_DESSERTS = "desserts";

    private String currentCategory = CATEGORY_ALL;
    private String currentSearchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Регистрируемся как слушатель изменений корзины
        CartManager.getInstance().addListener(this);

        // Находим все View
        cartBadge = findViewById(R.id.cartBadge);
        editSearch = findViewById(R.id.editSearch);
        chipGroup = findViewById(R.id.chipGroup);
        btnCart = findViewById(R.id.btnCart);
        progressBar = findViewById(R.id.progressBar);

        if (btnCart == null) {
            Log.e("MAIN_ACTIVITY", "btnCart не найден!");
            Toast.makeText(this, "Ошибка: кнопка корзины не найдена", Toast.LENGTH_SHORT).show();
        } else {
            Log.d("MAIN_ACTIVITY", "btnCart найден");
            setupCartButton();
        }

        // 1️⃣ Настраиваем RecyclerView с LinearLayoutManager (вертикальный список)
        recyclerView = findViewById(R.id.recyclerProducts);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setHasFixedSize(true);

        // 2️⃣ Создаём адаптер
        adapter = new ProductAdapter(filteredProducts);
        recyclerView.setAdapter(adapter);

        // 3️⃣ Настраиваем UI компоненты
        setupSearch();
        setupChips();
        setupCartButton();

        // 4️⃣ Загружаем данные
        loadProductsAsync();

        // 5️⃣ Обновляем бейдж
        updateCartBadge();
    }

    private void setupSearch() {
        if (editSearch != null) {
            // Используем задержку для поиска (чтобы не фильтровать на каждый символ)
            editSearch.addTextChangedListener(new TextWatcher() {
                private android.os.Handler handler = new android.os.Handler();
                private Runnable runnable;

                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (runnable != null) {
                        handler.removeCallbacks(runnable);
                    }

                    runnable = new Runnable() {
                        @Override
                        public void run() {
                            currentSearchQuery = s.toString().toLowerCase().trim();
                            applyFilters();
                        }
                    };

                    // Задержка 300ms перед фильтрацией
                    handler.postDelayed(runnable, 300);
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }
    }

    private void setupChips() {
        if (chipGroup != null) {
            // Устанавливаем начальный выбор на "ВСЁ"
            chipGroup.check(R.id.chipAll);

            // Слушатель изменения выбора чипов
            chipGroup.setOnCheckedStateChangeListener(new ChipGroup.OnCheckedStateChangeListener() {
                @Override
                public void onCheckedChanged(ChipGroup group, List<Integer> checkedIds) {
                    if (checkedIds.isEmpty()) {
                        chipGroup.check(R.id.chipAll);
                        return;
                    }

                    int checkedId = checkedIds.get(0);

                    if (checkedId == R.id.chipAll) {
                        currentCategory = CATEGORY_ALL;
                    } else if (checkedId == R.id.chipSushi) {
                        currentCategory = CATEGORY_SUSHI;
                    } else if (checkedId == R.id.chipRolls) {
                        currentCategory = CATEGORY_ROLLS;
                    } else if (checkedId == R.id.chipDrinks) {
                        currentCategory = CATEGORY_DRINKS;
                    } else if (checkedId == R.id.chipDesserts) {
                        currentCategory = CATEGORY_DESSERTS;
                    }

                    applyFilters();
                }
            });
        }
    }

    private void setupCartButton() {
        btnCart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d("MAIN_ACTIVITY", "Кнопка корзины нажата");

                try {
                    // Создаем Intent для перехода в CartActivity
                    Intent intent = new Intent(MainActivity.this, CartActivity.class);
                    startActivity(intent);

                    Toast.makeText(MainActivity.this,
                            "Переход в корзину",
                            Toast.LENGTH_SHORT).show();

                } catch (Exception e) {
                    Log.e("MAIN_ACTIVITY", "Ошибка: " + e.getMessage());
                    Toast.makeText(MainActivity.this,
                            "Ошибка открытия корзины",
                            Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private void loadProductsAsync() {
        // Показываем индикатор загрузки
        runOnUiThread(() -> {
            if (progressBar != null) {
                progressBar.setVisibility(View.VISIBLE);
            }
        });

        // Загружаем в фоновом потоке
        executorService.execute(() -> {
            try {
                Retrofit retrofit = new Retrofit.Builder()
                        .baseUrl("https://raw.githubusercontent.com/")
                        .addConverterFactory(GsonConverterFactory.create())
                        .build();

                ApiService apiService = retrofit.create(ApiService.class);
                Call<List<Product>> call = apiService.getProducts();

                call.enqueue(new Callback<List<Product>>() {
                    @Override
                    public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                        runOnUiThread(() -> {
                            if (progressBar != null) {
                                progressBar.setVisibility(View.GONE);
                            }
                        });

                        if (response.isSuccessful() && response.body() != null) {
                            allProducts.clear();
                            allProducts.addAll(response.body());

                            Log.d("API_TEST", "Загружено товаров: " + allProducts.size());

                            // Применяем фильтры в UI потоке
                            runOnUiThread(() -> {
                                applyFilters();
                                Toast.makeText(MainActivity.this,
                                        "Загружено " + allProducts.size() + " товаров",
                                        Toast.LENGTH_SHORT).show();
                            });
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Product>> call, Throwable t) {
                        runOnUiThread(() -> {
                            if (progressBar != null) {
                                progressBar.setVisibility(View.GONE);
                            }
                            Log.e("API_TEST", "Ошибка загрузки: " + t.getMessage());
                            Toast.makeText(MainActivity.this,
                                    "Ошибка загрузки меню",
                                    Toast.LENGTH_SHORT).show();
                        });
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (progressBar != null) {
                        progressBar.setVisibility(View.GONE);
                    }
                    Log.e("API_TEST", "Исключение: " + e.getMessage());
                });
            }
        });
    }

    private void applyFilters() {
        // Фильтруем в фоновом потоке для скорости
        executorService.execute(() -> {
            List<Product> tempFiltered = new ArrayList<>();

            for (Product product : allProducts) {
                boolean matchesCategory = true;
                boolean matchesSearch = true;

                // Фильтрация по категории
                if (!currentCategory.equals(CATEGORY_ALL)) {
                    String productCategory = product.getCategory() != null ?
                            product.getCategory().toLowerCase() : "";
                    matchesCategory = productCategory.contains(currentCategory);
                }

                // Фильтрация по поисковому запросу
                if (!currentSearchQuery.isEmpty()) {
                    String productTitle = product.getTitle() != null ?
                            product.getTitle().toLowerCase() : "";
                    String productDescription = product.getDescription() != null ?
                            product.getDescription().toLowerCase() : "";

                    matchesSearch = productTitle.contains(currentSearchQuery) ||
                            productDescription.contains(currentSearchQuery);
                }

                if (matchesCategory && matchesSearch) {
                    tempFiltered.add(product);
                }
            }

            // Обновляем UI в главном потоке
            runOnUiThread(() -> {
                filteredProducts.clear();
                filteredProducts.addAll(tempFiltered);
                adapter.notifyDataSetChanged();

                if (filteredProducts.isEmpty() && !allProducts.isEmpty()) {
                    Toast.makeText(MainActivity.this,
                            "Товары не найдены",
                            Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void updateCartBadge() {
        if (cartBadge != null) {
            int cartCount = CartManager.getInstance().getTotalItems();
            if (cartCount > 0) {
                cartBadge.setVisibility(View.VISIBLE);
                cartBadge.setText(String.valueOf(cartCount));
            } else {
                cartBadge.setVisibility(View.GONE);
            }
        }
    }

    @Override
    public void onCartUpdated() {
        runOnUiThread(this::updateCartBadge);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Отписываемся от слушателя
        CartManager.getInstance().removeListener(this);

        // Останавливаем пул потоков
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }
}