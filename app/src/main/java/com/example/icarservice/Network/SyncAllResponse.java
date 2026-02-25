package com.example.icarservice.Network;

import com.example.icarservice.Database.Promotion;
import com.example.icarservice.Database.Service;
import com.example.icarservice.Database.ServiceStation;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class SyncAllResponse {
    @SerializedName("services")
    private List<Service> services;

    @SerializedName("promotions")
    private List<Promotion> promotions;

    @SerializedName("stations")
    private List<ServiceStation> stations;

    public List<Service> getServices() {
        return services;
    }

    public void setServices(List<Service> services) {
        this.services = services;
    }

    public List<Promotion> getPromotions() {
        return promotions;
    }

    public void setPromotions(List<Promotion> promotions) {
        this.promotions = promotions;
    }

    public List<ServiceStation> getStations() {
        return stations;
    }

    public void setStations(List<ServiceStation> stations) {
        this.stations = stations;
    }

    @Override
    public String toString() {
        return "SyncAllResponse{" +
                "services=" + (services != null ? services.size() : 0) +
                ", promotions=" + (promotions != null ? promotions.size() : 0) +
                ", stations=" + (stations != null ? stations.size() : 0) +
                '}';
    }
}