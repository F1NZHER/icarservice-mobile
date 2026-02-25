package com.example.icarservice.DAO;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.example.icarservice.Database.Appointment;

import java.util.List;

@Dao
public interface AppointmentDao {

    @Query("SELECT * FROM appointments WHERE userId = :userId ORDER BY appointmentDate DESC")
    List<Appointment> getAppointmentsByUser(int userId);

    @Query("SELECT * FROM appointments WHERE appointmentId = :appointmentId")
    Appointment getAppointmentById(int appointmentId);

    @Query("SELECT COUNT(*) FROM appointments WHERE carId = :carId AND appointmentDate BETWEEN :startTime AND :endTime")
    int checkCarAppointmentConflict(int carId, long startTime, long endTime);

    @Query("SELECT COUNT(*) FROM appointments WHERE stationId = :stationId AND appointmentDate BETWEEN :startTime AND :endTime")
    int checkStationAppointmentConflict(int stationId, long startTime, long endTime);

    @Insert
    long insert(Appointment appointment);

    @Update
    void update(Appointment appointment);

    @Delete
    void delete(Appointment appointment);
    @Query("SELECT * FROM appointments WHERE carId = :carId ORDER BY appointmentDate DESC")
    List<Appointment> getAppointmentsByCarId(int carId);

    @Query("DELETE FROM appointments WHERE appointmentId = :appointmentId")
    void deleteById(int appointmentId);
}