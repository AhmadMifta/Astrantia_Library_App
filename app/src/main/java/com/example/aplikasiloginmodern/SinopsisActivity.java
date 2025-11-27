package com.example.aplikasiloginmodern;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SinopsisActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sinopsis);

        ImageButton btnBack = findViewById(R.id.btn_back_sinopsis);
        TextView tvContent = findViewById(R.id.tv_content_sinopsis);

        String text = getIntent().getStringExtra("EXTRA_SYNOPSIS");
        if(text != null && !text.isEmpty()) {
            tvContent.setText(text);
        } else {
            tvContent.setText("Sinopsis tidak tersedia.");
        }

        btnBack.setOnClickListener(v -> finish());
    }
}