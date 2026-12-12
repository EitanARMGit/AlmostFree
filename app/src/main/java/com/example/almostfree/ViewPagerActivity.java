package com.example.almostfree;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager2.widget.ViewPager2;

import com.example.almostfree.adapter.ViewPagerAdapter;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class ViewPagerActivity extends AppCompatActivity {

    private ViewPager2 viewPager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_pager);

        Toolbar toolbar = findViewById(R.id.viewPagerToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("מדריך ותצוגת ViewPager2");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        TabLayout tabLayout = findViewById(R.id.tabLayout);
        viewPager = findViewById(R.id.viewPager);

        ViewPagerAdapter adapter = new ViewPagerAdapter(this);
        viewPager.setAdapter(adapter);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText("אודות");
                    break;
                case 1:
                    tab.setText("טיפים");
                    break;
                case 2:
                    tab.setText("צור קשר");
                    break;
            }
        }).attach();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.viewpager_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_about) {
            viewPager.setCurrentItem(0, true);
            new AlertDialog.Builder(this)
                    .setTitle("אודות AlmostFree")
                    .setMessage("אפליקציית AlmostFree מאפשרת קנייה, מכירה וצ'אט ישיר בין משתמשים בצורה פשוטה ובטוחה.")
                    .setPositiveButton("סגור", null)
                    .show();
            return true;
        } else if (id == R.id.menu_tips) {
            viewPager.setCurrentItem(1, true);
            return true;
        } else if (id == R.id.menu_contact) {
            viewPager.setCurrentItem(2, true);
            new AlertDialog.Builder(this)
                    .setTitle("צור קשר")
                    .setMessage("לכל שאלה או דיווח ניתן לפנות לצוות התמיכה בכתובת:\nsupport@almostfree.co.il")
                    .setPositiveButton("סגור", null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
