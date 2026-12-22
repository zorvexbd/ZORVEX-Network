package com.zorvex.network.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import com.zorvex.network.database.AppDatabase;
import com.zorvex.network.database.SpeedTestDao;
import com.zorvex.network.model.SpeedTestResult;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SpeedTestRepository {

    public interface InsertCallback {
        void onInserted(long rowId);
    }

    private final SpeedTestDao dao;
    private final ExecutorService dbExecutor;

    public SpeedTestRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.dao = db.speedTestDao();
        this.dbExecutor = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<SpeedTestResult>> getAllResults() {
        return dao.getAllResults();
    }

    public LiveData<SpeedTestResult> getLatestResult() {
        return dao.getLatestResult();
    }

    public LiveData<SpeedTestResult> getResultById(long id) {
        return dao.getResultById(id);
    }

    public void insertResult(SpeedTestResult result, InsertCallback callback) {
        dbExecutor.execute(() -> {
            long id = dao.insert(result);
            if (callback != null) {
                callback.onInserted(id);
            }
        });
    }

    public void deleteById(long id) {
        dbExecutor.execute(() -> dao.deleteById(id));
    }

    public void clearAll() {
        dbExecutor.execute(dao::deleteAll);
    }

    public void shutdown() {
        dbExecutor.shutdown();
    }
}
