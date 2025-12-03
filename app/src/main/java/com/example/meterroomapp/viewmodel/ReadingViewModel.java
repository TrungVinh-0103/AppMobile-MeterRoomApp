package com.example.meterroomapp.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.meterroomapp.data.AppDatabase;
import com.example.meterroomapp.data.MeterReading;
import com.example.meterroomapp.data.ReadingDao;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ReadingViewModel extends AndroidViewModel {
    private ReadingDao readingDao;
    private LiveData<List<MeterReading>> allReadings;
    private ExecutorService executorService;

    public ReadingViewModel(@NonNull Application application) {
        super(application);
        AppDatabase database = AppDatabase.getInstance(application);
        readingDao = database.readingDao();
        allReadings = readingDao.getAllReadings();
        executorService = Executors.newSingleThreadExecutor();
    }

    public void insert(MeterReading reading) {
        executorService.execute(() -> readingDao.insert(reading));
    }

    public void update(MeterReading reading) {
        executorService.execute(() -> readingDao.update(reading));
    }

    public void delete(MeterReading reading) {
        executorService.execute(() -> readingDao.delete(reading));
    }

    public void deleteAll() {
        executorService.execute(() -> readingDao.deleteAll());
    }

    public LiveData<List<MeterReading>> getAllReadings() {
        return allReadings;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executorService.shutdown();
    }

}