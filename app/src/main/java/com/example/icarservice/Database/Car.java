package com.example.icarservice.Database;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;
import androidx.room.Ignore;
import androidx.room.Index;

@Entity(
        tableName = "cars",
        foreignKeys = @ForeignKey(
                entity = User.class,
                parentColumns = "uid",
                childColumns = "userId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("userId")} // Добавлен индекс для внешнего ключа
)
public class Car {
    @PrimaryKey(autoGenerate = true)
    public int carId;

    @ColumnInfo(name = "userId")
    public int userId;

    @ColumnInfo(name = "carName")
    public String carName;

    @ColumnInfo(name = "licensePlate")
    public String licensePlate;

    @ColumnInfo(name = "vinNumber")
    public String vinNumber;

    @ColumnInfo(name = "photoPath")
    public String photoPath; // Путь к фото в файловой системе

    @ColumnInfo(name = "createdAt")
    public long createdAt;

    // Конструктор по умолчанию для Room
    public Car() {
        this.createdAt = System.currentTimeMillis();
    }

    // Конструктор для удобного создания автомобилей
    @Ignore
    public Car(int userId, String carName, String licensePlate, String vinNumber, String photoPath) {
        this.userId = userId;
        this.carName = carName;
        this.licensePlate = licensePlate;
        this.vinNumber = vinNumber;
        this.photoPath = photoPath;
        this.createdAt = System.currentTimeMillis();
    }
}