package com.example.fitmeapp.MainActivity.Helpers;

import static java.lang.Math.abs;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitmeapp.MainActivity.Interfaces.WorkoutItemSwipeListener;

public class WorkoutItemGestureHelper {
    public static <T> void workoutSwipe(
            RecyclerView recyclerView,
            Context context,
            WorkoutItemSwipeListener listener
    ){
        ItemTouchHelper.SimpleCallback callback =
                new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT){

                    @Override
                    public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                        return false;
                    }

                    @Override
                    public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                        int position = viewHolder.getAdapterPosition();
                        if (direction == ItemTouchHelper.LEFT) {
                            listener.onEditSwipe(position);
                        } else if (direction == ItemTouchHelper.RIGHT) {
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
                        int itemWidth = itemView.getWidth();
                        float threshold = itemWidth * 0.3f; // 30% of item width

                        if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE) {
                            Paint paint = new Paint();
                            float textSize = 36f;
                            paint.setTextSize(textSize);

                            // Swipe LEFT (negative dX) - EDIT action
                            if (dX < 0) {
                                float absDX = Math.abs(dX);
                                // Draw blue background from left
                                if (absDX >= threshold) {
                                    paint.setColor(Color.parseColor("#2196F3"));
                                    canvas.drawRect(itemView.getRight() + dX, itemView.getTop(),
                                            itemView.getRight(), itemView.getBottom(), paint);

                                    // Draw edit text
                                    paint.setColor(Color.WHITE);
                                    paint.setTextAlign(Paint.Align.CENTER);
                                    float centerX = itemView.getRight() - (absDX / 2);
                                    float centerY = itemView.getTop() + (itemHeight / 2) + (textSize / 3);
                                    canvas.drawText("EDIT", centerX, centerY, paint);
                                }
                            }
                            // Swipe RIGHT (positive dX) - DELETE action
                            else if (dX > 0) {
                                // Draw red background from right
                                if (dX >= threshold) {
                                    paint.setColor(Color.parseColor("#F44336"));
                                    canvas.drawRect(itemView.getLeft(), itemView.getTop(),
                                            itemView.getLeft() + dX, itemView.getBottom(), paint);

                                    // Draw delete text
                                    paint.setColor(Color.WHITE);
                                    paint.setTextAlign(Paint.Align.CENTER);
                                    float centerX = itemView.getLeft() + (dX / 2);
                                    float centerY = itemView.getTop() + (itemHeight / 2) + (textSize / 3);
                                    canvas.drawText("DELETE", centerX, centerY, paint);
                                }
                            }
                        }

                        // Always call super to draw the item on top
                        super.onChildDraw(canvas, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
                    }

                    @Override
                    public float getSwipeThreshold(@NonNull RecyclerView.ViewHolder viewHolder) {
                        return 0.3f; // User must swipe 30% to trigger the action
                    }
                };

        ItemTouchHelper helper = new ItemTouchHelper(callback);
        helper.attachToRecyclerView(recyclerView);
    }
}