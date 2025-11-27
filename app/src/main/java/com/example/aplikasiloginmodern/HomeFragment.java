package com.example.aplikasiloginmodern;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.aplikasiloginmodern.ListBukuAdapter;
import com.example.aplikasiloginmodern.R;
import com.example.aplikasiloginmodern.api.ApiClient;
import com.example.aplikasiloginmodern.models.BookResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    private RecyclerView rvBukuTerbaru;
    private RecyclerView rvBukuFiksiGrid;

    private List<Buku> allBooks = new ArrayList<>();
    private List<Buku> displayedBooks = new ArrayList<>();
    private List<Buku> fiksiBooks = new ArrayList<>();

    private ListBukuAdapter adapterTerbaru;
    private ListBukuAdapter adapterFiksiGrid;

    // UI Header
    private TextView tvGreeting;
    private ImageView imgProfile;

    // Filter UI
    private TextView tvAll, tvRomance, tvHistory, tvFiction;
    private String currentCategory = "Semua";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // 1. Inisialisasi UI Header
        tvGreeting = view.findViewById(R.id.tv_greeting_name); // Pastikan ID ini ada di XML
        imgProfile = view.findViewById(R.id.img_profile);

        // 2. Setup RecyclerView
        rvBukuTerbaru = view.findViewById(R.id.rv_buku_terbaru);
        rvBukuTerbaru.setHasFixedSize(true);
        rvBukuTerbaru.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));

        adapterTerbaru = new ListBukuAdapter(getContext(), displayedBooks);
        rvBukuTerbaru.setAdapter(adapterTerbaru);

        rvBukuFiksiGrid = view.findViewById(R.id.rv_buku_fiksi_grid);
        rvBukuFiksiGrid.setHasFixedSize(true);
        rvBukuFiksiGrid.setLayoutManager(new GridLayoutManager(getContext(), 2));

        adapterFiksiGrid = new ListBukuAdapter(getContext(), fiksiBooks);
        rvBukuFiksiGrid.setAdapter(adapterFiksiGrid);

        // 3. Setup Filter
        tvAll = view.findViewById(R.id.tv_filter_all);
        tvRomance = view.findViewById(R.id.tv_filter_romance);
        tvHistory = view.findViewById(R.id.tv_filter_history);
        tvFiction = view.findViewById(R.id.tv_filter_fiction);

        setupFilterListener();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Update Data Buku
        fetchBooksFromApi();
        // Update Data Profil (Nama & Foto)
        updateUserInfo();
    }

    private void updateUserInfo() {
        SharedPreferences prefs = requireActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);

        // Ambil nama yang disimpan dari AccountFragment
        String fullName = prefs.getString("user_fullname", "");

        // Jika belum ada di prefs, pakai default "Richard" atau "User"
        if (fullName.isEmpty()) {
            tvGreeting.setText("Hai, Richard");
        } else {
            tvGreeting.setText("Hai, " + fullName);
        }

        // Ambil Foto
        String imageUri = prefs.getString("user_image", "");
        if (!imageUri.isEmpty()) {
            try {
                Glide.with(this)
                        .load(Uri.parse(imageUri))
                        .circleCrop()
                        .placeholder(R.drawable.app)
                        .error(R.drawable.app)
                        .into(imgProfile);
            } catch (Exception e) {
                // Handle error loading image
            }
        }
    }

    private void setupFilterListener() {
        View.OnClickListener listener = v -> {
            TextView clicked = (TextView) v;
            String category = clicked.getText().toString();
            updateFilterUI(clicked);
            filterMainList(category);
        };

        tvAll.setOnClickListener(listener);
        tvRomance.setOnClickListener(listener);
        tvHistory.setOnClickListener(listener);
        tvFiction.setOnClickListener(listener);
    }

    private void updateFilterUI(TextView selected) {
        resetButtonStyle(tvAll);
        resetButtonStyle(tvRomance);
        resetButtonStyle(tvHistory);
        resetButtonStyle(tvFiction);

        selected.setBackgroundResource(R.drawable.bg_chip_active);
        selected.setTextColor(Color.parseColor("#00695C"));
    }

    private void resetButtonStyle(TextView tv) {
        tv.setBackgroundResource(R.drawable.bg_chip_inactive);
        tv.setTextColor(Color.parseColor("#333333"));
    }

    private void filterMainList(String category) {
        currentCategory = category;
        displayedBooks.clear();

        if (category.equalsIgnoreCase("Semua")) {
            displayedBooks.addAll(allBooks);
        } else {
            for (Buku buku : allBooks) {
                if (buku.getKategori() != null && buku.getKategori().equalsIgnoreCase(category)) {
                    displayedBooks.add(buku);
                }
            }
        }
        adapterTerbaru.notifyDataSetChanged();
    }

    private void fetchBooksFromApi() {
        if (getActivity() == null) return;

        SharedPreferences prefs = requireActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        String token = prefs.getString("access_token", "");

        if (token.isEmpty()) return;

        ApiClient.getClient(getContext()).getAllBooks("Bearer " + token).enqueue(new Callback<BookResponse>() {
            @Override
            public void onResponse(Call<BookResponse> call, Response<BookResponse> response) {
                if (getActivity() == null) return;

                if (response.isSuccessful() && response.body() != null) {
                    allBooks.clear();
                    if (response.body().getData() != null) {
                        allBooks.addAll(response.body().getData());
                    }

                    filterMainList(currentCategory);

                    fiksiBooks.clear();
                    for (Buku buku : allBooks) {
                        if (buku.getKategori() != null && buku.getKategori().equalsIgnoreCase("Fiksi")) {
                            fiksiBooks.add(buku);
                        }
                    }
                    adapterFiksiGrid.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<BookResponse> call, Throwable t) {
                if (getActivity() != null) {
                    Toast.makeText(getContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}