package com.zorvex.network.network;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.RouteInfo;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.text.TextUtils;
import com.zorvex.network.model.NetworkDetails;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;

public class NetworkInfoProvider {

    private final Context context;

    public NetworkInfoProvider(Context context) {
        this.context = context.getApplicationContext();
    }

    public boolean hasActiveInternet() {
        ConnectivityManager cm =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        Network active = cm.getActiveNetwork();
        if (active == null) return false;
        NetworkCapabilities caps = cm.getNetworkCapabilities(active);
        return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    public String getShortNetworkType() {
        NetworkDetails details = collectDetails();
        return details.getTransportType();
    }

    public NetworkDetails collectDetails() {
        NetworkDetails details = new NetworkDetails();
        ConnectivityManager cm =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) {
            return details;
        }

        Network active = cm.getActiveNetwork();
        if (active == null) {
            details.setConnected(false);
            details.setStatusText("Offline");
            details.setTransportType("Disconnected");
            return details;
        }

        NetworkCapabilities caps = cm.getNetworkCapabilities(active);
        if (caps == null) {
            details.setConnected(false);
            details.setStatusText("Offline");
            details.setTransportType("Disconnected");
            return details;
        }

        boolean hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        boolean validated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
        boolean notMetered = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED);

        details.setConnected(hasInternet);
        details.setInternetValidated(validated);
        details.setMetered(!notMetered);
        details.setDownCapacityKbps(Math.max(0, caps.getLinkDownstreamBandwidthKbps()));
        details.setUpCapacityKbps(Math.max(0, caps.getLinkUpstreamBandwidthKbps()));

        if (!hasInternet) {
            details.setStatusText("No Internet");
        } else if (validated) {
            details.setStatusText("Connected");
        } else {
            details.setStatusText("Limited Access");
        }

        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
            details.setTransportType("Wi-Fi");
            details.setWifi(true);
            populateWifiInfo(details, caps);
        } else if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
            details.setTransportType("Mobile Data");
        } else if (caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) {
            details.setTransportType("Ethernet");
        } else if (caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) {
            details.setTransportType("VPN");
        } else {
            details.setTransportType("Network");
        }

        LinkProperties lp = cm.getLinkProperties(active);
        if (lp != null) {
            populateLinkProperties(details, lp);
        }

        return details;
    }

    private void populateLinkProperties(NetworkDetails details, LinkProperties lp) {
        if (lp.getInterfaceName() != null) {
            details.setInterfaceName(lp.getInterfaceName());
        }

        for (LinkAddress linkAddr : lp.getLinkAddresses()) {
            InetAddress addr = linkAddr.getAddress();
            if (addr == null || addr.isLoopbackAddress()) continue;
            if (addr instanceof Inet4Address && details.getLocalIpv4().isEmpty()) {
                details.setLocalIpv4(addr.getHostAddress());
            } else if (addr instanceof Inet6Address && !addr.isLinkLocalAddress()
                    && details.getLocalIpv6().isEmpty()) {
                String host = addr.getHostAddress();
                if (host != null) {
                    int pct = host.indexOf('%');
                    details.setLocalIpv6(pct > 0 ? host.substring(0, pct) : host);
                }
            }
        }

        List<String> dnsList = new ArrayList<>();
        for (InetAddress dns : lp.getDnsServers()) {
            String host = dns.getHostAddress();
            if (host != null && !host.isEmpty()) {
                dnsList.add(host);
            }
        }
        details.setDnsServers(TextUtils.join(", ", dnsList));

        for (RouteInfo route : lp.getRoutes()) {
            if (route.isDefaultRoute() && route.getGateway() != null) {
                InetAddress gw = route.getGateway();
                if (gw instanceof Inet4Address && !gw.isAnyLocalAddress()) {
                    details.setGateway(gw.getHostAddress());
                    break;
                }
            }
        }
    }

    @SuppressWarnings("deprecation")
    private void populateWifiInfo(NetworkDetails details, NetworkCapabilities caps) {
        try {
            WifiInfo info = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                if (caps.getTransportInfo() instanceof WifiInfo) {
                    info = (WifiInfo) caps.getTransportInfo();
                }
            }
            if (info == null) {
                WifiManager wm = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
                if (wm != null) {
                    info = wm.getConnectionInfo();
                }
            }
            if (info != null) {
                int freq = info.getFrequency();
                int linkSpeed = info.getLinkSpeed();
                int rssi = info.getRssi();

                if (freq > 0) {
                    details.setWifiFrequencyMhz(freq);
                    details.setWifiBand(resolveWifiBand(freq));
                }
                if (linkSpeed > 0) {
                    details.setWifiLinkSpeedMbps(linkSpeed);
                }
                if (rssi > -127 && rssi <= 0) {
                    details.setWifiRssiDbm(rssi);
                }
            }
        } catch (SecurityException ignored) {
            // Respect device permission and privacy restrictions cleanly
        }
    }

    private String resolveWifiBand(int freqMhz) {
        if (freqMhz >= 5925 && freqMhz <= 7125) return "6 GHz";
        if (freqMhz >= 5150 && freqMhz <= 5895) return "5 GHz";
        if (freqMhz >= 2400 && freqMhz <= 2500) return "2.4 GHz";
        return freqMhz + " MHz";
    }
}
