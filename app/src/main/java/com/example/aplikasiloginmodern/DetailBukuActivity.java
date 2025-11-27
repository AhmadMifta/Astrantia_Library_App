package com.example.aplikasiloginmodern;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.aplikasiloginmodern.api.ApiClient;
import com.example.aplikasiloginmodern.databinding.ActivityDetailBukuBinding;
import com.example.aplikasiloginmodern.models.SingleBookResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetailBukuActivity extends AppCompatActivity {

    private ActivityDetailBukuBinding binding;
    private int bookId = 0;
    private Buku currentBook;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDetailBukuBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // --- PERBAIKAN LOGIKA PENERIMAAN DATA ---
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            // 1. Ambil ID (Wajib ada untuk update/delete/fetch)
            if (extras.containsKey("EXTRA_ID")) {
                bookId = extras.getInt("EXTRA_ID");
            }

            // 2. Ambil Object Buku (Agar data langsung tampil tanpa loading)
            // Hapus 'else' agar blok ini TETAP dijalankan
            if (extras.containsKey("EXTRA_BOOK")) {
                currentBook = (Buku) extras.getSerializable("EXTRA_BOOK");
            }

            // 3. Tampilkan data jika ada
            if (currentBook != null) {
                // Jika ID belum ter-set dari EXTRA_ID, ambil dari object
                if (bookId == 0) bookId = currentBook.getId();
                updateUI(currentBook);
            }
        }

        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Tetap fetch data terbaru dari server untuk memastikan data sinkron
        if (bookId != 0) {
            fetchBookDetail();
        }
    }

    private void fetchBookDetail() {
        ApiClient.getClient(this).getBookDetail(bookId).enqueue(new Callback<SingleBookResponse>() {
            @Override
            public void onResponse(Call<SingleBookResponse> call, Response<SingleBookResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Buku bukuTerbaru = response.body().getData();
                    if (bukuTerbaru != null) {
                        currentBook = bukuTerbaru;
                        updateUI(bukuTerbaru);
                    }
                }
            }

            @Override
            public void onFailure(Call<SingleBookResponse> call, Throwable t) {
                // Jika gagal koneksi, data dari Intent tetap tampil (tidak blank)
            }
        });
    }

    private void updateUI(Buku buku) {
        // Data Text
        binding.tvDetailTitle.setText(buku.getJudul());
        binding.tvDetailAuthor.setText(buku.getPenulis());
        binding.tvDetailCategory.setText(buku.getKategori()); // Akan otomatis "Fiksi" jika null (sesuai Buku.java)
        binding.tvDetailYear.setText(String.valueOf(buku.getTahun()));

        // Data Gambar
        if (buku.getSampul() != null && !buku.getSampul().isEmpty()) {
            Glide.with(this)
                    .load(buku.getSampul())
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .placeholder(R.drawable.default_book)
                    .error(R.drawable.default_book)
                    .centerCrop()
                    .into(binding.imgDetailCover);
        } else {
            binding.imgDetailCover.setImageResource(R.drawable.default_book);
        }
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnReadSynopsis.setOnClickListener(v -> {
            if (currentBook != null) {
                Intent intent = new Intent(DetailBukuActivity.this, SinopsisActivity.class);
                intent.putExtra("EXTRA_SYNOPSIS", currentBook.getDeskripsi());
                startActivity(intent);
            }
        });

        if (binding.btnEdit != null) {
            binding.btnEdit.setOnClickListener(v -> {
                if (currentBook != null) {
                    Intent intent = new Intent(this, AddBookActivity.class);
                    intent.putExtra("IS_EDIT_MODE", true);
                    intent.putExtra("EXTRA_BOOK", currentBook);
                    startActivity(intent);
                }
            });
        }

        if (binding.btnDelete != null) {
            binding.btnDelete.setOnClickListener(v -> showDeleteConfirmation());
        }
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Hapus Buku")
                .setMessage("Yakin ingin menghapus buku ini?")
                .setPositiveButton("Hapus", (dialog, which) -> deleteBookFromApi())
                .setNegativeButton("Batal", null)
                .show();
    }

    private void deleteBookFromApi() {
        ApiClient.getClient(this).deleteBook(bookId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(DetailBukuActivity.this, "Buku berhasil dihapus", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(DetailBukuActivity.this, "Gagal menghapus", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(DetailBukuActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}