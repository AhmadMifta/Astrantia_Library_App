package com.example.aplikasiloginmodern;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;

import java.util.List;

public class ListBukuAdapter extends RecyclerView.Adapter<ListBukuAdapter.ViewHolder> {

    private Context context;
    private List<Buku> listBuku;

    public ListBukuAdapter(Context context, List<Buku> listBuku) {
        this.context = context;
        this.listBuku = listBuku;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Pastikan layout yang dipakai adalah item_buku_card.xml yang sudah Anda perbaiki
        View view = LayoutInflater.from(context).inflate(R.layout.item_buku_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Buku buku = listBuku.get(position);

        // 1. Set Judul
        holder.tvTitle.setText(buku.getJudul());

        // 2. Set Genre (Kategori)
        // Pastikan di Buku.java method getKategori() sudah mengembalikan default "Fiksi" jika null
        holder.tvGenre.setText(buku.getKategori());

        // 3. Set Penulis
        holder.tvAuthor.setText(buku.getPenulis());

        // 4. Set Rating (Opsional, jika ada di layout)
        if (holder.tvRating != null) {
            holder.tvRating.setText(String.valueOf(buku.getRating()));
        }

        // 5. Set Gambar Cover
        Glide.with(context)
                .load(buku.getSampul())
                .diskCacheStrategy(DiskCacheStrategy.ALL) // Simpan cache agar hemat kuota
                .placeholder(R.drawable.default_book) // Gambar loading
                .error(R.drawable.default_book)       // Gambar jika error
                .centerCrop()
                .into(holder.imgCover);

        // 6. Klik Item untuk ke Detail
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, DetailBukuActivity.class);
            // Kirim data lengkap agar langsung tampil tanpa loading
            intent.putExtra("EXTRA_ID", buku.getId());
            intent.putExtra("EXTRA_BOOK", buku);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return listBuku.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        // Deklarasi komponen UI
        ImageView imgCover;
        TextView tvTitle, tvAuthor, tvGenre, tvRating;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            // Hubungkan dengan ID di item_buku_card.xml
            imgCover = itemView.findViewById(R.id.img_book_cover);
            tvTitle = itemView.findViewById(R.id.tv_book_title);
            tvGenre = itemView.findViewById(R.id.tv_book_genre);   // Pastikan ID ini ada di XML
            tvAuthor = itemView.findViewById(R.id.tv_book_author); // Pastikan ID ini ada di XML
        }
    }
}