package com.example.icarservice.Models;

import android.view.View;

public class AdminMenuItem {
    private String id;
    private String title;
    private String description;
    private int iconResId;
    private View.OnClickListener clickListener;

    public AdminMenuItem(String id, String title, String description,
                         int iconResId, View.OnClickListener clickListener) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.iconResId = iconResId;
        this.clickListener = clickListener;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getIconResId() { return iconResId; }
    public View.OnClickListener getClickListener() { return clickListener; }
}