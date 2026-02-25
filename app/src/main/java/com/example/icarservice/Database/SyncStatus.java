package com.example.icarservice.Database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;
import androidx.room.Ignore;

@Entity(tableName = "sync_status")
public class SyncStatus {
    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(name = "entity_type")
    public String entityType;

    @ColumnInfo(name = "last_sync_time")
    public long lastSyncTime;

    @ColumnInfo(name = "last_sync_hash")
    public String lastSyncHash;

    // Пустой конструктор для Room
    public SyncStatus() {
    }

    // Конструктор с параметрами - помечаем @Ignore
    @Ignore
    public SyncStatus(String entityType, long lastSyncTime, String lastSyncHash) {
        this.entityType = entityType;
        this.lastSyncTime = lastSyncTime;
        this.lastSyncHash = lastSyncHash;
    }
}