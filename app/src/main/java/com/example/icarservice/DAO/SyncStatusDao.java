package com.example.icarservice.DAO;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.icarservice.Database.SyncStatus;

@Dao
public interface SyncStatusDao {

    @Query("SELECT * FROM sync_status WHERE entity_type = :entityType LIMIT 1")
    SyncStatus getByEntityType(String entityType);

    @Query("SELECT last_sync_time FROM sync_status WHERE entity_type = :entityType")
    long getLastSyncTime(String entityType);

    @Insert
    void insert(SyncStatus syncStatus);

    @Update
    void update(SyncStatus syncStatus);

    @Query("UPDATE sync_status SET last_sync_time = :time, last_sync_hash = :hash WHERE entity_type = :entityType")
    void updateSyncTime(String entityType, long time, String hash);

    @Query("DELETE FROM sync_status WHERE entity_type = :entityType")
    void delete(String entityType);
}