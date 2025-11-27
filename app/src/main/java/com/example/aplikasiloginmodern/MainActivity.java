package com.example.aplikasiloginmodern;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.aplikasiloginmodern.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private AuthViewModel authViewModel;
    private boolean isLoginAttempted = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        // --- OBSERVER STATUS LOGIN ---
        authViewModel.getLoginStatus().observe(this, isSuccess -> {
            if (isSuccess) {
                Toast.makeText(this, "Login Berhasil!", Toast.LENGTH_SHORT).show();

                // HAPUS bagian SharedPreferences di sini.
                // Biarkan AuthViewModel yang mengurus penyimpanan Token & Username.

                // Cukup pindah halaman saja
                Intent intent = new Intent(MainActivity.this, WelcomeActivity.class);
                // Kita tidak perlu putExtra username lagi karena sudah disimpan di Session,
                // tapi jika WelcomeActivity butuh, tidak apa-apa dibiarkan.
                intent.putExtra("USERNAME", binding.edtUsername.getText().toString().trim());
                startActivity(intent);
                finish();
            } else {
                if (isLoginAttempted) {
                    Toast.makeText(this, "Username atau Password Salah", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // --- TOMBOL LOGIN ---
        binding.btnLogin.setOnClickListener(v -> {
            String username = binding.edtUsername.getText().toString().trim();
            String password = binding.edtPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Harap isi semua kolom", Toast.LENGTH_SHORT).show();
                return;
            }

            isLoginAttempted = true;

            // Panggil fungsi login di ViewModel
            // ViewModel akan otomatis menyimpan Token & Username ke "UserSession" jika berhasil
            authViewModel.login(username, password);
        });

        // --- TOMBOL REGISTER ---
        binding.btnRegister.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }
}