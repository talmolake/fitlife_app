package com.example.fitmeapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.fitmeapp.AuthActivity.MainActivity;
import com.example.fitmeapp.MainActivity.Helpers.ModalHelper;
import com.example.fitmeapp.MainActivity.Interfaces.SearchListener;
import com.example.fitmeapp.SubActivities.ExercisesActivity;
import com.google.firebase.auth.FirebaseAuth;

public class BaseActivity extends AppCompatActivity {
    private EditText searchBar;
    private SearchListener searchListener;

    public void setSearchListener(SearchListener searchListener) {
        this.searchListener = searchListener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_base);

        setupSearchBar();
    }

    private void setupSearchBar() {
        searchBar = findViewById(R.id.search_bar);
        if (searchBar != null) {
            searchBar.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (searchListener != null) {
                        searchListener.onSearch(s.toString());
                    }
                }

                @Override
                public void afterTextChanged(Editable s) { }
            });
        }
    }

    public void setChildLayout(int layoutId){
        FrameLayout container = findViewById(R.id.content_container);
        getLayoutInflater().inflate(layoutId, container, true);
    }

    public void setupBaseToolBar(){
        View menuButton = findViewById(R.id.menu_button);
        View backButton = findViewById(R.id.back_button);

        if (menuButton != null){
            menuButton.setOnClickListener(v -> onMenuButtonClicked());
        }

        if (backButton != null) {
            backButton.setOnClickListener(v -> onBackButtonCLicked());
        }
    }

    public void setupToolbarMode(String mode){
        switch (mode){
            case "full":
                setVisible(R.id.profile_photo, true);
                setVisible(R.id.greeting_text, true);
                setVisible(R.id.search_bar, true);
                setVisible(R.id.menu_button, true);
                setVisible(R.id.back_button, false);
                break;

            case "back_and_menu":
                setVisible(R.id.profile_photo, false);
                setVisible(R.id.greeting_text, false);
                setVisible(R.id.search_bar, false);
                setVisible(R.id.menu_button, true);
                setVisible(R.id.back_button, true);
                break;
        }
    }

    private void setVisible(int viewId, boolean visible) {
        View view = findViewById(viewId);
        if (view !=null){
            view.setVisibility(visible ? View.VISIBLE : View.GONE);
        }
    }

    protected void onMenuButtonClicked() {
        ImageButton menuButton = findViewById(R.id.menu_button);
        if (menuButton == null) return;

        PopupMenu popup = new PopupMenu(this, menuButton);
        popup.getMenuInflater().inflate(R.menu.drawer_menu, popup.getMenu());

        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();

            if (id == R.id.exercises_activity) {
                Toast.makeText(this, "Exercises clicked", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, ExercisesActivity.class);
                startActivity(intent);
                return true;

            } else if (id == R.id.logout) {
                // Show logout confirmation modal instead of directly logging out
                showLogoutConfirmation();
                return true;
            }

            return false;
        });

        popup.show();
    }

    private void showLogoutConfirmation() {
        ModalHelper.showLogoutConfirmation(this, new ModalHelper.LogoutConfirmationListener() {
            @Override
            public void onLogoutConfirmed() {
                logoutUser();
            }
        });
    }

    private void logoutUser() {
        FirebaseAuth.getInstance().signOut();

        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);

        finish();
    }

    private void onBackButtonCLicked() {
        onBackPressed();
    }
}