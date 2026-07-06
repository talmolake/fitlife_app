package com.example.fitmeapp.MainActivity.Interfaces;

import com.example.fitmeapp.MainActivity.Models.Exercise;
import com.example.fitmeapp.MainActivity.Models.WgerexerciseResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Query;

public interface WorkoutApi {
    @GET("exerciseinfo/")
    Call<WgerexerciseResponse> getExercises(
            @Header("Authorization") String apiKey,
            @Query("language") int LangID,
            @Query("status") int status

    );

    @GET("v1/exercises")
    Call<List<Exercise>> getExercisesByType(@Header("X-API-KEY") String apiKey,
                                            @Query("type") String type);

}
