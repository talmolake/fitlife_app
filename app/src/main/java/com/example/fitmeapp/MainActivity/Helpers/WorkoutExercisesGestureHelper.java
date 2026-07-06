package com.example.fitmeapp.MainActivity.Helpers;

import static java.lang.Math.abs;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitmeapp.MainActivity.Interfaces.RoutineSwipeListener;

public class WorkoutExercisesGestureHelper  {

    public static <T> void routineSwipe(
            RecyclerView recyclerView,
            Context context,
            RoutineSwipeListener<T> listener
    ){
        ItemTouchHelper.SimpleCallback callback =
                new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.UP | ItemTouchHelper.DOWN){

                    @Override
                    public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                        return false;
                    }

                    @Override
                    public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                        int position = viewHolder.getAdapterPosition();
                        if (direction == ItemTouchHelper.UP) {
                            listener.onEditSwipe(position);
                        } else if (direction == ItemTouchHelper.DOWN) {
                            listener.onDeleteSwipe(position);
                        }
                        recyclerView.getAdapter().notifyItemChanged(position);
                    }

                    @Override
                    public void onChildDraw(@NonNull Canvas canvas, @NonNull RecyclerView recyclerView,
                                            @NonNull RecyclerView.ViewHolder viewHolder,
                                            float dX, float dY, int actionState, boolean isCurrentlyActive) {

                        View itemView = viewHolder.itemView;
                        int itemHeight = itemView.getHeight();
                        float threshold = itemHeight * 0.5f;

                        if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE) {
                            Paint paint = new Paint();
                            float textSize = 36f;
                            paint.setTextSize(textSize);

                            // Swipe UP (negative dY) - EDIT action
                            if (dY < 0) {
                                float absDY = Math.abs(dY);
                                // Draw blue background from top
                                if (absDY >= threshold) {
                                    paint.setColor(Color.parseColor("#2196F3"));
                                    canvas.drawRect(itemView.getLeft(), itemView.getTop(),
                                            itemView.getRight(), itemView.getTop() + abs(dY), paint);

                                    // Draw edit text
                                    paint.setColor(Color.WHITE);
                                    paint.setTextAlign(Paint.Align.CENTER);
                                    float centerX = itemView.getLeft() + (itemView.getWidth() / 2);
                                    float centerY = itemView.getTop() + (abs(dY) / 2) + (textSize / 3);
                                    canvas.drawText("EDIT", centerX, centerY, paint);
                                }
                            }
                            // Swipe DOWN (positive dY) - DELETE action
                            else if (dY > 0) {
                                // Draw red background from bottom
                                if (dY >= threshold) {
                                    paint.setColor(Color.parseColor("#F44336"));
                                    canvas.drawRect(itemView.getLeft(), itemView.getBottom() - dY,
                                            itemView.getRight(), itemView.getBottom(), paint);

                                    // Draw delete text
                                    paint.setColor(Color.WHITE);
                                    paint.setTextAlign(Paint.Align.CENTER);
                                    float centerX = itemView.getLeft() + (itemView.getWidth() / 2);
                                    float centerY = itemView.getBottom() - (dY / 2) + (textSize / 3);
                                    canvas.drawText("DELETE", centerX, centerY, paint);
                                }
                            }
                        }

                        // Always call super to draw the item on top
                        super.onChildDraw(canvas, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
                    }
                    @Override
                    public float getSwipeThreshold(@NonNull RecyclerView.ViewHolder viewHolder) {
                        return 0.5f; // User must swipe 50% to trigger the action
                    }
                };

        ItemTouchHelper helper = new ItemTouchHelper(callback);
        helper.attachToRecyclerView(recyclerView);
    }
}


