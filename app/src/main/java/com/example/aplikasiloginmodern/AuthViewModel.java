package com.example.aplikasiloginmodern;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.aplikasiloginmodern.api.ApiClient;
import com.example.aplikasiloginmodern.api.ApiService;
import com.example.aplikasiloginmodern.models.LoginResponse;
import com.example.aplikasiloginmodern.models.RegisterRequest;
import com.example.aplikasiloginmodern.models.RegisterResponse;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthViewModel extends AndroidViewModel {

    private MutableLiveData<Boolean> loginStatus = new MutableLiveData<>();
    private MutableLiveData<Boolean> registrationStatus = new MutableLiveData<>();
    private ApiService apiService;

    public AuthViewModel(@NonNull Application application) {
        super(application);

        // --- PERBAIKAN DI SINI ---
        // Kita langsung panggil getClient() karena dia sudah mengembalikan ApiService
        apiService = ApiClient.getClient(application);
    }

    public LiveData<Boolean> getLoginStatus() { return loginStatus; }
    public LiveData<Boolean> getRegistrationStatus() { return registrationStatus; }

    // === LOGIN ===
    public void login(String username, String password) {
        Log.d("API_DEBUG", "Mencoba Login: " + username);

        apiService.login(username, password).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    saveToken(response.body().accessToken, username);
                    loginStatus.setValue(true);
                } else {
                    Log.e("API_ERROR", "Login Gagal: " + response.code());
                    loginStatus.setValue(false);
                }
            }
            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Log.e("API_ERROR", "Koneksi Login Error: " + t.getMessage());
                loginStatus.setValue(false);
            }
        });
    }

    // === REGISTER ===
    public void register(String name, String username, String password) {
        Log.d("API_DEBUG", "Mencoba Register: " + username);

        // 1. Buat Object Request JSON
        RegisterRequest request = new RegisterRequest(name, username, password);

        // 2. Kirim Object tersebut
        apiService.register(request).enqueue(new Callback<RegisterResponse>() {
            @Override
            public void onResponse(Call<RegisterResponse> call, Response<RegisterResponse> response) {
                if (response.isSuccessful()) {
                    Log.d("API_DEBUG", "Register Sukses");
                    registrationStatus.setValue(true);
                } else {
                    try {
                        String errorBody = response.errorBody() != null ? response.errorBody().string() : "Unknown";
                        Log.e("API_ERROR", "Register Gagal (" + response.code() + "): " + errorBody);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    registrationStatus.setValue(false);
                }
            }
            @Override
            public void onFailure(Call<RegisterResponse> call, Throwable t) {
                Log.e("API_ERROR", "Koneksi Register Error: " + t.getMessage());
                registrationStatus.setValue(false);
            }
        });
    }

    private void saveToken(String token, String username) {
        SharedPreferences prefs = getApplication().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        prefs.edit()
                .putString("access_token", token)
                .putString("username", username)
                .apply();
    }
}