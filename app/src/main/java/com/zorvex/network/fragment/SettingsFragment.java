package com.zorvex.network.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.zorvex.network.R;
import com.zorvex.network.databinding.FragmentSettingsBinding;
import com.zorvex.network.activity.AboutActivity;
import com.zorvex.network.manager.PreferencesManager;
import com.zorvex.network.network.EndpointConfig;
import com.zorvex.network.utils.Constants;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;
    private PreferencesManager prefs;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        prefs = new PreferencesManager(requireContext());

        loadState();
        bindListeners();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void loadState() {
        String profile = prefs.getEndpointProfile();
        if (Constants.PROFILE_CLOUDFLARE_LIGHT.equals(profile)) {
            binding.rbCfLight.setChecked(true);
            binding.layoutCustomUrls.setVisibility(View.GONE);
        } else if (Constants.PROFILE_CUSTOM.equals(profile)) {
            binding.rbCustomEndpoint.setChecked(true);
            binding.layoutCustomUrls.setVisibility(View.VISIBLE);
        } else {
            binding.rbCfGlobal.setChecked(true);
            binding.layoutCustomUrls.setVisibility(View.GONE);
        }

        binding.etCustomPing.setText(prefs.getCustomPingUrl());
        binding.etCustomDownload.setText(prefs.getCustomDownloadUrl());
        binding.etCustomUpload.setText(prefs.getCustomUploadUrl());

        long payload = prefs.getPayloadBytes();
        if (payload == Constants.PAYLOAD_10MB) {
            binding.chip10mb.setChecked(true);
        } else if (payload == Constants.PAYLOAD_50MB) {
            binding.chip50mb.setChecked(true);
        } else {
            binding.chip25mb.setChecked(true);
        }

        boolean useMb = prefs.isUseMbPerSec();
        binding.switchUnitMbs.setChecked(useMb);
        updateUnitHint(useMb);

        binding.switchAutosave.setChecked(prefs.isAutoSave());
    }

    private void bindListeners() {
        binding.rgEndpointProfile.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rb_cf_light) {
                prefs.setEndpointProfile(Constants.PROFILE_CLOUDFLARE_LIGHT);
                binding.layoutCustomUrls.setVisibility(View.GONE);
            } else if (checkedId == R.id.rb_custom_endpoint) {
                prefs.setEndpointProfile(Constants.PROFILE_CUSTOM);
                binding.layoutCustomUrls.setVisibility(View.VISIBLE);
            } else {
                prefs.setEndpointProfile(Constants.PROFILE_CLOUDFLARE_GLOBAL);
                binding.layoutCustomUrls.setVisibility(View.GONE);
            }
        });

        binding.btnSaveEndpoints.setOnClickListener(v -> saveCustomEndpoints());

        binding.chipGroupPayload.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.contains(R.id.chip_10mb)) {
                prefs.setPayloadBytes(Constants.PAYLOAD_10MB);
            } else if (checkedIds.contains(R.id.chip_50mb)) {
                prefs.setPayloadBytes(Constants.PAYLOAD_50MB);
            } else {
                prefs.setPayloadBytes(Constants.PAYLOAD_25MB);
            }
        });

        binding.switchUnitMbs.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.setUseMbPerSec(isChecked);
            updateUnitHint(isChecked);
        });

        binding.switchAutosave.setOnCheckedChangeListener((buttonView, isChecked) ->
                prefs.setAutoSave(isChecked));

        binding.rowAbout.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AboutActivity.class)));
    }

    private void saveCustomEndpoints() {
        String ping = binding.etCustomPing.getText() != null
                ? binding.etCustomPing.getText().toString().trim() : "";
        String dl = binding.etCustomDownload.getText() != null
                ? binding.etCustomDownload.getText().toString().trim() : "";
        String ul = binding.etCustomUpload.getText() != null
                ? binding.etCustomUpload.getText().toString().trim() : "";

        if (!EndpointConfig.isValidHttpsUrl(ping)
                || !EndpointConfig.isValidHttpsUrl(dl)
                || !EndpointConfig.isValidHttpsUrl(ul)) {
            Toast.makeText(requireContext(), R.string.err_invalid_url, Toast.LENGTH_LONG).show();
            return;
        }

        prefs.setCustomPingUrl(ping);
        prefs.setCustomDownloadUrl(dl);
        prefs.setCustomUploadUrl(ul);
        prefs.setEndpointProfile(Constants.PROFILE_CUSTOM);
        Toast.makeText(requireContext(), R.string.settings_endpoints_saved, Toast.LENGTH_SHORT).show();
    }

    private void updateUnitHint(boolean useMbPerSec) {
        binding.tvUnitHint.setText(useMbPerSec
                ? "Megabytes per second (MB/s)"
                : "Megabits per second (Mbps)");
    }
}
