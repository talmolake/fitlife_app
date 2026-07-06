package com.example.fitmeapp.MainActivity.Helpers;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class WeekHelper {

    public static List<Calendar> getCurrentWeek() {
        List<Calendar> week = new ArrayList<>();
        Calendar calendar = Calendar.getInstance(); // today
        Calendar startOfWeek = (Calendar) calendar.clone();

        while (startOfWeek.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY) {
            startOfWeek.add(Calendar.DAY_OF_MONTH, -1);
        }

        for (int i = 0; i < 7; i++) {
            week.add((Calendar) startOfWeek.clone());
            startOfWeek.add(Calendar.DAY_OF_MONTH, 1);
        }

        return week;
    }
}
