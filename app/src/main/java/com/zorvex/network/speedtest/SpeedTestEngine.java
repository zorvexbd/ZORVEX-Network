package com.zorvex.network.speedtest;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import com.zorvex.network.model.SpeedTestProgress;
import com.zorvex.network.model.SpeedTestProgress.Phase;
import com.zorvex.network.model.SpeedTestResult;
import com.zorvex.network.model.TestEndpoint;
import com.zorvex.network.network.EndpointConfig;
import com.zorvex.network.network.EndpointValidator;
import com.zorvex.network.network.NetworkInfoProvider;
import com.zorvex.network.utils.Constants;
import com.zorvex.network.utils.FormatUtils;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Production real-world HTTP speed test engine.
 * Sequence:
 * 1. Check active internet connectivity.
 * 2. Validate download (GET) and upload (POST) endpoints separately.
 * 3. Measure HTTP RTT latency samples using System.nanoTime().
 * 4. Calculate jitter (mean absolute difference between consecutive RTT samples).
 * 5. Measure download throughput using HTTP GET streaming.
 * 6. Measure upload throughput using HTTP POST streaming.
 * 7. Compute final metrics: Mbps = (Transferred Bytes * 8) / (Elapsed Seconds * 1,000,000).
 * 8. Emit result for local Room persistence.
 */
public class SpeedTestEngine {

    private final NetworkInfoProvider networkInfoProvider;
    private final EndpointValidator validator;
    private final ExecutorService executor;
    private final Handler mainHandler;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicBoolean cancelled = new AtomicBoolean(false);
    private final AtomicReference<HttpURLConnection> activeConnection = new AtomicReference<>();

    public SpeedTestEngine(Context context) {
        this.networkInfoProvider = new NetworkInfoProvider(context);
        this.validator = new EndpointValidator();
        this.executor = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public boolean isRunning() {
        return running.get();
    }

    public void startTest(TestEndpoint endpoint, SpeedTestListener listener) {
        if (!running.compareAndSet(false, true)) {
            return;
        }
        cancelled.set(false);

        executor.execute(() -> {
            long testStartNs = System.nanoTime();
            List<Float> liveSamples = new ArrayList<>();
            double pingMs = 0.0;
            double jitterMs = 0.0;
            double downloadMbps = 0.0;
            double uploadMbps = 0.0;
            long downloadBytes = 0L;
            long uploadBytes = 0L;

            try {
                // Step 1: Check Connectivity
                postProgress(listener, new SpeedTestProgress(
                        Phase.CONNECTIVITY_CHECK, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                        endpoint.getDisplayName(), null, liveSamples));

                if (!networkInfoProvider.hasActiveInternet()) {
                    emitError(listener, "No active internet connection detected. Connect to Wi-Fi or mobile data.",
                            endpoint, liveSamples);
                    return;
                }
                if (checkCancelled(listener)) return;

                // Step 2: Validate Download and Upload endpoints separately
                postProgress(listener, new SpeedTestProgress(
                        Phase.VALIDATING, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                        endpoint.getDisplayName(), null, liveSamples));

                if (!EndpointConfig.isValidHttpsUrl(endpoint.getPingUrl())) {
                    emitError(listener, "Invalid latency endpoint URL. Use a valid HTTPS URL.",
                            endpoint, liveSamples);
                    return;
                }

                EndpointValidator.ValidationResult dlValidation =
                        validator.validateDownloadEndpoint(endpoint, cancelled);
                if (checkCancelled(listener)) return;
                if (!dlValidation.isSuccess()) {
                    emitError(listener, dlValidation.getErrorMessage(), endpoint, liveSamples);
                    return;
                }

                EndpointValidator.ValidationResult ulValidation =
                        validator.validateUploadEndpoint(endpoint, cancelled);
                if (checkCancelled(listener)) return;
                if (!ulValidation.isSuccess()) {
                    emitError(listener, ulValidation.getErrorMessage(), endpoint, liveSamples);
                    return;
                }

                // Step 3: Measure Latency (with warm-up discarded)
                postProgress(listener, new SpeedTestProgress(
                        Phase.PING, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                        endpoint.getDisplayName(), null, liveSamples));

                List<Double> rttSamples = measureLatencySamples(endpoint.getPingUrl(), listener, endpoint);
                if (checkCancelled(listener)) return;
                if (rttSamples.isEmpty()) {
                    emitError(listener, "Unable to measure latency from endpoint.", endpoint, liveSamples);
                    return;
                }

                pingMs = computeMedian(rttSamples);

                // Step 4: Calculate Jitter from repeated RTT samples
                postProgress(listener, new SpeedTestProgress(
                        Phase.JITTER, 0, 0, 0, pingMs, 0, 0, 0, 0, 0, 0,
                        endpoint.getDisplayName(), null, liveSamples));

                jitterMs = computeJitter(rttSamples);
                if (checkCancelled(listener)) return;

                // Step 5: Measure Download Throughput (HTTP GET streaming)
                TransferResult dlResult = measureDownload(
                        endpoint, pingMs, jitterMs, liveSamples, listener);
                if (checkCancelled(listener)) return;
                if (dlResult.bytes <= 0 || dlResult.elapsedNanos <= 0) {
                    emitError(listener, "Download transfer produced no measurable data.", endpoint, liveSamples);
                    return;
                }
                downloadBytes = dlResult.bytes;
                downloadMbps = FormatUtils.calculateMbps(downloadBytes, dlResult.elapsedNanos);

                // Pause slightly before switching direction so graph/gauge transition cleanly
                liveSamples.clear();
                postProgress(listener, new SpeedTestProgress(
                        Phase.UPLOAD, 0, 100, 0, pingMs, jitterMs, downloadMbps, 0,
                        downloadBytes, 0, elapsedMs(testStartNs),
                        endpoint.getDisplayName(), null, liveSamples));

                // Step 6: Measure Upload Throughput (HTTP POST streaming)
                TransferResult ulResult = measureUpload(
                        endpoint, pingMs, jitterMs, downloadMbps, downloadBytes, liveSamples, listener);
                if (checkCancelled(listener)) return;
                if (ulResult.bytes <= 0 || ulResult.elapsedNanos <= 0) {
                    emitError(listener, "Upload transfer produced no measurable data.", endpoint, liveSamples);
                    return;
                }
                uploadBytes = ulResult.bytes;
                uploadMbps = FormatUtils.calculateMbps(uploadBytes, ulResult.elapsedNanos);

                // Step 7: Build Final Results
                long totalDurationMs = elapsedMs(testStartNs);
                String networkType = networkInfoProvider.getShortNetworkType();
                SpeedTestResult result = new SpeedTestResult(
                        downloadMbps,
                        uploadMbps,
                        pingMs,
                        jitterMs,
                        System.currentTimeMillis(),
                        networkType,
                        endpoint.getDisplayName(),
                        downloadBytes,
                        uploadBytes,
                        totalDurationMs
                );

                SpeedTestProgress finalProgress = new SpeedTestProgress(
                        Phase.COMPLETE,
                        downloadMbps,
                        100,
                        100,
                        pingMs,
                        jitterMs,
                        downloadMbps,
                        uploadMbps,
                        downloadBytes,
                        uploadBytes,
                        totalDurationMs,
                        endpoint.getDisplayName(),
                        null,
                        liveSamples
                );

                running.set(false);
                mainHandler.post(() -> listener.onComplete(result, finalProgress));

            } catch (IOException e) {
                if (cancelled.get()) {
                    emitCancelled(listener);
                } else {
                    String msg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
                    emitError(listener, msg, endpoint, liveSamples);
                }
            } catch (Exception e) {
                if (cancelled.get()) {
                    emitCancelled(listener);
                } else {
                    String msg = e.getMessage() != null ? e.getMessage() : "Unexpected measurement error";
                    emitError(listener, msg, endpoint, liveSamples);
                }
            } finally {
                disconnectActive();
                running.set(false);
            }
        });
    }

    public void cancel() {
        cancelled.set(true);
        disconnectActive();
    }

    public void shutdown() {
        cancel();
        executor.shutdownNow();
    }

    private List<Double> measureLatencySamples(
            String pingUrl,
            SpeedTestListener listener,
            TestEndpoint endpoint
    ) {
        List<Double> rtts = new ArrayList<>();
        // Warm-up request (TCP/TLS handshake excluded from RTT metric)
        performSinglePing(pingUrl);

        for (int i = 0; i < Constants.PING_SAMPLE_COUNT; i++) {
            if (cancelled.get()) break;
            double rtt = performSinglePing(pingUrl);
            if (rtt > 0.0) {
                rtts.add(rtt);
                double runningPing = computeMedian(rtts);
                double runningJitter = computeJitter(rtts);
                postProgress(listener, new SpeedTestProgress(
                        Phase.PING, 0, 0, 0, runningPing, runningJitter, 0, 0, 0, 0, 0,
                        endpoint.getDisplayName(), null, new ArrayList<>()));
            }
        }
        return rtts;
    }

    private double performSinglePing(String urlStr) {
        HttpURLConnection conn = null;
        try {
            String target = EndpointValidator.appendCacheBuster(urlStr);
            long startNs = System.nanoTime();
            conn = EndpointValidator.openConnection(target, "GET", Constants.VALIDATE_TIMEOUT_MS);
            activeConnection.set(conn);
            int code = conn.getResponseCode();
            long endNs = System.nanoTime();
            try (InputStream in = conn.getInputStream()) {
                while (in.read() != -1 && !cancelled.get()) {
                    // Drain tiny response
                }
            } catch (Exception ignored) {
            }
            if (code >= 200 && code < 400) {
                return (endNs - startNs) / 1_000_000.0;
            }
        } catch (Exception ignored) {
        } finally {
            activeConnection.set(null);
            if (conn != null) conn.disconnect();
        }
        return -1.0;
    }

    private TransferResult measureDownload(
            TestEndpoint endpoint,
            double pingMs,
            double jitterMs,
            List<Float> liveSamples,
            SpeedTestListener listener
    ) throws IOException {
        HttpURLConnection conn = null;
        long totalBytes = 0L;
        long startNs = 0L;
        long lastEmitNs = 0L;
        long expectedBytes = Math.max(1L, endpoint.getDownloadPayloadBytes());
        long maxDurationNs = Constants.DOWNLOAD_MAX_DURATION_MS * 1_000_000L;

        try {
            String urlStr = EndpointValidator.appendCacheBuster(endpoint.getDownloadUrl());
            conn = EndpointValidator.openConnection(urlStr, "GET", Constants.READ_TIMEOUT_MS);
            activeConnection.set(conn);
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                throw new IOException("Download endpoint returned HTTP " + code);
            }

            long serverLen = conn.getContentLengthLong();
            if (serverLen > 0) {
                expectedBytes = serverLen;
            }

            byte[] buffer = new byte[Constants.STREAM_BUFFER_SIZE];
            startNs = System.nanoTime();
            lastEmitNs = startNs;

            try (InputStream in = conn.getInputStream()) {
                int read;
                while (!cancelled.get() && (read = in.read(buffer)) != -1) {
                    totalBytes += read;
                    long nowNs = System.nanoTime();
                    long elapsedNs = nowNs - startNs;

                    if (nowNs - lastEmitNs >= Constants.PROGRESS_UPDATE_INTERVAL_NS) {
                        double currentMbps = FormatUtils.calculateMbps(totalBytes, elapsedNs);
                        int byteProgress = (int) Math.min(99L, (totalBytes * 100L) / expectedBytes);
                        int timeProgress = (int) Math.min(99L, (elapsedNs * 100L) / maxDurationNs);
                        int pct = Math.max(byteProgress, timeProgress);
                        liveSamples.add((float) currentMbps);
                        if (liveSamples.size() > 60) {
                            liveSamples.remove(0);
                        }
                        postProgress(listener, new SpeedTestProgress(
                                Phase.DOWNLOAD,
                                currentMbps,
                                pct,
                                0,
                                pingMs,
                                jitterMs,
                                currentMbps,
                                0,
                                totalBytes,
                                0,
                                elapsedNs / 1_000_000L,
                                endpoint.getDisplayName(),
                                null,
                                liveSamples
                        ));
                        lastEmitNs = nowNs;
                    }

                    if (elapsedNs >= maxDurationNs) {
                        break;
                    }
                }
            }
            long totalElapsedNs = System.nanoTime() - startNs;
            double finalMbps = FormatUtils.calculateMbps(totalBytes, totalElapsedNs);
            liveSamples.add((float) finalMbps);
            postProgress(listener, new SpeedTestProgress(
                    Phase.DOWNLOAD, finalMbps, 100, 0, pingMs, jitterMs, finalMbps, 0,
                    totalBytes, 0, totalElapsedNs / 1_000_000L,
                    endpoint.getDisplayName(), null, liveSamples));
            return new TransferResult(totalBytes, totalElapsedNs);
        } finally {
            activeConnection.set(null);
            if (conn != null) conn.disconnect();
        }
    }

    private TransferResult measureUpload(
            TestEndpoint endpoint,
            double pingMs,
            double jitterMs,
            double downloadMbps,
            long downloadBytes,
            List<Float> liveSamples,
            SpeedTestListener listener
    ) throws IOException {
        HttpURLConnection conn = null;
        int totalTargetBytes = endpoint.getUploadPayloadBytes();
        long maxDurationNs = Constants.UPLOAD_MAX_DURATION_MS * 1_000_000L;
        long bytesSent = 0L;
        long startNs;
        long lastEmitNs;

        // Reusable deterministic payload chunk (avoids GC churn & random overhead)
        byte[] chunk = new byte[Constants.UPLOAD_CHUNK_SIZE];
        Arrays.fill(chunk, (byte) 0x5A);

        try {
            conn = EndpointValidator.openConnection(
                    endpoint.getUploadUrl(), "POST", Constants.READ_TIMEOUT_MS);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/octet-stream");
            conn.setChunkedStreamingMode(Constants.UPLOAD_CHUNK_SIZE);
            activeConnection.set(conn);

            startNs = System.nanoTime();
            lastEmitNs = startNs;

            try (OutputStream out = conn.getOutputStream()) {
                while (!cancelled.get() && bytesSent < totalTargetBytes) {
                    int remaining = (int) Math.min(chunk.length, totalTargetBytes - bytesSent);
                    out.write(chunk, 0, remaining);
                    bytesSent += remaining;

                    long nowNs = System.nanoTime();
                    long elapsedNs = nowNs - startNs;

                    if (nowNs - lastEmitNs >= Constants.PROGRESS_UPDATE_INTERVAL_NS) {
                        double currentMbps = FormatUtils.calculateMbps(bytesSent, elapsedNs);
                        int byteProgress = (int) Math.min(99L, (bytesSent * 100L) / totalTargetBytes);
                        int timeProgress = (int) Math.min(99L, (elapsedNs * 100L) / maxDurationNs);
                        int pct = Math.max(byteProgress, timeProgress);
                        liveSamples.add((float) currentMbps);
                        if (liveSamples.size() > 60) {
                            liveSamples.remove(0);
                        }
                        postProgress(listener, new SpeedTestProgress(
                                Phase.UPLOAD,
                                currentMbps,
                                100,
                                pct,
                                pingMs,
                                jitterMs,
                                downloadMbps,
                                currentMbps,
                                downloadBytes,
                                bytesSent,
                                elapsedNs / 1_000_000L,
                                endpoint.getDisplayName(),
                                null,
                                liveSamples
                        ));
                        lastEmitNs = nowNs;
                    }

                    if (elapsedNs >= maxDurationNs) {
                        break;
                    }
                }
                out.flush();
            }

            if (cancelled.get()) {
                return new TransferResult(bytesSent, System.nanoTime() - startNs);
            }

            int code = conn.getResponseCode();
            long endNs = System.nanoTime();
            drainQuietly(conn);
            if (code < 200 || code >= 300) {
                throw new IOException("Upload endpoint returned HTTP " + code);
            }

            long totalElapsedNs = endNs - startNs;
            double finalMbps = FormatUtils.calculateMbps(bytesSent, totalElapsedNs);
            liveSamples.add((float) finalMbps);
            postProgress(listener, new SpeedTestProgress(
                    Phase.UPLOAD, finalMbps, 100, 100, pingMs, jitterMs,
                    downloadMbps, finalMbps, downloadBytes, bytesSent,
                    totalElapsedNs / 1_000_000L, endpoint.getDisplayName(), null, liveSamples));
            return new TransferResult(bytesSent, totalElapsedNs);
        } finally {
            activeConnection.set(null);
            if (conn != null) conn.disconnect();
        }
    }

    private double computeMedian(List<Double> values) {
        if (values.isEmpty()) return 0.0;
        double[] copy = new double[values.size()];
        for (int i = 0; i < values.size(); i++) {
            copy[i] = values.get(i);
        }
        Arrays.sort(copy);
        int mid = copy.length / 2;
        if (copy.length % 2 == 0) {
            return (copy[mid - 1] + copy[mid]) / 2.0;
        }
        return copy[mid];
    }

    private double computeJitter(List<Double> rtts) {
        if (rtts.size() < 2) return 0.0;
        double diffSum = 0.0;
        for (int i = 1; i < rtts.size(); i++) {
            diffSum += Math.abs(rtts.get(i) - rtts.get(i - 1));
        }
        return diffSum / (rtts.size() - 1);
    }

    private long elapsedMs(long startNs) {
        return Math.max(0L, (System.nanoTime() - startNs) / 1_000_000L);
    }

    private boolean checkCancelled(SpeedTestListener listener) {
        if (cancelled.get()) {
            emitCancelled(listener);
            return true;
        }
        return false;
    }

    private void postProgress(SpeedTestListener listener, SpeedTestProgress progress) {
        mainHandler.post(() -> listener.onProgress(progress));
    }

    private void emitCancelled(SpeedTestListener listener) {
        running.set(false);
        mainHandler.post(listener::onCancelled);
    }

    private void emitError(
            SpeedTestListener listener,
            String message,
            TestEndpoint endpoint,
            List<Float> samples
    ) {
        running.set(false);
        SpeedTestProgress err = new SpeedTestProgress(
                Phase.ERROR, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                endpoint.getDisplayName(), message, samples);
        mainHandler.post(() -> listener.onError(message, err));
    }

    private void disconnectActive() {
        HttpURLConnection conn = activeConnection.getAndSet(null);
        if (conn != null) {
            Thread disconnectThread = new Thread(() -> {
                try {
                    conn.disconnect();
                } catch (Exception ignored) {
                }
            }, "zv-disconnect");
            disconnectThread.setDaemon(true);
            disconnectThread.start();
        }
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

    private static class TransferResult {
        final long bytes;
        final long elapsedNanos;

        TransferResult(long bytes, long elapsedNanos) {
            this.bytes = bytes;
            this.elapsedNanos = elapsedNanos;
        }
    }
}
