package com.zorvex.network.network;

import com.zorvex.network.model.TestEndpoint;
import com.zorvex.network.utils.Constants;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.atomic.AtomicBoolean;

public class EndpointValidator {

    public static class ValidationResult {
        private final boolean success;
        private final String errorMessage;

        public ValidationResult(boolean success, String errorMessage) {
            this.success = success;
            this.errorMessage = errorMessage;
        }

        public boolean isSuccess() { return success; }
        public String getErrorMessage() { return errorMessage; }

        public static ValidationResult ok() {
            return new ValidationResult(true, null);
        }

        public static ValidationResult fail(String message) {
            return new ValidationResult(false, message);
        }
    }

    public ValidationResult validateDownloadEndpoint(TestEndpoint endpoint, AtomicBoolean cancelled) {
        if (!EndpointConfig.isValidHttpsUrl(endpoint.getDownloadUrl())) {
            return ValidationResult.fail("Invalid download endpoint URL. HTTPS is required.");
        }
        if (cancelled.get()) {
            return ValidationResult.fail("Cancelled");
        }
        HttpURLConnection conn = null;
        try {
            String probeUrl = appendCacheBuster(endpoint.getDownloadUrl());
            conn = openConnection(probeUrl, "GET", Constants.VALIDATE_TIMEOUT_MS);
            conn.setRequestProperty("Range", "bytes=0-1023");
            int code = conn.getResponseCode();
            if (code >= 200 && code < 300) {
                // Consume a tiny slice to ensure stream opens cleanly
                try (InputStream in = conn.getInputStream()) {
                    byte[] probe = new byte[512];
                    in.read(probe);
                }
                return ValidationResult.ok();
            }
            return ValidationResult.fail("Download endpoint returned HTTP " + code + ".");
        } catch (IOException e) {
            return ValidationResult.fail("Download endpoint unreachable: " + safeMessage(e));
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    public ValidationResult validateUploadEndpoint(TestEndpoint endpoint, AtomicBoolean cancelled) {
        if (!EndpointConfig.isValidHttpsUrl(endpoint.getUploadUrl())) {
            return ValidationResult.fail("Invalid upload endpoint URL. HTTPS is required.");
        }
        if (cancelled.get()) {
            return ValidationResult.fail("Cancelled");
        }
        HttpURLConnection conn = null;
        try {
            byte[] probeData = new byte[1024];
            conn = openConnection(endpoint.getUploadUrl(), "POST", Constants.VALIDATE_TIMEOUT_MS);
            conn.setDoOutput(true);
            conn.setFixedLengthStreamingMode(probeData.length);
            conn.setRequestProperty("Content-Type", "application/octet-stream");
            try (OutputStream out = conn.getOutputStream()) {
                out.write(probeData);
                out.flush();
            }
            int code = conn.getResponseCode();
            if (code >= 200 && code < 300) {
                drainQuietly(conn);
                return ValidationResult.ok();
            }
            if (code == 405 || code == 403 || code == 501) {
                return ValidationResult.fail(
                        "Upload endpoint does not accept HTTP POST (HTTP " + code + ").");
            }
            return ValidationResult.fail("Upload endpoint returned HTTP " + code + ".");
        } catch (IOException e) {
            return ValidationResult.fail("Upload endpoint unreachable: " + safeMessage(e));
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    public static HttpURLConnection openConnection(String urlStr, String method, int timeoutMs)
            throws IOException {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod(method);
        conn.setConnectTimeout(timeoutMs);
        conn.setReadTimeout(timeoutMs);
        conn.setUseCaches(false);
        conn.setInstanceFollowRedirects(true);
        conn.setRequestProperty("User-Agent", Constants.USER_AGENT);
        conn.setRequestProperty("Cache-Control", "no-cache, no-store");
        conn.setRequestProperty("Pragma", "no-cache");
        conn.setRequestProperty("Accept-Encoding", "identity");
        return conn;
    }

    public static String appendCacheBuster(String url) {
        String sep = url.contains("?") ? "&" : "?";
        return url + sep + "zv_t=" + System.nanoTime();
    }

    private void drainQuietly(HttpURLConnection conn) {
        try (InputStream in = conn.getInputStream()) {
            byte[] buf = new byte[512];
            while (in.read(buf) != -1) {
                // drain
            }
        } catch (Exception ignored) {
        }
    }

    private String safeMessage(Exception e) {
        String msg = e.getMessage();
        return (msg != null && !msg.isEmpty()) ? msg : e.getClass().getSimpleName();
    }
}
