package com.example.aplikasiloginmodern.api;

import com.example.aplikasiloginmodern.models.BookResponse;
import com.example.aplikasiloginmodern.models.LoginResponse;
import com.example.aplikasiloginmodern.models.RegisterRequest; // Pastikan ini di-import
import com.example.aplikasiloginmodern.models.RegisterResponse;
import com.example.aplikasiloginmodern.models.SingleBookResponse;
import com.example.aplikasiloginmodern.models.UserResponse;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Path;

public interface ApiService {

    // --- AUTHENTICATION ---

    // PERBAIKAN UTAMA: Gunakan @Body, bukan @Field
    @POST("register")
    Call<RegisterResponse> register(@Body RegisterRequest request);

    @FormUrlEncoded
    @POST("login")
    Call<LoginResponse> login(
            @Field("username") String username,
            @Field("password") String password
    );

    @POST("logout")
    Call<Void> logout();

    @GET("user")
    Call<UserResponse> getProfile();

    // --- MANAJEMEN BUKU ---

    @GET("books")
    Call<BookResponse> getAllBooks(@Header("Authorization") String token);

    @GET("books/{id}")
    Call<SingleBookResponse> getBookDetail(@Path("id") int id);

    @Multipart
    @POST("books")
    Call<SingleBookResponse> addBook(
            @Part("title") RequestBody title,
            @Part("author") RequestBody author,
            @Part("category") RequestBody category,
            @Part("year") RequestBody year,
            @Part("publisher") RequestBody publisher,
            @Part("description") RequestBody description,
            @Part MultipartBody.Part cover_image
    );

    @Multipart
    @POST("books/{id}")
    Call<SingleBookResponse> updateBook(
            @Path("id") int id,
            @Part("_method") RequestBody method,
            @Part("title") RequestBody title,
            @Part("author") RequestBody author,
            @Part("category") RequestBody category,
            @Part("year") RequestBody year,
            @Part("publisher") RequestBody publisher,
            @Part("description") RequestBody description,
            @Part MultipartBody.Part cover_image
    );

    @DELETE("books/{id}")
    Call<Void> deleteBook(@Path("id") int id);
}