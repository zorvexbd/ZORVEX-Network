package com.zorvex.network.speedtest;

import com.zorvex.network.model.SpeedTestProgress;
import com.zorvex.network.model.SpeedTestResult;

public interface SpeedTestListener {
    void onProgress(SpeedTestProgress progress);
    void onComplete(SpeedTestResult result, SpeedTestProgress finalProgress);
    void onCancelled();
    void onError(String message, SpeedTestProgress errorProgress);
}
