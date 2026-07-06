package com.example.fitmeapp.AuthActivity;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.fitmeapp.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textview.MaterialTextView;

public class WelcomeFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_welcome, container, false);

        MaterialButton loginButton = view.findViewById(R.id.login_btn);
        MaterialTextView signInText =view.findViewById(R.id.sign_in_txt);

        loginButton.setOnClickListener(v ->{
            NavController navController = NavHostFragment.findNavController(this);
            navController.navigate(R.id.welcome_to_login);
        });

        signInText.setOnClickListener(v ->{
            NavController navController =NavHostFragment.findNavController(this);
            navController.navigate(R.id.welcome_to_reg);
        });
        return view;
    }


}