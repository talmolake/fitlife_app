package com.example.fitmeapp.MainActivity.Models;

public class AchievementsItem {
    private String title;
    private int icon;
    private boolean unlocked;

    public AchievementsItem(String title, int icon, boolean unlocked) {
        this.title = title;
        this.icon = icon;
        this.unlocked = unlocked;
    }

    // Getters
    public String getTitle() { return title; }
    public int getIcon() { return icon; }
    public boolean isUnlocked() { return unlocked; }

    public void setUnlocked(boolean unlocked) {
        this.unlocked = unlocked;
    }
}