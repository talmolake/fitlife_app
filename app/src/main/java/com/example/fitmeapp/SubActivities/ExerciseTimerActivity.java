package com.example.fitmeapp.SubActivities;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import java.util.ArrayList;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.fitmeapp.BaseActivity;
import com.example.fitmeapp.MainActivity.Interfaces.ToolbarModeProvider;
import com.example.fitmeapp.MainActivity.Models.WorkoutExercises;
import com.example.fitmeapp.R;

import java.util.List;
import java.util.Locale;

public class ExerciseTimerActivity extends BaseActivity implements ToolbarModeProvider {


    private List<WorkoutExercises> exercises;
    private int currentExerciseIndex = 0;
    private int currentRep = 1;
    private CountDownTimer timer;
    private boolean isPaused = false;
    private long timeRemaining = 0;

    private TextView exerciseName, repCounter, timerText, exerciseProgress;
    private ProgressBar progressBar;
    private Button pauseResumeBtn, nextBtn;
    private TextView instructionsText;
    private boolean showInstructions = true;
    private boolean isBreak = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setChildLayout(R.layout.activity_exercise_timer);

        String mode = getToolbarMode();
        setupBaseToolBar();
        setupToolbarMode(mode);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.exercise_timer), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Get exercises from intent
        exercises = (List<WorkoutExercises>) getIntent().getSerializableExtra("exercises");
        if (exercises == null) {
            exercises = new ArrayList<>();
        }
        currentExerciseIndex = getIntent().getIntExtra("current_index", 0);
        setupViews();
        startExercise();

    }



    private void setupViews() {
        exerciseName = findViewById(R.id.exercise_name);
        repCounter = findViewById(R.id.rep_counter);
        timerText = findViewById(R.id.timer_text);
        exerciseProgress = findViewById(R.id.exercise_progress);
        progressBar = findViewById(R.id.progress_bar);
        instructionsText = findViewById(R.id.instructions_text);
        pauseResumeBtn = findViewById(R.id.pause_resume_btn);
        nextBtn = findViewById(R.id.next_btn);

        pauseResumeBtn.setOnClickListener(v -> togglePauseResume());
        nextBtn.setOnClickListener(v -> nextRep());

        // Make instructions clickable to expand/collapse
        instructionsText.setOnClickListener(v -> toggleInstructions());
    }

    private void startExercise() {
        if (currentExerciseIndex >= exercises.size()) {
            // All exercises completed
            setResult(RESULT_OK);
            if (currentExerciseIndex >= exercises.size()){
                finishExerciseTimer();
            }
            return;
        }
        WorkoutExercises currentExercise = exercises.get(currentExerciseIndex);
        exerciseName.setText(currentExercise.getName());
        repCounter.setText("Rep " + currentRep + " of " + currentExercise.getReps());
        instructionsText.setText(currentExercise.getInstructions());
        updateProgressUI();

        // Start timer for this rep
        startTimer(currentExercise.getTimePerRep() * 1000L);
    }

    private void startTimer(long duration) {
        if (timer != null) {
            timer.cancel();
    }

        timer = new CountDownTimer(duration, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                if (!isPaused) {
                    timeRemaining = millisUntilFinished;
                    updateTimerText(millisUntilFinished);
                }
            }

            @Override
            public void onFinish() {
                if (!isPaused) {

                    if (isBreak) {
                        // start next actual rep
                        isBreak = false;
                        currentRep++;
                        WorkoutExercises current = exercises.get(currentExerciseIndex);
                        repCounter.setText("Rep " + currentRep + " of " + current.getReps());
                        startExerciseRep();
                    } else {
                        completeRep();
                    }
                }
            }
        }.start();
    }

    private void startExerciseRep() {
        WorkoutExercises current = exercises.get(currentExerciseIndex);
        repCounter.setText("Rep " + currentRep + " of " + current.getReps());
        startTimer(current.getTimePerRep() * 1000L);
    }

    private void updateTimerText(long millisUntilFinished) {
        int seconds = (int) (millisUntilFinished / 1000);
        String time = String.format(Locale.getDefault(), "%02d:%02d", seconds / 60, seconds % 60);
        timerText.setText(time);
    }
    private void completeRep() {
        WorkoutExercises currentExercise = exercises.get(currentExerciseIndex);

        int exerciseProgress = (currentRep * 100) / currentExercise.getReps();
        currentExercise.setProgress(Math.min(exerciseProgress, 100));

        if (currentRep < currentExercise.getReps()) {
            isBreak = true;
            timerText.setText("Break Time");
            repCounter.setText("Break before rep " + (currentRep + 1));
            startTimer(10000);
        } else {
            currentExercise.setProgress(100);
            Log.d("TIMER_DEBUG", "COMPLETED: " + currentExercise.getName() + " at 100%");
            nextExercise();
        }

        updateProgressUI();
    }

    private void nextExercise() {
        currentExerciseIndex++;
        currentRep = 1;

        if (currentExerciseIndex < exercises.size()) {
            startExercise();
        } else {
            finishExerciseTimer();
        }
    }

//    private void startBreakTimer() {
//        timerText.setText("Break Time");
//        repCounter.setText("Rep " + currentRep + " of " +
//                exercises.get(currentExerciseIndex).getReps() + " - Break");
//        startTimer(10000); // 10 second break between reps
//    }

    private void finishExerciseTimer() {
        Intent resultIntent = new Intent();
        resultIntent.putExtra("exercises", new ArrayList<>(exercises)); // send the updated list
        setResult(RESULT_OK, resultIntent);
        finish();
    }


    private void updateProgressUI() {
        int totalExercises = exercises.size();
        int progress = totalExercises == 0 ? 0 : (currentExerciseIndex * 100) / totalExercises;
        exerciseProgress.setText("Exercise " + (currentExerciseIndex + 1) + " of " + totalExercises);
        progressBar.setProgress(progress);
    }

    private void toggleInstructions() {
        if (instructionsText.getMaxLines() == 2) {
            instructionsText.setMaxLines(Integer.MAX_VALUE);
        } else {
            instructionsText.setMaxLines(2);
        }
    }

    private void nextRep() {
        if (timer != null) {
            timer.cancel();
        }
        completeRep();
    }

    private void togglePauseResume() {
        isPaused = !isPaused;
        pauseResumeBtn.setText(isPaused ? "Resume" : "Pause");

        if (isPaused) {
            if (timer != null) {
                timer.cancel();
            }
        } else {
            startTimer(timeRemaining);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();
        }
    }
    @Override
    public String getToolbarMode() {
        return "back_and_menu";
    }
}