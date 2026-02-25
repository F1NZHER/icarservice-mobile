package com.example.icarservice.Database;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import android.content.Context;

import com.example.icarservice.DAO.AppointmentDao;
import com.example.icarservice.DAO.ServiceDao;
import com.example.icarservice.DAO.ServiceStationDao;
import com.example.icarservice.DAO.UserDao;
import com.example.icarservice.DAO.SyncStatusDao;
import com.example.icarservice.DAO.PromotionDao;

@Database(
        entities = {
                User.class,
                Car.class,
                ServiceStation.class,
                Appointment.class,
                Service.class,
                SyncStatus.class,
                Promotion.class
        },
        version = 11,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {
    public abstract UserDao userDao();
    public abstract ServiceStationDao serviceStationDao();
    public abstract AppointmentDao appointmentDao();
    public abstract ServiceDao serviceDao();
    public abstract SyncStatusDao syncStatusDao();
    public abstract PromotionDao promotionDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "icarservice_database")
                            .fallbackToDestructiveMigration() // Важно при изменении схемы
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}