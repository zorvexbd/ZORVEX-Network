package com.zorvex.network.activity;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import com.zorvex.network.R;
import com.zorvex.network.databinding.ActivityResultsBinding;
import com.zorvex.network.manager.PreferencesManager;
import com.zorvex.network.utils.Constants;
import com.zorvex.network.utils.FormatUtils;

public class ResultsActivity extends AppCompatActivity {

    private ActivityResultsBinding binding;
    private double downloadMbps;
    private double uploadMbps;
    private double pingMs;
    private double jitterMs;
    private long timestamp;
    private String networkType;
    private String serverName;
    private long downloadBytes;
    private long uploadBytes;
    private long durationMs;
    private boolean useMbPerSec;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        binding = ActivityResultsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootResults, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        PreferencesManager prefs = new PreferencesManager(this);
        useMbPerSec = prefs.isUseMbPerSec();

        Intent intent = getIntent();
        downloadMbps = intent.getDoubleExtra(Constants.EXTRA_DOWNLOAD_MBPS, 0.0);
        uploadMbps = intent.getDoubleExtra(Constants.EXTRA_UPLOAD_MBPS, 0.0);
        pingMs = intent.getDoubleExtra(Constants.EXTRA_PING_MS, 0.0);
        jitterMs = intent.getDoubleExtra(Constants.EXTRA_JITTER_MS, 0.0);
        timestamp = intent.getLongExtra(Constants.EXTRA_TIMESTAMP, System.currentTimeMillis());
        networkType = intent.getStringExtra(Constants.EXTRA_NETWORK_TYPE);
        serverName = intent.getStringExtra(Constants.EXTRA_SERVER_NAME);
        downloadBytes = intent.getLongExtra(Constants.EXTRA_DOWNLOAD_BYTES, 0L);
        uploadBytes = intent.getLongExtra(Constants.EXTRA_UPLOAD_BYTES, 0L);
        durationMs = intent.getLongExtra(Constants.EXTRA_DURATION_MS, 0L);

        bindData();

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnShare.setOnClickListener(v -> shareResult());
        binding.btnRunAgain.setOnClickListener(v -> {
            Intent restart = new Intent(this, MainActivity.class);
            restart.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            restart.putExtra(MainActivity.EXTRA_START_TEST, true);
            startActivity(restart);
            finish();
        });
    }

    private void bindData() {
        String unit = getString(useMbPerSec ? R.string.unit_mbs : R.string.unit_mbps);

        binding.tvResultDownloadHero.setText(FormatUtils.formatSpeed(downloadMbps, useMbPerSec));
        binding.tvResultUnitHero.setText(unit);

        String quality = FormatUtils.getQualityLabel(this, downloadMbps);
        int qualityColor = ContextCompat.getColor(this, FormatUtils.getQualityColorRes(downloadMbps));
        binding.tvQualityBadge.setText(quality);
        binding.tvQualityBadge.setTextColor(qualityColor);

        binding.tvResultDownload.setText(FormatUtils.formatSpeed(downloadMbps, useMbPerSec));
        binding.tvResultDlUnit.setText(unit);
        binding.tvResultUpload.setText(FormatUtils.formatSpeed(uploadMbps, useMbPerSec));
        binding.tvResultUlUnit.setText(unit);
        binding.tvResultPing.setText(FormatUtils.formatLatency(pingMs));
        binding.tvResultJitter.setText(FormatUtils.formatLatency(jitterMs));

        binding.tvMetaServer.setText(serverName != null && !serverName.isEmpty() ? serverName : getString(R.string.dash_value));
        binding.tvMetaNetwork.setText(networkType != null && !networkType.isEmpty() ? networkType : getString(R.string.dash_value));
        binding.tvMetaDlBytes.setText(FormatUtils.formatBytes(downloadBytes));
        binding.tvMetaUlBytes.setText(FormatUtils.formatBytes(uploadBytes));
        binding.tvMetaDuration.setText(FormatUtils.formatDuration(durationMs));
        binding.tvMetaTimestamp.setText(FormatUtils.formatTimestamp(timestamp));
    }

    private void shareResult() {
        String dl = FormatUtils.formatSpeedWithUnit(this, downloadMbps, useMbPerSec);
        String ul = FormatUtils.formatSpeedWithUnit(this, uploadMbps, useMbPerSec);
        String ping = FormatUtils.formatLatency(pingMs) + " ms";
        String jitter = FormatUtils.formatLatency(jitterMs) + " ms";
        String text = "ZORVEX Network Speed Test\n"
                + "Download: " + dl + "\n"
                + "Upload: " + ul + "\n"
                + "Ping: " + ping + " | Jitter: " + jitter + "\n"
                + "Network: " + (networkType != null ? networkType : "Unknown") + "\n"
                + "Server: " + (serverName != null ? serverName : "Auto") + "\n"
                + Constants.WEBSITE_URL;

        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(send, getString(R.string.results_share)));
    }
}
