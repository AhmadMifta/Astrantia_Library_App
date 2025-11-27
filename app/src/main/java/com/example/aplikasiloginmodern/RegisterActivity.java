package com.example.aplikasiloginmodern;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.aplikasiloginmodern.databinding.ActivityRegisterBinding;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private AuthViewModel authViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        // Observer Status Register
        authViewModel.getRegistrationStatus().observe(this, isSuccess -> {
            binding.btnRegister.setEnabled(true); // Hidupkan tombol lagi
            if (isSuccess) {
                Toast.makeText(this, "Registrasi Berhasil! Silakan Login.", Toast.LENGTH_SHORT).show();
                finish(); // Kembali ke Login
            } else {
                Toast.makeText(this, "Registrasi Gagal. Cek Logcat untuk detail.", Toast.LENGTH_SHORT).show();
            }
        });

        // Tombol Register
        binding.btnRegister.setOnClickListener(v -> {
            String name = binding.edtName.getText().toString().trim();
            String username = binding.edtUsername.getText().toString().trim();
            String password = binding.edtPassword.getText().toString().trim();
            String confirmPassword = binding.edtConfirmPassword.getText().toString().trim();

            // 1. Validasi Kosong
            if (name.isEmpty() || username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Semua kolom wajib diisi!", Toast.LENGTH_SHORT).show();
                return;
            }

            // 2. Validasi Password Sama
            if (!password.equals(confirmPassword)) {
                binding.layoutConfirmPassword.setError("Password tidak cocok");
                return;
            } else {
                binding.layoutConfirmPassword.setError(null);
            }

            // 3. Validasi Panjang Password
            if (password.length() < 6) {
                binding.layoutPassword.setError("Minimal 6 karakter");
                return;
            } else {
                binding.layoutPassword.setError(null);
            }

            // Kunci tombol agar tidak diklik berkali-kali
            binding.btnRegister.setEnabled(false);

            // Panggil ViewModel
            authViewModel.register(name, username, password);
        });

        // Tombol Pindah ke Login
        binding.btnLogin.setOnClickListener(v -> finish());
    }
}