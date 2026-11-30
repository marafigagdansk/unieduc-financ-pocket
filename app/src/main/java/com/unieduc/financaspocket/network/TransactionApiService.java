package com.unieduc.financaspocket.network;

import com.unieduc.financaspocket.model.Transaction;
import com.unieduc.financaspocket.model.TransactionRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface TransactionApiService {

    @GET("api/transactions")
    Call<List<Transaction>> fetchAll();

    @GET("api/transactions/{id}")
    Call<Transaction> fetchById(@Path("id") String id);

    @POST("api/transactions")
    Call<Transaction> create(@Body TransactionRequest request);

    @PUT("api/transactions/{id}")
    Call<Transaction> update(@Path("id") String id, @Body TransactionRequest request);

    @DELETE("api/transactions/{id}")
    Call<Void> remove(@Path("id") String id);

    @POST("api/transactions/reset")
    Call<List<Transaction>> resetToSeed();
}
