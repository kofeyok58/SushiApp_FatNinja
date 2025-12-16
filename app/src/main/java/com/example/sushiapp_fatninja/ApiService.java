package com.example.sushiapp_fatninja;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;

public interface ApiService {

    @GET("kofeyok58/sushi-api/main/products.json")
    Call<List<Product>> getProducts();
}
