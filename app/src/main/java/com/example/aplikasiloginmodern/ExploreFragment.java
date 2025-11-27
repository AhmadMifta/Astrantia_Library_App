package com.example.aplikasiloginmodern;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.aplikasiloginmodern.ListBukuAdapter;
import com.example.aplikasiloginmodern.api.ApiClient;
import com.example.aplikasiloginmodern.databinding.FragmentExploreBinding;
import com.example.aplikasiloginmodern.models.BookResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ExploreFragment extends Fragment {

    private FragmentExploreBinding binding;
    private ListBukuAdapter adapter;
    private List<Buku> allBooks = new ArrayList<>();

    // Default mode pencarian
    private String searchMode = "ALL";

    public ExploreFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentExploreBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        // 1. Setup RecyclerView Grid
        binding.rvExplore.setLayoutManager(new GridLayoutManager(getContext(), 2));
        binding.rvExplore.setHasFixedSize(true);

        // Inisialisasi Adapter
        adapter = new ListBukuAdapter(getContext(), allBooks);
        binding.rvExplore.setAdapter(adapter);

        // 2. Setup Tombol Tambah
        binding.fabAddBook.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), AddBookActivity.class);
            startActivity(intent);
        });

        // 3. Setup Pencarian & Filter
        setupSearchTypeButtons();
        setupSearchInput();

        // setupLihatSemua() DIHAPUS

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        fetchBooksFromApi();
    }

    private void setupSearchTypeButtons() {
        binding.btnAll.setOnClickListener(v -> changeSearchMode("ALL", binding.btnAll));
        binding.btnTitle.setOnClickListener(v -> changeSearchMode("TITLE", binding.btnTitle));
        binding.btnAuthor.setOnClickListener(v -> changeSearchMode("AUTHOR", binding.btnAuthor));
    }

    private void changeSearchMode(String mode, AppCompatButton selectedBtn) {
        this.searchMode = mode;

        // Reset Style semua tombol
        resetButtonStyle(binding.btnAll);
        resetButtonStyle(binding.btnTitle);
        resetButtonStyle(binding.btnAuthor);

        // Set Style tombol aktif
        selectedBtn.setBackgroundResource(R.drawable.bg_button_active);
        selectedBtn.setTextColor(Color.parseColor("#004D40")); // Hijau

        // Trigger filter ulang dengan mode baru
        filter(binding.edtSearch.getText().toString());
    }

    private void resetButtonStyle(AppCompatButton btn) {
        btn.setBackgroundResource(R.drawable.bg_button_rounded);
        btn.setTextColor(Color.BLACK);
    }

    private void setupSearchInput() {
        binding.edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filter(String text) {
        List<Buku> filteredList = new ArrayList<>();
        String query = text.toLowerCase();

        for (Buku item : allBooks) {
            boolean matches = false;

            String title = item.getJudul() != null ? item.getJudul().toLowerCase() : "";
            String author = item.getPenulis() != null ? item.getPenulis().toLowerCase() : "";

            switch (searchMode) {
                case "TITLE":
                    if (title.contains(query)) matches = true;
                    break;
                case "AUTHOR":
                    if (author.contains(query)) matches = true;
                    break;
                case "ALL":
                default:
                    if (title.contains(query) || author.contains(query)) matches = true;
                    break;
            }

            if (matches) {
                filteredList.add(item);
            }
        }

        ListBukuAdapter filterAdapter = new ListBukuAdapter(getContext(), filteredList);
        binding.rvExplore.setAdapter(filterAdapter);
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
                    adapter.notifyDataSetChanged();

                    // Jika ada text pencarian, filter ulang data baru
                    if (!binding.edtSearch.getText().toString().isEmpty()) {
                        filter(binding.edtSearch.getText().toString());
                    } else {
                        binding.rvExplore.setAdapter(adapter);
                    }
                }
            }

            @Override
            public void onFailure(Call<BookResponse> call, Throwable t) {
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}