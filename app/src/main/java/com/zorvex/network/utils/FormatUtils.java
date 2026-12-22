package com.zorvex.network.utils;

import android.content.Context;
import com.zorvex.network.R;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class FormatUtils {
    private FormatUtils() {}

    public static double convertSpeed(double mbps, boolean useMbPerSec) {
        return useMbPerSec ? (mbps / 8.0) : mbps;
    }

    public static String formatSpeed(double mbps, boolean useMbPerSec) {
        double value = convertSpeed(mbps, useMbPerSec);
        if (value <= 0.0) {
            return "0.0";
        }
        if (value >= 100.0) {
            return String.format(Locale.US, "%.0f", value);
        }
        if (value >= 10.0) {
            return String.format(Locale.US, "%.1f", value);
        }
        return String.format(Locale.US, "%.2f", value);
    }

    public static String formatSpeedWithUnit(Context context, double mbps, boolean useMbPerSec) {
        String unit = context.getString(useMbPerSec ? R.string.unit_mbs : R.string.unit_mbps);
        return formatSpeed(mbps, useMbPerSec) + " " + unit;
    }

    public static String formatLatency(double ms) {
        if (ms <= 0.0) {
            return "--";
        }
        if (ms >= 100.0) {
            return String.format(Locale.US, "%.0f", ms);
        }
        return String.format(Locale.US, "%.1f", ms);
    }

    public static String formatBytes(long bytes) {
        if (bytes <= 0) {
            return "0 B";
        }
        double mb = bytes / 1_000_000.0;
        if (mb >= 1.0) {
            return String.format(Locale.US, "%.2f MB", mb);
        }
        double kb = bytes / 1_000.0;
        return String.format(Locale.US, "%.1f KB", kb);
    }

    public static String formatDuration(long durationMs) {
        double seconds = Math.max(0.0, durationMs / 1000.0);
        return String.format(Locale.US, "%.1f s", seconds);
    }

    public static String formatTimestamp(long timestampMs) {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault());
        return sdf.format(new Date(timestampMs));
    }

    public static String formatShortDate(long timestampMs) {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault());
        return sdf.format(new Date(timestampMs));
    }

    public static String formatRelativeTime(long timestampMs) {
        long diff = System.currentTimeMillis() - timestampMs;
        if (diff < 60_000L) {
            return "just now";
        } else if (diff < 3_600_000L) {
            long mins = diff / 60_000L;
            return mins + "m ago";
        } else if (diff < 86_400_000L) {
            long hrs = diff / 3_600_000L;
            return hrs + "h ago";
        } else {
            long days = diff / 86_400_000L;
            return days + "d ago";
        }
    }

    public static String getQualityLabel(Context context, double downloadMbps) {
        if (downloadMbps >= 200.0) {
            return context.getString(R.string.quality_ultra);
        } else if (downloadMbps >= 80.0) {
            return context.getString(R.string.quality_excellent);
        } else if (downloadMbps >= 25.0) {
            return context.getString(R.string.quality_good);
        } else if (downloadMbps >= 8.0) {
            return context.getString(R.string.quality_fair);
        } else {
            return context.getString(R.string.quality_slow);
        }
    }

    public static int getQualityColorRes(double downloadMbps) {
        if (downloadMbps >= 80.0) {
            return R.color.zv_status_online;
        } else if (downloadMbps >= 25.0) {
            return R.color.zv_electric_blue;
        } else if (downloadMbps >= 8.0) {
            return R.color.zv_status_warning;
        } else {
            return R.color.zv_status_offline;
        }
    }

    public static double calculateMbps(long transferredBytes, long elapsedNanos) {
        if (transferredBytes <= 0 || elapsedNanos <= 0) {
            return 0.0;
        }
        double elapsedSeconds = elapsedNanos / 1_000_000_000.0;
        if (elapsedSeconds <= 0.0) {
            return 0.0;
        }
        return (transferredBytes * 8.0) / (elapsedSeconds * 1_000_000.0);
    }

    public static int normalizeRssiPercent(int rssiDbm) {
        if (rssiDbm <= -100) return 0;
        if (rssiDbm >= -50) return 100;
        return 2 * (rssiDbm + 100);
    }
}
