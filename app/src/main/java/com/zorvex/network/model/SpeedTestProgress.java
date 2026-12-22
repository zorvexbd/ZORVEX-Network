package com.zorvex.network.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SpeedTestProgress {

    public enum Phase {
        IDLE,
        CONNECTIVITY_CHECK,
        VALIDATING,
        PING,
        JITTER,
        DOWNLOAD,
        UPLOAD,
        COMPLETE,
        CANCELLED,
        ERROR
    }

    private final Phase phase;
    private final double currentMbps;
    private final int downloadProgress;
    private final int uploadProgress;
    private final double pingMs;
    private final double jitterMs;
    private final double downloadMbps;
    private final double uploadMbps;
    private final long downloadBytes;
    private final long uploadBytes;
    private final long durationMs;
    private final String endpointName;
    private final String errorMessage;
    private final List<Float> samples;

    public SpeedTestProgress(
            Phase phase,
            double currentMbps,
            int downloadProgress,
            int uploadProgress,
            double pingMs,
            double jitterMs,
            double downloadMbps,
            double uploadMbps,
            long downloadBytes,
            long uploadBytes,
            long durationMs,
            String endpointName,
            String errorMessage,
            List<Float> samples
    ) {
        this.phase = phase;
        this.currentMbps = currentMbps;
        this.downloadProgress = downloadProgress;
        this.uploadProgress = uploadProgress;
        this.pingMs = pingMs;
        this.jitterMs = jitterMs;
        this.downloadMbps = downloadMbps;
        this.uploadMbps = uploadMbps;
        this.downloadBytes = downloadBytes;
        this.uploadBytes = uploadBytes;
        this.durationMs = durationMs;
        this.endpointName = endpointName;
        this.errorMessage = errorMessage;
        this.samples = samples != null
                ? Collections.unmodifiableList(new ArrayList<>(samples))
                : Collections.emptyList();
    }

    public static SpeedTestProgress idle() {
        return new SpeedTestProgress(
                Phase.IDLE, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, "", null, Collections.emptyList());
    }

    public Phase getPhase() { return phase; }
    public double getCurrentMbps() { return currentMbps; }
    public int getDownloadProgress() { return downloadProgress; }
    public int getUploadProgress() { return uploadProgress; }
    public double getPingMs() { return pingMs; }
    public double getJitterMs() { return jitterMs; }
    public double getDownloadMbps() { return downloadMbps; }
    public double getUploadMbps() { return uploadMbps; }
    public long getDownloadBytes() { return downloadBytes; }
    public long getUploadBytes() { return uploadBytes; }
    public long getDurationMs() { return durationMs; }
    public String getEndpointName() { return endpointName; }
    public String getErrorMessage() { return errorMessage; }
    public List<Float> getSamples() { return samples; }
}
