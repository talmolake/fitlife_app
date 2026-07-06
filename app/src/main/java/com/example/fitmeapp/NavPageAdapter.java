package com.example.fitmeapp;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.fitmeapp.MainActivity.HomeFragment;
import com.example.fitmeapp.MainActivity.ProfileFragment;
import com.example.fitmeapp.MainActivity.ProgressFragment;
import com.example.fitmeapp.MainActivity.WorkoutsFragment;

public class NavPageAdapter extends FragmentStateAdapter {

    public NavPageAdapter(@NonNull FragmentActivity fragmentActivity){
        super(fragmentActivity);


    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position){
            case 0: return new HomeFragment();
            case 1: return new WorkoutsFragment();
            case 2: return new ProgressFragment();
            case 3: return new ProfileFragment();
            default:return new HomeFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 4;
    }
}
