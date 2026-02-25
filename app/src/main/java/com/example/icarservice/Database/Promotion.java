package com.example.icarservice.Database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;
import androidx.room.Ignore;

@Entity(tableName = "promotions")
public class Promotion {
    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(name = "promotionId")
    public int promotionId;

    @ColumnInfo(name = "title")
    public String title;

    @ColumnInfo(name = "shortDescription")
    public String shortDescription;

    @ColumnInfo(name = "fullDescription")
    public String fullDescription;

    @ColumnInfo(name = "conditions")
    public String conditions;

    @ColumnInfo(name = "emoji")
    public String emoji;

    @ColumnInfo(name = "discountPercent")
    public int discountPercent;

    @ColumnInfo(name = "validUntil")
    public String validUntil;

    @ColumnInfo(name = "isActive")
    public boolean isActive;

    @ColumnInfo(name = "lastUpdated")
    public long lastUpdated;

    // Пустой конструктор для Room
    public Promotion() {
    }

    // Конструктор для тестовых данных
    @Ignore
    public Promotion(String title, String shortDescription, String fullDescription,
                     String conditions, String emoji, int discountPercent, String validUntil) {
        this.title = title;
        this.shortDescription = shortDescription;
        this.fullDescription = fullDescription;
        this.conditions = conditions;
        this.emoji = emoji;
        this.discountPercent = discountPercent;
        this.validUntil = validUntil;
        this.isActive = true;
        this.lastUpdated = System.currentTimeMillis();
    }

    // Полный конструктор с сервера
    @Ignore
    public Promotion(int promotionId, String title, String shortDescription,
                     String fullDescription, String conditions, String emoji,
                     int discountPercent, String validUntil, boolean isActive, long lastUpdated) {
        this.promotionId = promotionId;
        this.title = title;
        this.shortDescription = shortDescription;
        this.fullDescription = fullDescription;
        this.conditions = conditions;
        this.emoji = emoji;
        this.discountPercent = discountPercent;
        this.validUntil = validUntil;
        this.isActive = isActive;
        this.lastUpdated = lastUpdated;
    }
}