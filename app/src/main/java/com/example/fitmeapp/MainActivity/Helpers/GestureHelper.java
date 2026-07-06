package com.example.fitmeapp.MainActivity.Helpers;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitmeapp.MainActivity.Interfaces.GestureSwipeHandler;

import java.util.List;

public class GestureHelper {

    public static <T> void attachSwipe(
            RecyclerView recyclerView,
            Context context,
            GestureSwipeHandler<T> listener
    ){
        ItemTouchHelper.SimpleCallback callback =
                new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.RIGHT) {
                    @Override
                    public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                        return false;
                    }

                    @Override
                    public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {

                        int position = viewHolder.getAdapterPosition();
                        listener.onItemSwiped(position);
                        recyclerView.getAdapter().notifyItemChanged(position);

                    }
                    @Override
                    public void onChildDraw(@NonNull Canvas canvas, @NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder,
                                            float x, float y, int actionState, boolean isCurrentlyActive){
                        if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE){
                            View itemView = viewHolder.itemView;
                            Paint paint = new Paint();

                            if(x >0){
                                paint.setColor(Color.parseColor("#4CAF50"));
                                canvas.drawRect(itemView.getLeft(), itemView.getTop(),
                                        x, itemView.getBottom(), paint);
                                paint.setColor(Color.WHITE);
                                paint.setTextSize(40);
                                canvas.drawText("Add to Workout",
                                        itemView.getLeft() + 50,
                                        itemView.getTop() + itemView.getHeight() / 2 + 15,
                                        paint);
                            }
                        }
                        super.onChildDraw(canvas, recyclerView, viewHolder, x,y,actionState, isCurrentlyActive);
                    }
                };

                ItemTouchHelper helper = new ItemTouchHelper(callback);
                    helper.attachToRecyclerView(recyclerView);
    }
}
