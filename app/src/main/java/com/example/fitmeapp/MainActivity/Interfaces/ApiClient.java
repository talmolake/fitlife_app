package com.example.fitmeapp.MainActivity.Interfaces;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    private static final String BaseUrl = "https://api.api-ninjas.com/";
    private  static Retrofit retrofit;

    public static WorkoutApi getWorkoutApi(){
        if (retrofit == null){
            retrofit = new Retrofit.Builder()
                    .baseUrl(BaseUrl)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(WorkoutApi.class);
    }
}
