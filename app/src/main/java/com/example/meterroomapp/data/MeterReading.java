package com.example.meterroomapp.data;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "meter_readings")
public class MeterReading {
    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "room_number")
    private String roomNumber;

    @ColumnInfo(name = "electricity_reading")
    private double electricityReading;

    @ColumnInfo(name = "water_reading")
    private double waterReading;

    @ColumnInfo(name = "reading_date")
    private long readingDate; // Timestamp in milliseconds

    // Constructor
    public MeterReading(String roomNumber, double electricityReading, double waterReading, long readingDate) {
        this.roomNumber = roomNumber;
        this.electricityReading = electricityReading;
        this.waterReading = waterReading;
        this.readingDate = readingDate;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public double getElectricityReading() {
        return electricityReading;
    }

    public void setElectricityReading(double electricityReading) {
        this.electricityReading = electricityReading;
    }

    public double getWaterReading() {
        return waterReading;
    }

    public void setWaterReading(double waterReading) {
        this.waterReading = waterReading;
    }

    public long getReadingDate() {
        return readingDate;
    }

    public void setReadingDate(long readingDate) {
        this.readingDate = readingDate;
    }

}