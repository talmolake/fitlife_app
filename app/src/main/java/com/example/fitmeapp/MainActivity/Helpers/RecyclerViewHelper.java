package com.example.fitmeapp.MainActivity.Helpers;

import android.content.Context;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitmeapp.MainActivity.Interfaces.GestureSwipeHandler;

import java.util.List;

public class RecyclerViewHelper {

    public static <VH extends RecyclerView.ViewHolder, T> void setupRecyclerView(
            RecyclerView recyclerView,
            RecyclerView.Adapter<VH> adapter,
            Context context,
            boolean isVertical,
            int spanCount,
            boolean enableSwipe,
            GestureSwipeHandler<T> swipeHandler
    ) {
        if (spanCount > 1) {
            // Use GridLayoutManager for grid layouts
            recyclerView.setLayoutManager(new GridLayoutManager(context, spanCount));
        } else {
            // Use LinearLayoutManager for list layouts
            recyclerView.setLayoutManager(new LinearLayoutManager(
                    context, isVertical ? RecyclerView.VERTICAL : RecyclerView.HORIZONTAL, false
            ));
        }
                    recyclerView.setAdapter(adapter);

        if (enableSwipe && swipeHandler != null){
            GestureHelper.attachSwipe(recyclerView, context, swipeHandler);
        }
    }
}

