package com.example.aplikasiloginmodern;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.aplikasiloginmodern.api.ApiClient;
import com.example.aplikasiloginmodern.databinding.ActivityAddBookBinding;
import com.example.aplikasiloginmodern.models.SingleBookResponse;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddBookActivity extends AppCompatActivity {

    private ActivityAddBookBinding binding;
    private File selectedImageFile;
    private boolean isEditMode = false;
    private Buku bukuToEdit;

    // Daftar Kategori Dummy
    private final String[] categories = {"Fiksi", "Non-Fiksi", "Edukasi", "Sejarah", "Teknologi", "Novel", "Komik"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddBookBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Setup Dropdown Kategori
        setupCategoryDropdown();

        if (getIntent().hasExtra("IS_EDIT_MODE")) {
            isEditMode = true;
            if (getIntent().hasExtra("EXTRA_BOOK")) {
                bukuToEdit = (Buku) getIntent().getSerializableExtra("EXTRA_BOOK");
            }
            if (bukuToEdit != null) {
                setupEditMode();
            }
        }

        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnPilihGambar.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            imagePickerLauncher.launch(intent);
        });

        binding.btnSimpan.setOnClickListener(v -> {
            if (isEditMode) updateBook();
            else saveBook();
        });
    }

    private void setupCategoryDropdown() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, categories);
        binding.etKategori.setAdapter(adapter);

        // Set default jika kosong
        if (binding.etKategori.getText().toString().isEmpty()) {
            binding.etKategori.setText(categories[0], false);
        }
    }

    private void setupEditMode() {
        binding.tvHeader.setText("Edit Buku");
        binding.btnSimpan.setText("Update Buku");

        binding.etJudul.setText(bukuToEdit.getJudul());
        binding.etPenulis.setText(bukuToEdit.getPenulis());

        // Set Kategori (jika ada, jika null pakai default 'Fiksi')
        String existingCategory = bukuToEdit.getKategori();
        binding.etKategori.setText(existingCategory != null ? existingCategory : "Fiksi", false);

        binding.etTahun.setText(String.valueOf(bukuToEdit.getTahun()));
        binding.etPenerbit.setText(bukuToEdit.getPenerbit());
        binding.etDeskripsi.setText(bukuToEdit.getDeskripsi());

        if (bukuToEdit.getSampul() != null && !bukuToEdit.getSampul().isEmpty()) {
            Glide.with(this)
                    .load(bukuToEdit.getSampul())
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(binding.imgPreview);
        }
    }

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        binding.imgPreview.setImageURI(uri);
                        try {
                            selectedImageFile = getFileFromUri(uri);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
    );

    private void saveBook() {
        String judul = binding.etJudul.getText().toString().trim();
        String penulis = binding.etPenulis.getText().toString().trim();
        // Ambil nilai kategori dari Dropdown
        String kategori = binding.etKategori.getText().toString().trim();
        String tahun = binding.etTahun.getText().toString().trim();
        String penerbit = binding.etPenerbit.getText().toString().trim();
        String deskripsi = binding.etDeskripsi.getText().toString().trim();

        if (TextUtils.isEmpty(judul) || TextUtils.isEmpty(penulis)) {
            Toast.makeText(this, "Judul dan Penulis wajib diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        // Siapkan RequestBody
        RequestBody rbTitle = RequestBody.create(MediaType.parse("text/plain"), judul);
        RequestBody rbAuthor = RequestBody.create(MediaType.parse("text/plain"), penulis);
        RequestBody rbCategory = RequestBody.create(MediaType.parse("text/plain"), kategori); // INI YANG BARU
        RequestBody rbYear = RequestBody.create(MediaType.parse("text/plain"), tahun);
        RequestBody rbPublisher = RequestBody.create(MediaType.parse("text/plain"), penerbit);
        RequestBody rbDescription = RequestBody.create(MediaType.parse("text/plain"), deskripsi);

        MultipartBody.Part bodyImage = null;
        if (selectedImageFile != null) {
            RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), selectedImageFile);
            bodyImage = MultipartBody.Part.createFormData("cover_image", selectedImageFile.getName(), requestFile);
        }

        binding.btnSimpan.setEnabled(false);
        binding.btnSimpan.setText("Menyimpan...");

        // Kirim kategori ke API (backend akan mengabaikannya jika belum support)
        ApiClient.getClient(this).addBook(rbTitle, rbAuthor, rbCategory, rbYear, rbPublisher, rbDescription, bodyImage)
                .enqueue(new Callback<SingleBookResponse>() {
                    @Override
                    public void onResponse(Call<SingleBookResponse> call, Response<SingleBookResponse> response) {
                        binding.btnSimpan.setEnabled(true);
                        binding.btnSimpan.setText("Simpan Buku");
                        if (response.isSuccessful()) {
                            Toast.makeText(AddBookActivity.this, "Buku Berhasil Disimpan", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(AddBookActivity.this, "Gagal: " + response.code(), Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<SingleBookResponse> call, Throwable t) {
                        binding.btnSimpan.setEnabled(true);
                        binding.btnSimpan.setText("Simpan Buku");
                        Toast.makeText(AddBookActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void updateBook() {
        String judul = binding.etJudul.getText().toString().trim();
        String penulis = binding.etPenulis.getText().toString().trim();
        String kategori = binding.etKategori.getText().toString().trim(); // Ambil kategori
        String tahun = binding.etTahun.getText().toString().trim();
        String penerbit = binding.etPenerbit.getText().toString().trim();
        String deskripsi = binding.etDeskripsi.getText().toString().trim();

        RequestBody rbTitle = RequestBody.create(MediaType.parse("text/plain"), judul);
        RequestBody rbAuthor = RequestBody.create(MediaType.parse("text/plain"), penulis);
        RequestBody rbCategory = RequestBody.create(MediaType.parse("text/plain"), kategori); // INI BARU
        RequestBody rbYear = RequestBody.create(MediaType.parse("text/plain"), tahun);
        RequestBody rbPublisher = RequestBody.create(MediaType.parse("text/plain"), penerbit);
        RequestBody rbDescription = RequestBody.create(MediaType.parse("text/plain"), deskripsi);
        RequestBody rbMethod = RequestBody.create(MediaType.parse("text/plain"), "PUT");

        MultipartBody.Part bodyImage = null;
        if (selectedImageFile != null) {
            RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), selectedImageFile);
            bodyImage = MultipartBody.Part.createFormData("cover_image", selectedImageFile.getName(), requestFile);
        }

        binding.btnSimpan.setEnabled(false);
        binding.btnSimpan.setText("Updating...");

        // Panggil updateBook dengan kategori
        ApiClient.getClient(this).updateBook(
                bukuToEdit.getId(), rbMethod, rbTitle, rbAuthor, rbCategory, rbYear, rbPublisher, rbDescription, bodyImage
        ).enqueue(new Callback<SingleBookResponse>() {
            @Override
            public void onResponse(Call<SingleBookResponse> call, Response<SingleBookResponse> response) {
                binding.btnSimpan.setEnabled(true);
                binding.btnSimpan.setText("Update Buku");

                if(response.isSuccessful()){
                    Toast.makeText(AddBookActivity.this, "Update Berhasil", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(AddBookActivity.this, "Gagal Update: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<SingleBookResponse> call, Throwable t) {
                binding.btnSimpan.setEnabled(true);
                binding.btnSimpan.setText("Update Buku");
                Toast.makeText(AddBookActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private File getFileFromUri(Uri uri) throws Exception {
        InputStream inputStream = getContentResolver().openInputStream(uri);
        File tempFile = new File(getCacheDir(), "temp_image_" + System.currentTimeMillis() + ".jpg");
        OutputStream outputStream = new FileOutputStream(tempFile);
        byte[] buffer = new byte[1024];
        int length;
        while ((length = inputStream.read(buffer)) > 0) outputStream.write(buffer, 0, length);
        outputStream.close(); inputStream.close();
        return tempFile;
    }
}