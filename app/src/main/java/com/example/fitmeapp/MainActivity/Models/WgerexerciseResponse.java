package com.example.fitmeapp.MainActivity.Models;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class WgerexerciseResponse {
    private int count;
    private String next;
    private String previous;

    @SerializedName("results")
    private List<Exercise> results;

    public List<Exercise> getResults() {
        return results;
    }

    public void setResults(List<Exercise> results) {
        this.results = results;
    }

    public int getCount() {
        return count;
    }

    public String getNext() {
        return next;
    }

    public String getPrevious() {
        return previous;
    }
}
