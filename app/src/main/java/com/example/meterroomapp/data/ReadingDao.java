package com.example.meterroomapp.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ReadingDao {
    @Insert
    void insert(MeterReading reading);

    @Update
    void update(MeterReading reading);

    @Delete
    void delete(MeterReading reading);

    @Query("DELETE FROM meter_readings")
    void deleteAll();

    @Query("SELECT * FROM meter_readings ORDER BY CAST(room_number AS INTEGER) ASC")
    LiveData<List<MeterReading>> getAllReadings();

    @Query("SELECT * FROM meter_readings WHERE id = :id")
    MeterReading getReadingById(int id);

}