package com.zorvex.network.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.zorvex.network.R;
import com.zorvex.network.databinding.FragmentSpeedTestBinding;
import com.zorvex.network.activity.MainActivity;
import com.zorvex.network.activity.ResultsActivity;
import com.zorvex.network.manager.PreferencesManager;
import com.zorvex.network.model.SpeedTestProgress;
import com.zorvex.network.model.SpeedTestProgress.Phase;
import com.zorvex.network.model.SpeedTestResult;
import com.zorvex.network.model.TestEndpoint;
import com.zorvex.network.network.EndpointConfig;
import com.zorvex.network.repository.SpeedTestRepository;
import com.zorvex.network.speedtest.SpeedTestEngine;
import com.zorvex.network.speedtest.SpeedTestListener;
import com.zorvex.network.utils.Constants;
import com.zorvex.network.utils.FormatUtils;

public class SpeedTestFragment extends Fragment implements SpeedTestListener {

    private static final String ARG_AUTO_START = "arg_auto_start";

    private FragmentSpeedTestBinding binding;
    private SpeedTestEngine engine;
    private PreferencesManager preferencesManager;
    private SpeedTestRepository repository;
    private SpeedTestResult lastCompletedResult;
    private boolean autoStartRequested = false;

    public static SpeedTestFragment newInstance(boolean autoStart) {
        SpeedTestFragment fragment = new SpeedTestFragment();
        Bundle args = new Bundle();
        args.putBoolean(ARG_AUTO_START, autoStart);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            autoStartRequested = getArguments().getBoolean(ARG_AUTO_START, false);
        }
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentSpeedTestBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        preferencesManager = new PreferencesManager(requireContext());
        repository = new SpeedTestRepository(requireContext());
        engine = new SpeedTestEngine(requireContext());

        TestEndpoint endpoint = EndpointConfig.resolveActiveEndpoint(preferencesManager);
        binding.tvTestEndpoint.setText(endpoint.getDisplayName());
        binding.gaugeLive.setUseMbPerSec(preferencesManager.isUseMbPerSec());
        binding.gaugeLive.setPhaseLabel(getString(R.string.phase_idle), R.color.zv_electric_blue);

        binding.btnTestAction.setOnClickListener(v -> {
            if (engine.isRunning()) {
                engine.cancel();
            } else {
                startLiveTest();
            }
        });

        binding.btnViewResults.setOnClickListener(v -> {
            if (lastCompletedResult != null) {
                openResultsActivity(lastCompletedResult);
            }
        });

        boolean shouldStart = autoStartRequested;
        if (getActivity() instanceof MainActivity) {
            shouldStart = shouldStart || ((MainActivity) getActivity()).consumeAutoStartFlag();
        }
        autoStartRequested = false;

        if (shouldStart) {
            view.post(this::startLiveTest);
        }
    }

    @Override
    public void onDestroyView() {
        if (engine != null) {
            engine.shutdown();
        }
        binding = null;
        super.onDestroyView();
    }

    private void startLiveTest() {
        if (binding == null || engine.isRunning()) return;
        lastCompletedResult = null;
        TestEndpoint endpoint = EndpointConfig.resolveActiveEndpoint(preferencesManager);

        binding.bannerError.setVisibility(View.GONE);
        binding.btnViewResults.setVisibility(View.GONE);
        binding.tvTestEndpoint.setText(endpoint.getDisplayName());
        binding.gaugeLive.setUseMbPerSec(preferencesManager.isUseMbPerSec());
        binding.gaugeLive.setSpeed(0.0, false);
        binding.gaugeLive.setAccentColors(R.color.zv_electric_blue, R.color.zv_cyan_accent);
        binding.gaugeLive.setPulsing(true);
        binding.graphThroughput.clear();
        binding.pbDownload.setProgress(0);
        binding.pbUpload.setProgress(0);
        binding.tvDlPct.setText("0%");
        binding.tvUlPct.setText("0%");
        binding.tvLiveDl.setText(R.string.dash_value);
        binding.tvLiveUl.setText(R.string.dash_value);
        binding.tvLivePing.setText(R.string.dash_value);
        binding.tvLiveJitter.setText(R.string.dash_value);

        setCancelButtonState(true);
        engine.startTest(endpoint, this);
    }

    @Override
    public void onProgress(SpeedTestProgress p) {
        if (binding == null || !isAdded()) return;
        boolean useMb = preferencesManager.isUseMbPerSec();

        binding.pbDownload.setProgress(p.getDownloadProgress());
        binding.pbUpload.setProgress(p.getUploadProgress());
        binding.tvDlPct.setText(p.getDownloadProgress() + "%");
        binding.tvUlPct.setText(p.getUploadProgress() + "%");

        if (p.getPingMs() > 0) {
            binding.tvLivePing.setText(FormatUtils.formatLatency(p.getPingMs()) + " ms");
        }
        if (p.getJitterMs() > 0) {
            binding.tvLiveJitter.setText(FormatUtils.formatLatency(p.getJitterMs()) + " ms");
        }
        if (p.getDownloadMbps() > 0) {
            binding.tvLiveDl.setText(FormatUtils.formatSpeedWithUnit(requireContext(), p.getDownloadMbps(), useMb));
        }
        if (p.getUploadMbps() > 0) {
            binding.tvLiveUl.setText(FormatUtils.formatSpeedWithUnit(requireContext(), p.getUploadMbps(), useMb));
        }

        Phase phase = p.getPhase();
        switch (phase) {
            case CONNECTIVITY_CHECK:
                binding.gaugeLive.setPhaseLabel(getString(R.string.phase_connectivity), R.color.zv_electric_blue);
                binding.tvPhaseStatus.setText(R.string.phase_connectivity);
                binding.gaugeLive.setPulsing(true);
                break;
            case VALIDATING:
                binding.gaugeLive.setPhaseLabel(getString(R.string.phase_validating), R.color.zv_cyan_accent);
                binding.tvPhaseStatus.setText(R.string.phase_validating);
                binding.gaugeLive.setPulsing(true);
                break;
            case PING:
                binding.gaugeLive.setPhaseLabel(getString(R.string.phase_ping), R.color.zv_cyan_accent);
                binding.tvPhaseStatus.setText(R.string.phase_ping);
                binding.gaugeLive.setPulsing(true);
                break;
            case JITTER:
                binding.gaugeLive.setPhaseLabel(getString(R.string.phase_jitter), R.color.zv_status_warning);
                binding.tvPhaseStatus.setText(R.string.phase_jitter);
                binding.gaugeLive.setPulsing(true);
                break;
            case DOWNLOAD:
                binding.gaugeLive.setPulsing(false);
                binding.gaugeLive.setAccentColors(R.color.zv_cyan_accent, R.color.zv_electric_blue);
                binding.gaugeLive.setPhaseLabel(getString(R.string.label_download), R.color.zv_electric_blue);
                binding.gaugeLive.setSpeed(p.getCurrentMbps(), true);
                binding.graphThroughput.setAccentColorRes(R.color.zv_electric_blue);
                binding.graphThroughput.setSamples(p.getSamples());
                binding.tvPhaseStatus.setText(getString(R.string.phase_download) + " • "
                        + FormatUtils.formatBytes(p.getDownloadBytes()));
                break;
            case UPLOAD:
                binding.gaugeLive.setPulsing(false);
                binding.gaugeLive.setAccentColors(R.color.zv_electric_blue, R.color.zv_neon_purple);
                binding.gaugeLive.setPhaseLabel(getString(R.string.label_upload), R.color.zv_neon_purple);
                binding.gaugeLive.setSpeed(p.getCurrentMbps(), true);
                binding.graphThroughput.setAccentColorRes(R.color.zv_neon_purple);
                binding.graphThroughput.setSamples(p.getSamples());
                binding.tvPhaseStatus.setText(getString(R.string.phase_upload) + " • "
                        + FormatUtils.formatBytes(p.getUploadBytes()));
                break;
            default:
                break;
        }
    }

    @Override
    public void onComplete(SpeedTestResult result, SpeedTestProgress finalProgress) {
        if (binding == null || !isAdded()) return;
        lastCompletedResult = result;
        boolean useMb = preferencesManager.isUseMbPerSec();

        binding.gaugeLive.setPulsing(false);
        binding.gaugeLive.setAccentColors(R.color.zv_electric_blue, R.color.zv_neon_purple);
        binding.gaugeLive.setPhaseLabel(getString(R.string.phase_complete), R.color.zv_status_online);
        binding.gaugeLive.setSpeed(result.getDownloadMbps(), true);
        binding.tvLiveDl.setText(FormatUtils.formatSpeedWithUnit(requireContext(), result.getDownloadMbps(), useMb));
        binding.tvLiveUl.setText(FormatUtils.formatSpeedWithUnit(requireContext(), result.getUploadMbps(), useMb));
        binding.tvLivePing.setText(FormatUtils.formatLatency(result.getPingMs()) + " ms");
        binding.tvLiveJitter.setText(FormatUtils.formatLatency(result.getJitterMs()) + " ms");
        binding.pbDownload.setProgress(100);
        binding.pbUpload.setProgress(100);
        binding.tvDlPct.setText("100%");
        binding.tvUlPct.setText("100%");
        binding.tvPhaseStatus.setText(getString(R.string.phase_complete) + " • "
                + FormatUtils.formatDuration(result.getDurationMs()));

        setCancelButtonState(false);
        binding.btnTestAction.setText(R.string.btn_run_again);
        binding.btnViewResults.setVisibility(View.VISIBLE);

        if (preferencesManager.isAutoSave()) {
            repository.insertResult(result, rowId -> result.setId(rowId));
        }

        openResultsActivity(result);
    }

    @Override
    public void onCancelled() {
        if (binding == null || !isAdded()) return;
        binding.gaugeLive.setPulsing(false);
        binding.gaugeLive.setPhaseLabel(getString(R.string.phase_cancelled), R.color.zv_status_warning);
        binding.tvPhaseStatus.setText(R.string.phase_cancelled);
        setCancelButtonState(false);
        binding.btnTestAction.setText(R.string.btn_start_test);
    }

    @Override
    public void onError(String message, SpeedTestProgress errorProgress) {
        if (binding == null || !isAdded()) return;
        binding.gaugeLive.setPulsing(false);
        binding.gaugeLive.setPhaseLabel(getString(R.string.phase_error), R.color.zv_status_offline);
        binding.tvPhaseStatus.setText(R.string.phase_error);
        binding.tvErrorMessage.setText(message);
        binding.bannerError.setVisibility(View.VISIBLE);
        setCancelButtonState(false);
        binding.btnTestAction.setText(R.string.btn_run_again);
    }

    private void setCancelButtonState(boolean running) {
        if (running) {
            binding.btnTestAction.setBackgroundResource(R.drawable.bg_btn_cancel);
            binding.btnTestAction.setTextColor(getResources().getColor(R.color.zv_status_offline, null));
            binding.btnTestAction.setText(R.string.btn_cancel_test);
        } else {
            binding.btnTestAction.setBackgroundResource(R.drawable.bg_btn_primary_gradient);
            binding.btnTestAction.setTextColor(getResources().getColor(R.color.white, null));
            binding.btnTestAction.setText(R.string.btn_start_test);
        }
    }

    private void openResultsActivity(SpeedTestResult result) {
        if (!isAdded()) return;
        Intent intent = new Intent(requireContext(), ResultsActivity.class);
        intent.putExtra(Constants.EXTRA_RESULT_ID, result.getId());
        intent.putExtra(Constants.EXTRA_DOWNLOAD_MBPS, result.getDownloadMbps());
        intent.putExtra(Constants.EXTRA_UPLOAD_MBPS, result.getUploadMbps());
        intent.putExtra(Constants.EXTRA_PING_MS, result.getPingMs());
        intent.putExtra(Constants.EXTRA_JITTER_MS, result.getJitterMs());
        intent.putExtra(Constants.EXTRA_TIMESTAMP, result.getTimestamp());
        intent.putExtra(Constants.EXTRA_NETWORK_TYPE, result.getNetworkType());
        intent.putExtra(Constants.EXTRA_SERVER_NAME, result.getServerName());
        intent.putExtra(Constants.EXTRA_DOWNLOAD_BYTES, result.getDownloadBytes());
        intent.putExtra(Constants.EXTRA_UPLOAD_BYTES, result.getUploadBytes());
        intent.putExtra(Constants.EXTRA_DURATION_MS, result.getDurationMs());
        startActivity(intent);
    }
}
