package com.example.aplikasiloginmodern;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.aplikasiloginmodern.api.ApiClient;
import com.example.aplikasiloginmodern.databinding.FragmentAccountBinding;
import com.example.aplikasiloginmodern.models.UserResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AccountFragment extends Fragment {

    private FragmentAccountBinding binding;
    private SharedPreferences prefs;
    private String selectedImageUri = "";

    // Launcher untuk memilih foto dari galeri
    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        selectedImageUri = uri.toString();
                        // Tampilkan foto yang dipilih
                        Glide.with(this).load(uri).circleCrop().into(binding.imgProfile);
                    }
                }
            }
    );

    public AccountFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = FragmentAccountBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        // Gunakan "UserPrefs" agar sinkron dengan HomeFragment
        prefs = requireActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        String token = prefs.getString("access_token", "");

        // 1. Load Data Awal (dari Prefs jika ada, atau API)
        loadLocalData();
        if (!token.isEmpty()) {
            fetchUserProfile(token);
        }

        // 2. Setup Edit Foto
        binding.btnEditPhoto.setOnClickListener(v -> openGallery());

        // 3. Tombol Simpan
        binding.btnSave.setOnClickListener(v -> saveProfileData());

        // 4. Tombol Logout
        binding.btnLogout.setOnClickListener(v -> {
            SharedPreferences.Editor editor = prefs.edit();
            editor.clear();
            editor.apply();

            Intent intent = new Intent(getContext(), MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            Toast.makeText(getContext(), "Berhasil Logout", Toast.LENGTH_SHORT).show();
        });

        return view;
    }

    private void loadLocalData() {
        // Load nama yang tersimpan
        String firstName = prefs.getString("user_firstname", "");
        String lastName = prefs.getString("user_lastname", "");
        String username = prefs.getString("user_username", "");
        String imgUri = prefs.getString("user_image", "");

        if (!firstName.isEmpty()) binding.etFirstname.setText(firstName);
        if (!lastName.isEmpty()) binding.etLastname.setText(lastName);
        if (!username.isEmpty()) binding.etUsername.setText(username);

        if (!imgUri.isEmpty()) {
            selectedImageUri = imgUri;
            Glide.with(this).load(Uri.parse(imgUri)).circleCrop().into(binding.imgProfile);
        }
    }

    private void fetchUserProfile(String token) {
        ApiClient.getClient(getContext()).getProfile().enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UserResponse user = response.body();

                    // Update UI jika field masih kosong (data API)
                    if (binding.etFirstname.getText().toString().isEmpty()) {
                        String fullName = user.name != null ? user.name : "User";
                        String[] parts = fullName.split(" ", 2);
                        binding.etFirstname.setText(parts[0]);
                        if (parts.length > 1) binding.etLastname.setText(parts[1]);
                    }

                    // Username dari API (Read Only)
                    if (user.username != null) {
                        binding.etUsername.setText(user.username);
                        // Simpan username agar persisten
                        prefs.edit().putString("user_username", user.username).apply();
                    }
                }
            }

            @Override
            public void onFailure(Call<UserResponse> call, Throwable t) {
                // Ignore error, use local data
            }
        });
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }

    private void saveProfileData() {
        String firstName = binding.etFirstname.getText().toString().trim();
        String lastName = binding.etLastname.getText().toString().trim();

        if (firstName.isEmpty()) {
            Toast.makeText(getContext(), "Nama depan tidak boleh kosong", Toast.LENGTH_SHORT).show();
            return;
        }

        // Simpan ke SharedPreferences (Sumber kebenaran untuk Home)
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("user_firstname", firstName);
        editor.putString("user_lastname", lastName);

        // Simpan Nama Lengkap untuk HomeFragment
        String fullName = firstName + " " + lastName;
        editor.putString("user_fullname", fullName); // Kunci ini dibaca HomeFragment

        if (!selectedImageUri.isEmpty()) {
            editor.putString("user_image", selectedImageUri);

            // PENTING: Persist permission agar bisa dibaca setelah restart (khusus URI)
            try {
                requireActivity().getContentResolver().takePersistableUriPermission(
                        Uri.parse(selectedImageUri),
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                );
            } catch (Exception e) {
                // Ignore if not supported on older versions
            }
        }

        editor.apply();
        Toast.makeText(getContext(), "Profil tersimpan!", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}