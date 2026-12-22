package com.zorvex.network.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.zorvex.network.model.SpeedTestResult;
import java.util.List;

@Dao
public interface SpeedTestDao {

    @Query("SELECT * FROM speed_test_results ORDER BY timestamp DESC")
    LiveData<List<SpeedTestResult>> getAllResults();

    @Query("SELECT * FROM speed_test_results ORDER BY timestamp DESC LIMIT 1")
    LiveData<SpeedTestResult> getLatestResult();

    @Query("SELECT * FROM speed_test_results WHERE id = :id LIMIT 1")
    LiveData<SpeedTestResult> getResultById(long id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(SpeedTestResult result);

    @Query("DELETE FROM speed_test_results WHERE id = :id")
    void deleteById(long id);

    @Query("DELETE FROM speed_test_results")
    void deleteAll();
}
