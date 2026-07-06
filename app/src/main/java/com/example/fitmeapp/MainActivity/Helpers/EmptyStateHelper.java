package com.example.fitmeapp.MainActivity.Helpers;

import android.view.View;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;

public class EmptyStateHelper {

    public static void setupEmptyState(RecyclerView recyclerView, TextView emptyView, RecyclerView.Adapter<?> adapter) {

        if (adapter.getItemCount() == 0) {
            recyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
        }

        // auto-listen for updates
        adapter.registerAdapterDataObserver(new RecyclerView.AdapterDataObserver() {
            @Override
            public void onChanged() {
                toggle();
            }
            @Override
            public void onItemRangeInserted(int positionStart, int itemCount) {
                toggle();
            }
            @Override
            public void onItemRangeRemoved(int positionStart, int itemCount) {
                toggle();
            }

            private void toggle() {
                if (adapter.getItemCount() == 0) {
                    recyclerView.setVisibility(View.GONE);
                    emptyView.setVisibility(View.VISIBLE);
                } else {
                    recyclerView.setVisibility(View.VISIBLE);
                    emptyView.setVisibility(View.GONE);
                }
            }
        });
    }
}
