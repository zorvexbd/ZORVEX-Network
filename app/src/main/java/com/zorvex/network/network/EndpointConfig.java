package com.zorvex.network.network;

import com.zorvex.network.manager.PreferencesManager;
import com.zorvex.network.model.TestEndpoint;
import com.zorvex.network.utils.Constants;
import java.net.URI;

public final class EndpointConfig {
    private EndpointConfig() {}

    public static TestEndpoint resolveActiveEndpoint(PreferencesManager prefs) {
        String profile = prefs.getEndpointProfile();
        long configuredPayload = prefs.getPayloadBytes();
        if (configuredPayload <= 0) {
            configuredPayload = Constants.PAYLOAD_25MB;
        }

        if (Constants.PROFILE_CLOUDFLARE_LIGHT.equals(profile)) {
            return new TestEndpoint(
                    Constants.PROFILE_CLOUDFLARE_LIGHT,
                    "Cloudflare Edge (Light)",
                    Constants.CF_PING_URL,
                    Constants.CF_DOWNLOAD_BASE_URL + Constants.PAYLOAD_10MB,
                    Constants.CF_UPLOAD_URL,
                    Constants.PAYLOAD_10MB,
                    Constants.LIGHT_UPLOAD_BYTES
            );
        }

        if (Constants.PROFILE_CUSTOM.equals(profile)) {
            String pingUrl = prefs.getCustomPingUrl();
            String dlUrl = prefs.getCustomDownloadUrl();
            String ulUrl = prefs.getCustomUploadUrl();
            String label = extractHostLabel(dlUrl);
            return new TestEndpoint(
                    Constants.PROFILE_CUSTOM,
                    "Custom (" + label + ")",
                    pingUrl,
                    dlUrl,
                    ulUrl,
                    configuredPayload,
                    Constants.DEFAULT_UPLOAD_BYTES
            );
        }

        return new TestEndpoint(
                Constants.PROFILE_CLOUDFLARE_GLOBAL,
                "Cloudflare Global Anycast",
                Constants.CF_PING_URL,
                Constants.CF_DOWNLOAD_BASE_URL + configuredPayload,
                Constants.CF_UPLOAD_URL,
                configuredPayload,
                Constants.DEFAULT_UPLOAD_BYTES
        );
    }

    public static boolean isValidHttpsUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            return false;
        }
        try {
            URI uri = new URI(url.trim());
            String scheme = uri.getScheme();
            String host = uri.getHost();
            return scheme != null
                    && "https".equalsIgnoreCase(scheme)
                    && host != null
                    && !host.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    public static String extractHostLabel(String url) {
        try {
            URI uri = new URI(url.trim());
            if (uri.getHost() != null && !uri.getHost().isEmpty()) {
                return uri.getHost();
            }
        } catch (Exception ignored) {
        }
        return "Custom Host";
    }
}
