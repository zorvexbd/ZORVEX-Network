package com.zorvex.network.manager;

import android.content.Context;
import android.content.SharedPreferences;
import com.zorvex.network.utils.Constants;

public class PreferencesManager {
    private final SharedPreferences prefs;

    public PreferencesManager(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
    }

    public String getEndpointProfile() {
        return prefs.getString(Constants.KEY_ENDPOINT_PROFILE, Constants.PROFILE_CLOUDFLARE_GLOBAL);
    }

    public void setEndpointProfile(String profile) {
        prefs.edit().putString(Constants.KEY_ENDPOINT_PROFILE, profile).apply();
    }

    public String getCustomPingUrl() {
        return prefs.getString(Constants.KEY_CUSTOM_PING_URL, Constants.CF_PING_URL);
    }

    public void setCustomPingUrl(String url) {
        prefs.edit().putString(Constants.KEY_CUSTOM_PING_URL, url.trim()).apply();
    }

    public String getCustomDownloadUrl() {
        return prefs.getString(Constants.KEY_CUSTOM_DOWNLOAD_URL,
                Constants.CF_DOWNLOAD_BASE_URL + Constants.PAYLOAD_25MB);
    }

    public void setCustomDownloadUrl(String url) {
        prefs.edit().putString(Constants.KEY_CUSTOM_DOWNLOAD_URL, url.trim()).apply();
    }

    public String getCustomUploadUrl() {
        return prefs.getString(Constants.KEY_CUSTOM_UPLOAD_URL, Constants.CF_UPLOAD_URL);
    }

    public void setCustomUploadUrl(String url) {
        prefs.edit().putString(Constants.KEY_CUSTOM_UPLOAD_URL, url.trim()).apply();
    }

    public long getPayloadBytes() {
        return prefs.getLong(Constants.KEY_PAYLOAD_BYTES, Constants.PAYLOAD_25MB);
    }

    public void setPayloadBytes(long bytes) {
        prefs.edit().putLong(Constants.KEY_PAYLOAD_BYTES, bytes).apply();
    }

    public boolean isUseMbPerSec() {
        return prefs.getBoolean(Constants.KEY_USE_MB_PER_SEC, false);
    }

    public void setUseMbPerSec(boolean useMbPerSec) {
        prefs.edit().putBoolean(Constants.KEY_USE_MB_PER_SEC, useMbPerSec).apply();
    }

    public boolean isAutoSave() {
        return prefs.getBoolean(Constants.KEY_AUTO_SAVE, true);
    }

    public void setAutoSave(boolean autoSave) {
        prefs.edit().putBoolean(Constants.KEY_AUTO_SAVE, autoSave).apply();
    }
}
