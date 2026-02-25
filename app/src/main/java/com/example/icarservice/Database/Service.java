package com.example.icarservice.Database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;
import androidx.room.Ignore;

@Entity(tableName = "services")
public class Service {
    @PrimaryKey
    public int serviceId;

    @ColumnInfo(name = "serviceName")
    public String serviceName;

    @ColumnInfo(name = "category")
    public String category;

    @ColumnInfo(name = "description")
    public String description;

    @ColumnInfo(name = "estimatedDuration")
    public int estimatedDuration;

    @ColumnInfo(name = "basePrice")
    public double basePrice;

    @ColumnInfo(name = "isActive")
    public boolean isActive;

    @ColumnInfo(name = "lastUpdated")
    public long lastUpdated;

    @ColumnInfo(name = "isSynced")
    public boolean isSynced;

    // Пустой конструктор для Room
    public Service() {
    }

    // Конструктор для тестовых данных
    @Ignore
    public Service(String serviceName, String category, String description,
                   int estimatedDuration, double basePrice) {
        this.serviceName = serviceName;
        this.category = category;
        this.description = description;
        this.estimatedDuration = estimatedDuration;
        this.basePrice = basePrice;
        this.isActive = true;
        this.lastUpdated = System.currentTimeMillis();
        this.isSynced = true;
    }

    // Полный конструктор с сервера
    @Ignore
    public Service(int serviceId, String serviceName, String category,
                   String description, int estimatedDuration,
                   double basePrice, boolean isActive, long lastUpdated) {
        this.serviceId = serviceId;
        this.serviceName = serviceName;
        this.category = category;
        this.description = description;
        this.estimatedDuration = estimatedDuration;
        this.basePrice = basePrice;
        this.isActive = isActive;
        this.lastUpdated = lastUpdated;
        this.isSynced = true;
    }
}