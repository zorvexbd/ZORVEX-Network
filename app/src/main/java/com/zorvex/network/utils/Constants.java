package com.zorvex.network.utils;

public final class Constants {
    private Constants() {}

    // Preferences
    public static final String PREFS_NAME = "zorvex_network_prefs";
    public static final String KEY_ENDPOINT_PROFILE = "endpoint_profile";
    public static final String KEY_CUSTOM_PING_URL = "custom_ping_url";
    public static final String KEY_CUSTOM_DOWNLOAD_URL = "custom_download_url";
    public static final String KEY_CUSTOM_UPLOAD_URL = "custom_upload_url";
    public static final String KEY_PAYLOAD_BYTES = "payload_bytes";
    public static final String KEY_USE_MB_PER_SEC = "use_mb_per_sec";
    public static final String KEY_AUTO_SAVE = "auto_save_results";

    // Profiles
    public static final String PROFILE_CLOUDFLARE_GLOBAL = "cloudflare_global";
    public static final String PROFILE_CLOUDFLARE_LIGHT = "cloudflare_light";
    public static final String PROFILE_CUSTOM = "custom";

    // Default Verified Public Speed Test Endpoints (separate ping / GET stream / POST upload)
    public static final String CF_PING_URL = "https://speed.cloudflare.com/__down?bytes=0";
    public static final String CF_DOWNLOAD_BASE_URL = "https://speed.cloudflare.com/__down?bytes=";
    public static final String CF_UPLOAD_URL = "https://speed.cloudflare.com/__up";

    // Payload Sizes
    public static final long PAYLOAD_10MB = 10_000_000L;
    public static final long PAYLOAD_25MB = 25_000_000L;
    public static final long PAYLOAD_50MB = 50_000_000L;
    public static final int DEFAULT_UPLOAD_BYTES = 8 * 1024 * 1024; // 8 MB max upload burst
    public static final int LIGHT_UPLOAD_BYTES = 4 * 1024 * 1024;   // 4 MB upload burst

    // Timeouts & Buffers
    public static final int CONNECT_TIMEOUT_MS = 10_000;
    public static final int READ_TIMEOUT_MS = 15_000;
    public static final int VALIDATE_TIMEOUT_MS = 7_000;
    public static final int PING_SAMPLE_COUNT = 8;
    public static final int DOWNLOAD_MAX_DURATION_MS = 14_000;
    public static final int UPLOAD_MAX_DURATION_MS = 12_000;
    public static final int STREAM_BUFFER_SIZE = 32 * 1024;
    public static final int UPLOAD_CHUNK_SIZE = 32 * 1024;
    public static final long PROGRESS_UPDATE_INTERVAL_NS = 90_000_000L; // ~90ms (~11 fps samples)

    // Intent Extras
    public static final String EXTRA_RESULT_ID = "extra_result_id";
    public static final String EXTRA_DOWNLOAD_MBPS = "extra_download_mbps";
    public static final String EXTRA_UPLOAD_MBPS = "extra_upload_mbps";
    public static final String EXTRA_PING_MS = "extra_ping_ms";
    public static final String EXTRA_JITTER_MS = "extra_jitter_ms";
    public static final String EXTRA_TIMESTAMP = "extra_timestamp";
    public static final String EXTRA_NETWORK_TYPE = "extra_network_type";
    public static final String EXTRA_SERVER_NAME = "extra_server_name";
    public static final String EXTRA_DOWNLOAD_BYTES = "extra_download_bytes";
    public static final String EXTRA_UPLOAD_BYTES = "extra_upload_bytes";
    public static final String EXTRA_DURATION_MS = "extra_duration_ms";

    // Brand
    public static final String WEBSITE_URL = "https://zorvex.free.nf";
    public static final String USER_AGENT = "ZORVEX-Network/1.0.0 (Android)";
}
