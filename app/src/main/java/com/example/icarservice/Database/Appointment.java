package com.example.icarservice.Database;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;
import androidx.room.Index;

@Entity(
        tableName = "appointments",
        foreignKeys = {
                @ForeignKey(
                        entity = User.class,
                        parentColumns = "uid",
                        childColumns = "userId",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = Car.class,
                        parentColumns = "carId",
                        childColumns = "carId",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = ServiceStation.class,
                        parentColumns = "stationId",
                        childColumns = "stationId",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index("userId"),
                @Index("carId"),
                @Index("stationId")
        } // Добавлены индексы для всех внешних ключей
)
public class Appointment {
    @PrimaryKey(autoGenerate = true)
    public int appointmentId;

    @ColumnInfo(name = "userId")
    public int userId;

    @ColumnInfo(name = "carId")
    public int carId;

    @ColumnInfo(name = "stationId")
    public int stationId;

    @ColumnInfo(name = "serviceType")
    public String serviceType;

    @ColumnInfo(name = "comment")
    public String comment;

    @ColumnInfo(name = "appointmentDate")
    public long appointmentDate; // timestamp

    @ColumnInfo(name = "isNotMyCar")
    public boolean isNotMyCar;

    @ColumnInfo(name = "createdAt")
    public long createdAt;

    public Appointment() {
        this.createdAt = System.currentTimeMillis();
    }
}