package com.example.fitmeapp.MainActivity.Models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Calendar;

public class Workout implements Serializable {

    public int id;
    private String title;
    private String category;

    private String muscleGroup;
    private List<WorkoutExercises> exercises = new ArrayList<>();
    private Date scheduleDate;
    private String imageUrl;
    private boolean repeatWeekly;
    private Set<Integer> repeatDays;

    private String firebaseId;

    public Workout() {
        this.exercises = new ArrayList<>();
        this.repeatDays = new HashSet<>();
    }

    public Workout(int id, String title, String category, List<WorkoutExercises> exercises, Date scheduleDate, String imageUrl) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.exercises = exercises;
//        this.totalTime = totalTime;
        this.scheduleDate = scheduleDate;
        this.imageUrl = imageUrl;
        this.firebaseId = null;
        this.repeatDays = new HashSet<>();
//        this.equipmentCount = equipmentCount;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFirebaseId() {
        return firebaseId;
    }

    public void setFirebaseId(String firebaseId) {
        this.firebaseId = firebaseId;
    }

    public boolean isToday() {
        Calendar today = Calendar.getInstance();
        int dayOfWeek = today.get(Calendar.DAY_OF_WEEK);

        if (repeatWeekly && repeatDays != null && !repeatDays.isEmpty()) {
            return repeatDays.contains(dayOfWeek);
        }

        if (scheduleDate == null) return false;

        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        Calendar workoutCal = Calendar.getInstance();
        workoutCal.setTime(scheduleDate);
        workoutCal.set(Calendar.HOUR_OF_DAY, 0);
        workoutCal.set(Calendar.MINUTE, 0);
        workoutCal.set(Calendar.SECOND, 0);
        workoutCal.set(Calendar.MILLISECOND, 0);

        return today.getTimeInMillis() == workoutCal.getTimeInMillis();
    }




    // CALCULATE total time from exercises
    public int getTotalTime() {
        if (exercises == null || exercises.isEmpty()) return 0;

        int total = 0;
        for (WorkoutExercises exercise : exercises) {
            // Make sure timePerRep and reps have values
            int timePerRep = exercise.getTimePerRep() > 0 ? exercise.getTimePerRep() : 30; // default 30 seconds
            int reps = exercise.getReps() > 0 ? exercise.getReps() : 10; // default 10 reps
            total += reps * timePerRep;
        }
        return total;
    }

    // CALCULATE equipment count from exercises
    public int getEquipmentCount() {
        if (exercises == null || exercises.isEmpty()) return 0;

        Set<String> uniqueEquipment = new HashSet<>();
        for (WorkoutExercises exercise : exercises) {
            String equipment = exercise.getEquipment();
            if (equipment != null && !equipment.trim().isEmpty() && !equipment.equals("None")) {
                uniqueEquipment.add(equipment.trim());
            }
        }
        return uniqueEquipment.size();
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getMuscleGroup() {
        return muscleGroup;
    }

    public void setMuscleGroup(String muscleGroup) {
        this.muscleGroup = muscleGroup;
    }

    public List<WorkoutExercises> getExercises() {
        return exercises;
    }

    public void setExercises(List<WorkoutExercises> exercises) {
        this.exercises = exercises;
    }


    public Date getScheduleDate() {
        return scheduleDate;
    }

    public void setScheduleDate(Date scheduleDate) {
        this.scheduleDate = scheduleDate;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }


    public Set<Integer> getRepeatDays() {
        return repeatDays;
    }

    public void setRepeatDays(Set<Integer> repeatDays) {
        this.repeatDays = repeatDays;
    }

    public boolean isRepeatWeekly() {
        return repeatWeekly;
    }

    public void setRepeatWeekly(boolean repeatWeekly) {
        this.repeatWeekly = repeatWeekly;
    }
}
