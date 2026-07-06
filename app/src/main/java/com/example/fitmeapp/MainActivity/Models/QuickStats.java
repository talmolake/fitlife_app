package com.example.fitmeapp.MainActivity.Models;

public class QuickStats {
    String goal;
    int stat;
    int icon;


    public QuickStats(String goal, int stat, int icon) {
        this.goal = goal;
        this.stat = stat;
        this.icon = icon;
    }

    public String getGoal() {
        return goal;
    }

    public void setGoal(String goal) {
        this.goal = goal;
    }

    public int getStat() {
        return stat;
    }


    public void setStat(int stat) {
        this.stat = stat;
    }

    public int getIcon() {
        return icon;
    }

    public void setIcon(int icon) {
        this.icon = icon;
    }
}






