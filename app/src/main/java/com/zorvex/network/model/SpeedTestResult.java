package com.zorvex.network.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "speed_test_results")
public class SpeedTestResult {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "download_mbps")
    private double downloadMbps;

    @ColumnInfo(name = "upload_mbps")
    private double uploadMbps;

    @ColumnInfo(name = "ping_ms")
    private double pingMs;

    @ColumnInfo(name = "jitter_ms")
    private double jitterMs;

    @ColumnInfo(name = "timestamp")
    private long timestamp;

    @ColumnInfo(name = "network_type")
    private String networkType;

    @ColumnInfo(name = "server_name")
    private String serverName;

    @ColumnInfo(name = "download_bytes")
    private long downloadBytes;

    @ColumnInfo(name = "upload_bytes")
    private long uploadBytes;

    @ColumnInfo(name = "duration_ms")
    private long durationMs;

    public SpeedTestResult(
            double downloadMbps,
            double uploadMbps,
            double pingMs,
            double jitterMs,
            long timestamp,
            String networkType,
            String serverName,
            long downloadBytes,
            long uploadBytes,
            long durationMs
    ) {
        this.downloadMbps = downloadMbps;
        this.uploadMbps = uploadMbps;
        this.pingMs = pingMs;
        this.jitterMs = jitterMs;
        this.timestamp = timestamp;
        this.networkType = networkType;
        this.serverName = serverName;
        this.downloadBytes = downloadBytes;
        this.uploadBytes = uploadBytes;
        this.durationMs = durationMs;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public double getDownloadMbps() { return downloadMbps; }
    public void setDownloadMbps(double downloadMbps) { this.downloadMbps = downloadMbps; }

    public double getUploadMbps() { return uploadMbps; }
    public void setUploadMbps(double uploadMbps) { this.uploadMbps = uploadMbps; }

    public double getPingMs() { return pingMs; }
    public void setPingMs(double pingMs) { this.pingMs = pingMs; }

    public double getJitterMs() { return jitterMs; }
    public void setJitterMs(double jitterMs) { this.jitterMs = jitterMs; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getNetworkType() { return networkType; }
    public void setNetworkType(String networkType) { this.networkType = networkType; }

    public String getServerName() { return serverName; }
    public void setServerName(String serverName) { this.serverName = serverName; }

    public long getDownloadBytes() { return downloadBytes; }
    public void setDownloadBytes(long downloadBytes) { this.downloadBytes = downloadBytes; }

    public long getUploadBytes() { return uploadBytes; }
    public void setUploadBytes(long uploadBytes) { this.uploadBytes = uploadBytes; }

    public long getDurationMs() { return durationMs; }
    public void setDurationMs(long durationMs) { this.durationMs = durationMs; }
}
