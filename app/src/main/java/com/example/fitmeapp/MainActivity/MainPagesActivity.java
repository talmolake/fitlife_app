package com.example.fitmeapp.MainActivity;

import android.os.Bundle;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.example.fitmeapp.BaseActivity;
import com.example.fitmeapp.MainActivity.Helpers.WorkoutManagerHelper;
import com.example.fitmeapp.MainActivity.Interfaces.ToolbarModeProvider;
import com.example.fitmeapp.NavPageAdapter;
import com.example.fitmeapp.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainPagesActivity extends BaseActivity {


    @Override
    protected void onCreate (Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setChildLayout(R.layout.activity_main_pages);

        WorkoutManagerHelper.getInstance().initialize();

        new android.os.Handler().postDelayed(() -> {
            com.example.fitmeapp.MainActivity.Helpers.DatabaseHelper dbHelper =
                    new com.example.fitmeapp.MainActivity.Helpers.DatabaseHelper();
            dbHelper.debugCheckFirestoreConnection();
        }, 2000);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_pages), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ViewPager2 viewPager = findViewById(R.id.viewPager);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_nav);

        NavPageAdapter pageAdapter = new NavPageAdapter(this);
        viewPager.setAdapter(pageAdapter);
        viewPager.setOffscreenPageLimit(4);

//index mapping to sync the bottom nav and scroll function
        int[] navItems ={
                R.id.home_nav,
                R.id.nav_workouts,
                R.id.nav_progress,
                R.id.nav_profile
        };

        bottomNavigationView.setOnItemSelectedListener(menuItem -> {
            for (int i =0; i <navItems.length; i++){
                if (menuItem.getItemId() == navItems[i]){
                    viewPager.setCurrentItem(i, false);
                    return true;
                }
            }
            return false;
        });

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                bottomNavigationView.setSelectedItemId(navItems[position]);
                Fragment currentFragment = getSupportFragmentManager()
                        .findFragmentByTag("f" + position);
                if (currentFragment instanceof ToolbarModeProvider) {
                    String mode = ((ToolbarModeProvider) currentFragment).getToolbarMode();
                    setupBaseToolBar();
                    setupToolbarMode(mode);
                }
                }
        });
    }
}
