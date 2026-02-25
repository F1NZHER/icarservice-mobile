package com.example.icarservice.DAO;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.example.icarservice.Database.ServiceStation;
import java.util.List;

@Dao
public interface ServiceStationDao {
    @Insert
    void insert(ServiceStation station);

    @Insert
    void insertAll(List<ServiceStation> stations);

    @Insert
    void insertAll(ServiceStation... stations);

    @Update
    void update(ServiceStation station);

    @Delete
    void delete(ServiceStation station);


    @Query("DELETE FROM service_stations WHERE stationId = :stationId")
    void deleteById(int stationId);

    @Query("SELECT * FROM service_stations")
    List<ServiceStation> getAll();

    @Query("SELECT * FROM service_stations WHERE isActive = 1")
    List<ServiceStation> getActiveStations();

    @Query("SELECT * FROM service_stations WHERE stationId = :stationId")
    ServiceStation getById(int stationId);

    @Query("DELETE FROM service_stations")
    void deleteAll();

    @Query("SELECT COUNT(*) FROM service_stations")
    int getCount();
}