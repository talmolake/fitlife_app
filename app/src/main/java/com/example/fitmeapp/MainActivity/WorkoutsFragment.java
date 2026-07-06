package com.example.fitmeapp.MainActivity;

import static com.example.fitmeapp.MainActivity.Helpers.WeekHelper.getCurrentWeek;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitmeapp.BaseActivity;
import com.example.fitmeapp.MainActivity.Adapters.WeekAdapter;
import com.example.fitmeapp.MainActivity.Adapters.WorkoutItemAdapter;
import com.example.fitmeapp.MainActivity.Helpers.ContactHelper;
import com.example.fitmeapp.MainActivity.Helpers.DelegationHelper;
import com.example.fitmeapp.MainActivity.Helpers.EmptyStateHelper;
import com.example.fitmeapp.MainActivity.Helpers.FilterHelper;
import com.example.fitmeapp.MainActivity.Helpers.ModalHelper;
import com.example.fitmeapp.MainActivity.Helpers.PermissionHelper;
import com.example.fitmeapp.MainActivity.Helpers.RecyclerViewHelper;
import com.example.fitmeapp.MainActivity.Helpers.WorkoutItemGestureHelper;
import com.example.fitmeapp.MainActivity.Helpers.WorkoutManagerHelper;
import com.example.fitmeapp.MainActivity.Interfaces.ToolbarModeProvider;
import com.example.fitmeapp.MainActivity.Interfaces.WorkoutItemSwipeListener;
import com.example.fitmeapp.MainActivity.Interfaces.WorkoutOptionListener;
import com.example.fitmeapp.MainActivity.Models.Workout;
import com.example.fitmeapp.R;
import com.example.fitmeapp.SubActivities.ExercisesActivity;
import com.example.fitmeapp.SubActivities.WorkoutDetailsActivity;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class WorkoutsFragment extends Fragment implements ToolbarModeProvider {

    private WorkoutItemAdapter workoutItemAdapter;
    private Workout selectedWorkoutToDelegate;
    private static final int REQUEST_CONTACT_PICK_PERMISSION = 3002;
    private static final int REQUEST_CONTACT_PICK = 3003;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_workouts, container, false);

        // Week selector
        RecyclerView weekRecyclerView = rootView.findViewById(R.id.weekRecyclerView);
        WeekAdapter weekAdapter = new WeekAdapter(getCurrentWeek(), date ->
                Toast.makeText(getContext(), "Selected: " + date.getTime(), Toast.LENGTH_SHORT).show()
        );
        weekRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        weekRecyclerView.setAdapter(weekAdapter);

        // Plan buttons
        LinearLayout plansContainer = rootView.findViewById(R.id.plan_buttons_container);
        String[] planTitles = {"All Workouts", "Today", "Cardio", "Yoga", "Pilates", "HIIT"};

        // Workouts RecyclerView
        RecyclerView workoutsRecycler = rootView.findViewById(R.id.workout_list);
        TextView emptyMessage = rootView.findViewById(R.id.emptyMessage);

        // Adapter uses a copy of the manager list
        workoutItemAdapter = new WorkoutItemAdapter(new ArrayList<>(WorkoutManagerHelper.getInstance().getUserWorkouts()));

        workoutItemAdapter.setOnWorkoutClickListener(summary -> {
            Intent intent = new Intent(getContext(), WorkoutDetailsActivity.class);
            intent.putExtra("extra_workout_summary", summary);
            startActivity(intent);
        });

        RecyclerViewHelper.setupRecyclerView(workoutsRecycler, workoutItemAdapter, getContext(), true, 1, false, null);
        EmptyStateHelper.setupEmptyState(workoutsRecycler, emptyMessage, workoutItemAdapter);

        // Swipe gestures
        WorkoutItemGestureHelper.workoutSwipe(workoutsRecycler, getContext(), new WorkoutItemSwipeListener() {
            @Override
            public void onEditSwipe(int position) {
                List<Workout> currentList = WorkoutManagerHelper.getInstance().getUserWorkouts();
                if (position < 0 || position >= currentList.size()) return;

                Workout workout = currentList.get(position);
                ModalHelper.showEditWorkoutItems(getContext(), workout, position, (updatedWorkout, ignored) -> {
                    WorkoutManagerHelper.getInstance().updateWorkout(updatedWorkout);
                    Toast.makeText(getContext(), "Workout updated!", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onDeleteSwipe(int position) {
                List<Workout> currentList = WorkoutManagerHelper.getInstance().getUserWorkouts();
                if (position < 0 || position >= currentList.size()) return;

                Workout workoutToDelete = currentList.get(position);
                ModalHelper.showDeleteModal(getContext(), workoutToDelete, item -> {
                    WorkoutManagerHelper.getInstance().deleteWorkout(item);
                    Toast.makeText(getContext(), "Workout '" + item.getTitle() + "' deleted!", Toast.LENGTH_SHORT).show();
                });
            }
        });

        // Long press options including delegation
        workoutItemAdapter.setOnWorkoutLongClickListener((workout, position) -> {
            ModalHelper.showWorkoutOptionsModal(getContext(), workout, position, new WorkoutOptionListener() {
                @Override
                public void onEditSelected(Workout workout, int pos) {
                    ModalHelper.showEditWorkoutItems(getContext(), workout, pos, (updatedWorkout, ignored) -> {
                        WorkoutManagerHelper.getInstance().updateWorkout(updatedWorkout);
                        Toast.makeText(getContext(), "Workout updated!", Toast.LENGTH_SHORT).show();
                    });
                }

                @Override
                public void onDeleteSelected(Workout workout, int pos) {
                    ModalHelper.showDeleteModal(getContext(), workout, item -> {
                        WorkoutManagerHelper.getInstance().deleteWorkout(item);
                        Toast.makeText(getContext(), "Workout deleted!", Toast.LENGTH_SHORT).show();
                    });
                }

                @Override
                public void onDelegateSelected(Workout workout, int pos) {
                    selectedWorkoutToDelegate = workout;
                    openContactsPicker();
                }
            });
        });

        // Navigate to ExercisesActivity
        rootView.findViewById(R.id.nav_to_exercises_btn).setOnClickListener(v ->
                startActivity(new Intent(getContext(), ExercisesActivity.class))
        );

        // Filter buttons
        FilterHelper.setupFilterButtons(
                plansContainer,
                planTitles,
                WorkoutManagerHelper.getInstance().getUserWorkouts(),
                filtered -> {
                    workoutItemAdapter.setWorkouts(filtered);
                    workoutItemAdapter.notifyDataSetChanged();
                },
                (workout, title) -> {
                    switch (title) {
                        case "Today":
                            return workout.isToday();
                        case "All Workouts":
                            return true;
                        default:
                            return workout.getCategory() != null && workout.getCategory().equalsIgnoreCase(title);
                    }
                }
        );
        WorkoutManagerHelper.getInstance().addWorkoutChangeListener(workoutListener);

        return rootView;
    }

    //Delegation
    private void openContactsPicker() {
        if (PermissionHelper.hasPermission(getActivity(), android.Manifest.permission.READ_CONTACTS)) {
            startContactPicker();
        } else {
            PermissionHelper.requestPermissions(
                    this,
                    new String[]{android.Manifest.permission.READ_CONTACTS},
                    REQUEST_CONTACT_PICK_PERMISSION
            );
        }
    }

    private void startContactPicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI);
        startActivityForResult(intent, REQUEST_CONTACT_PICK);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CONTACT_PICK && resultCode == Activity.RESULT_OK && data != null) {
            Uri contactUri = data.getData();
            ContactHelper.DelegationContact contact = ContactHelper.getContactFromUri(getContext(), contactUri);

            if (contact == null || contact.phone == null || contact.phone.isEmpty()) {
                Toast.makeText(getContext(), "No phone number found for this contact", Toast.LENGTH_SHORT).show();
                return;
            }

            DelegationHelper.delegateWorkout(getContext(), selectedWorkoutToDelegate, contact);
        }
    }

    private final Runnable workoutListener = () -> {
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                if (workoutItemAdapter != null) {
                    // Always update adapter with latest manager list
                    workoutItemAdapter.setWorkouts(new ArrayList<>(WorkoutManagerHelper.getInstance().getUserWorkouts()));
                    workoutItemAdapter.notifyDataSetChanged();
                }
            });
        }
    };

    @Override
    public void onResume() {
        super.onResume();
        if (workoutItemAdapter != null) {
            workoutItemAdapter.setWorkouts(new ArrayList<>(WorkoutManagerHelper.getInstance().getUserWorkouts()));
            workoutItemAdapter.notifyDataSetChanged();
        }

        ((BaseActivity) requireActivity()).setSearchListener(query -> {
            List<Workout> filteredWorkouts = com.example.fitmeapp.MainActivity.Helpers.SearchHelper.search(
                    WorkoutManagerHelper.getInstance().getUserWorkouts(),
                    query,
                    workout -> workout.getTitle()
            );

            workoutItemAdapter.setWorkouts(filteredWorkouts);
            workoutItemAdapter.notifyDataSetChanged();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        WorkoutManagerHelper.getInstance().removeWorkoutChangeListener(workoutListener);
    }

    @Override
    public String getToolbarMode() {
        return "full";
    }
}
