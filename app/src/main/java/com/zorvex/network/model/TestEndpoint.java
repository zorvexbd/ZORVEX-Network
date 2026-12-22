package com.zorvex.network.model;

public class TestEndpoint {
    private final String id;
    private final String displayName;
    private final String pingUrl;
    private final String downloadUrl;
    private final String uploadUrl;
    private final long downloadPayloadBytes;
    private final int uploadPayloadBytes;

    public TestEndpoint(
            String id,
            String displayName,
            String pingUrl,
            String downloadUrl,
            String uploadUrl,
            long downloadPayloadBytes,
            int uploadPayloadBytes
    ) {
        this.id = id;
        this.displayName = displayName;
        this.pingUrl = pingUrl;
        this.downloadUrl = downloadUrl;
        this.uploadUrl = uploadUrl;
        this.downloadPayloadBytes = downloadPayloadBytes;
        this.uploadPayloadBytes = uploadPayloadBytes;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public String getPingUrl() { return pingUrl; }
    public String getDownloadUrl() { return downloadUrl; }
    public String getUploadUrl() { return uploadUrl; }
    public long getDownloadPayloadBytes() { return downloadPayloadBytes; }
    public int getUploadPayloadBytes() { return uploadPayloadBytes; }
}
