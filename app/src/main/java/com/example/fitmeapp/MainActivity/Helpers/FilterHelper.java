package com.example.fitmeapp.MainActivity.Helpers;

import android.graphics.Color;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.example.fitmeapp.R;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Consumer;

public class FilterHelper {

    public static <T> void setupFilterButtons(
            @NonNull LinearLayout container,
            @NonNull String[] titles,
            @NonNull List<T> originalList,
            @NonNull Consumer<List<T>> applyFiltered,
            @NonNull BiPredicate<T, String> filterLogic
    ) {
        container.removeAllViews();

        for (int i = 0; i < titles.length; i++) {
            String title = titles[i];

            MaterialButton button = new MaterialButton(container.getContext());
            button.setText(title);
            button.setTextSize(14);
            button.setAllCaps(false);
            button.setPadding(40, 20, 40, 20);

            button.setBackgroundTintList(null);
            button.setRippleColor(null);

            if (i == 0) {
                button.setBackgroundResource(R.drawable.sv_button_selected_bg);
                button.setElevation(8f);
                button.setTextColor(Color.WHITE);
            } else {
                button.setBackgroundResource(R.drawable.sv_button_bg);
                button.setElevation(0f);
                button.setTextColor(ContextCompat.getColor(container.getContext(), R.color.secondary_500));
            }

            button.setOnClickListener(v -> {
                for (int j = 0; j < container.getChildCount(); j++) {
                    MaterialButton btn = (MaterialButton) container.getChildAt(j);
                    if (btn == button) {
                        btn.setBackgroundResource(R.drawable.sv_button_selected_bg);
                        btn.setElevation(8f);
                        btn.setTextColor(Color.WHITE);
                    } else {
                        btn.setBackgroundResource(R.drawable.sv_button_bg);
                        btn.setElevation(0f);
                        btn.setTextColor(ContextCompat.getColor(container.getContext(), R.color.secondary_500));
                    }
                }

                List<T> filtered = new ArrayList<>();
                for (T item : originalList) {
                    if (filterLogic.test(item, title)) {
                        filtered.add(item);
                    }
                }
                applyFiltered.accept(filtered);
            });

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(10, 0, 10, 0);
            button.setLayoutParams(params);

            container.addView(button);
        }
    }
}