package com.example.aplikasiloginmodern;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager.widget.ViewPager;
import com.google.android.material.tabs.TabLayout;

public class WelcomeActivity extends AppCompatActivity {

    private TabLayout tabLayout;
    private ViewPager viewPager;

    // Daftar drawable untuk ikon tab.
    // Anda harus memastikan file ikon ini (misalnya ic_home.xml, ic_explore.xml, ic_account.xml)
    // sudah ada di folder res/drawable proyek Anda.
    private final int[] tabIcons = {
            R.drawable.ic_home,    // Ikon untuk tab pertama (Home)
            R.drawable.ic_search, // Ikon untuk tab kedua (Search/Explore)
            R.drawable.ic_account  // Ikon untuk tab ketiga (Account)
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        tabLayout = findViewById(R.id.tab_layout);
        viewPager = findViewById(R.id.view_pager);

        setupViewPager();
    }

    private void setupViewPager() {
        // Inisialisasi adapter
        ViewPagerAdapter adapter = new ViewPagerAdapter(getSupportFragmentManager());

        // PENTING: Tambahkan fragment dengan teks KOSONG ("") agar TabLayout tidak menampilkan tulisan.
        adapter.addFragment(new HomeFragment(), "");
        adapter.addFragment(new ExploreFragment(), "");
        adapter.addFragment(new AccountFragment(), "");

        // Hubungkan ViewPager dengan adapter
        viewPager.setAdapter(adapter);

        // Hubungkan TabLayout dengan ViewPager
        tabLayout.setupWithViewPager(viewPager);

        // Panggil fungsi untuk mengatur ikon
        setupTabIcons();
    }

    private void setupTabIcons() {
        // Iterasi melalui semua tab dan atur ikonnya
        for (int i = 0; i < tabIcons.length; i++) {
            TabLayout.Tab tab = tabLayout.getTabAt(i);
            if (tab != null) {
                tab.setIcon(tabIcons[i]);
            }
        }
    }
}
