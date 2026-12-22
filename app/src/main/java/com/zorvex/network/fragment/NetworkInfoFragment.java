package com.zorvex.network.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.zorvex.network.R;
import com.zorvex.network.databinding.FragmentNetworkInfoBinding;
import com.zorvex.network.manager.NetworkMonitorManager;
import com.zorvex.network.model.NetworkDetails;
import com.zorvex.network.network.NetworkInfoProvider;
import com.zorvex.network.utils.FormatUtils;

public class NetworkInfoFragment extends Fragment {

    private FragmentNetworkInfoBinding binding;
    private NetworkInfoProvider provider;
    private NetworkMonitorManager monitorManager;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentNetworkInfoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        provider = new NetworkInfoProvider(requireContext());
        monitorManager = new NetworkMonitorManager(requireContext());

        binding.swipeNetwork.setColorSchemeResources(R.color.zv_electric_blue, R.color.zv_neon_purple);
        binding.swipeNetwork.setProgressBackgroundColorSchemeResource(R.color.zv_surface_card_elevated);
        binding.swipeNetwork.setOnRefreshListener(() -> {
            renderDetails();
            binding.swipeNetwork.setRefreshing(false);
        });

        binding.btnRefreshNetwork.setOnClickListener(v -> renderDetails());

        renderDetails();
    }

    @Override
    public void onStart() {
        super.onStart();
        if (monitorManager != null) {
            monitorManager.startMonitoring(() -> {
                if (binding != null && isAdded()) {
                    renderDetails();
                }
            });
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        if (monitorManager != null) {
            monitorManager.stopMonitoring();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void renderDetails() {
        if (binding == null || !isAdded()) return;
        NetworkDetails d = provider.collectDetails();
        String unavailable = getString(R.string.network_unavailable);

        binding.tvNetHeroStatus.setText(d.getStatusText());
        int statusColor;
        if (!d.isConnected()) {
            statusColor = ContextCompat.getColor(requireContext(), R.color.zv_status_offline);
        } else if (d.isInternetValidated()) {
            statusColor = ContextCompat.getColor(requireContext(), R.color.zv_status_online);
        } else {
            statusColor = ContextCompat.getColor(requireContext(), R.color.zv_status_warning);
        }
        binding.tvNetHeroStatus.setTextColor(statusColor);
        binding.tvNetHeroTransport.setText(d.getTransportType());

        if (d.isWifi() && d.getWifiRssiDbm() > -127) {
            int pct = FormatUtils.normalizeRssiPercent(d.getWifiRssiDbm());
            binding.signalMeter.setStrengthPercent(pct);
            binding.tvNetSignalPct.setText(pct + "%");
        } else if (d.isConnected()) {
            binding.signalMeter.setStrengthPercent(d.isInternetValidated() ? 80 : 40);
            binding.tvNetSignalPct.setText(d.isInternetValidated() ? "Active" : "Limited");
        } else {
            binding.signalMeter.setStrengthPercent(0);
            binding.tvNetSignalPct.setText("0%");
        }

        binding.tvNetStatus.setText(d.getStatusText());
        binding.tvNetTransport.setText(d.getTransportType());
        binding.tvNetValidated.setText(d.isInternetValidated() ? "Yes" : "No");
        binding.tvNetMetered.setText(d.isMetered() ? "Yes" : "No");
        binding.tvNetInterface.setText(!d.getInterfaceName().isEmpty() ? d.getInterfaceName() : unavailable);

        binding.tvNetIpv4.setText(!d.getLocalIpv4().isEmpty() ? d.getLocalIpv4() : unavailable);
        binding.tvNetIpv6.setText(!d.getLocalIpv6().isEmpty() ? d.getLocalIpv6() : unavailable);
        binding.tvNetDns.setText(!d.getDnsServers().isEmpty() ? d.getDnsServers() : unavailable);
        binding.tvNetGateway.setText(!d.getGateway().isEmpty() ? d.getGateway() : unavailable);

        if (d.isWifi()) {
            binding.tvWifiFreq.setText(d.getWifiFrequencyMhz() > 0
                    ? d.getWifiFrequencyMhz() + " MHz" : unavailable);
            binding.tvWifiBand.setText(!d.getWifiBand().isEmpty() ? d.getWifiBand() : unavailable);
            binding.tvWifiLink.setText(d.getWifiLinkSpeedMbps() > 0
                    ? d.getWifiLinkSpeedMbps() + " Mbps" : unavailable);
            binding.tvWifiRssi.setText(d.getWifiRssiDbm() > -127
                    ? d.getWifiRssiDbm() + " dBm" : unavailable);
        } else {
            String note = getString(R.string.network_wifi_only);
            binding.tvWifiFreq.setText(note);
            binding.tvWifiBand.setText(unavailable);
            binding.tvWifiLink.setText(unavailable);
            binding.tvWifiRssi.setText(unavailable);
        }

        binding.tvCapDown.setText(d.getDownCapacityKbps() > 0
                ? String.format("%.1f Mbps", d.getDownCapacityKbps() / 1000.0) : unavailable);
        binding.tvCapUp.setText(d.getUpCapacityKbps() > 0
                ? String.format("%.1f Mbps", d.getUpCapacityKbps() / 1000.0) : unavailable);
    }
}
