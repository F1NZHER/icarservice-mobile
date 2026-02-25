package com.example.icarservice.Database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;
import androidx.room.Ignore;

@Entity(tableName = "service_stations")
public class ServiceStation {
    @PrimaryKey(autoGenerate = true)
    public int stationId;

    @ColumnInfo(name = "address")
    public String address;

    @ColumnInfo(name = "latitude")
    public double latitude;

    @ColumnInfo(name = "longitude")
    public double longitude;

    @ColumnInfo(name = "isActive")
    public boolean isActive;

    @ColumnInfo(name = "lastUpdated")
    public long lastUpdated;

    // Пустой конструктор для Room
    public ServiceStation() {
    }

    // Конструктор с параметрами - помечаем @Ignore
    @Ignore
    public ServiceStation(String address, double latitude, double longitude) {
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
        this.isActive = true;
        this.lastUpdated = System.currentTimeMillis();
    }

    // Полный конструктор - помечаем @Ignore
    @Ignore
    public ServiceStation(int stationId, String address, double latitude,
                          double longitude, boolean isActive, long lastUpdated) {
        this.stationId = stationId;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
        this.isActive = isActive;
        this.lastUpdated = lastUpdated;
    }
}