package com.zorvex.network.model;

public class NetworkDetails {
    private boolean connected;
    private boolean internetValidated;
    private boolean metered;
    private String transportType;
    private String statusText;
    private String interfaceName;
    private String localIpv4;
    private String localIpv6;
    private String dnsServers;
    private String gateway;
    private int downCapacityKbps;
    private int upCapacityKbps;
    private boolean isWifi;
    private int wifiFrequencyMhz;
    private int wifiLinkSpeedMbps;
    private int wifiRssiDbm;
    private String wifiBand;

    public NetworkDetails() {
        this.transportType = "Disconnected";
        this.statusText = "Offline";
        this.interfaceName = "";
        this.localIpv4 = "";
        this.localIpv6 = "";
        this.dnsServers = "";
        this.gateway = "";
        this.wifiBand = "";
        this.wifiFrequencyMhz = -1;
        this.wifiLinkSpeedMbps = -1;
        this.wifiRssiDbm = -127;
    }

    public boolean isConnected() { return connected; }
    public void setConnected(boolean connected) { this.connected = connected; }

    public boolean isInternetValidated() { return internetValidated; }
    public void setInternetValidated(boolean internetValidated) { this.internetValidated = internetValidated; }

    public boolean isMetered() { return metered; }
    public void setMetered(boolean metered) { this.metered = metered; }

    public String getTransportType() { return transportType; }
    public void setTransportType(String transportType) { this.transportType = transportType; }

    public String getStatusText() { return statusText; }
    public void setStatusText(String statusText) { this.statusText = statusText; }

    public String getInterfaceName() { return interfaceName; }
    public void setInterfaceName(String interfaceName) { this.interfaceName = interfaceName; }

    public String getLocalIpv4() { return localIpv4; }
    public void setLocalIpv4(String localIpv4) { this.localIpv4 = localIpv4; }

    public String getLocalIpv6() { return localIpv6; }
    public void setLocalIpv6(String localIpv6) { this.localIpv6 = localIpv6; }

    public String getDnsServers() { return dnsServers; }
    public void setDnsServers(String dnsServers) { this.dnsServers = dnsServers; }

    public String getGateway() { return gateway; }
    public void setGateway(String gateway) { this.gateway = gateway; }

    public int getDownCapacityKbps() { return downCapacityKbps; }
    public void setDownCapacityKbps(int downCapacityKbps) { this.downCapacityKbps = downCapacityKbps; }

    public int getUpCapacityKbps() { return upCapacityKbps; }
    public void setUpCapacityKbps(int upCapacityKbps) { this.upCapacityKbps = upCapacityKbps; }

    public boolean isWifi() { return isWifi; }
    public void setWifi(boolean wifi) { isWifi = wifi; }

    public int getWifiFrequencyMhz() { return wifiFrequencyMhz; }
    public void setWifiFrequencyMhz(int wifiFrequencyMhz) { this.wifiFrequencyMhz = wifiFrequencyMhz; }

    public int getWifiLinkSpeedMbps() { return wifiLinkSpeedMbps; }
    public void setWifiLinkSpeedMbps(int wifiLinkSpeedMbps) { this.wifiLinkSpeedMbps = wifiLinkSpeedMbps; }

    public int getWifiRssiDbm() { return wifiRssiDbm; }
    public void setWifiRssiDbm(int wifiRssiDbm) { this.wifiRssiDbm = wifiRssiDbm; }

    public String getWifiBand() { return wifiBand; }
    public void setWifiBand(String wifiBand) { this.wifiBand = wifiBand; }
}
