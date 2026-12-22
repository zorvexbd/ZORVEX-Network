package com.zorvex.network.manager;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.Handler;
import android.os.Looper;
import androidx.annotation.NonNull;

public class NetworkMonitorManager {

    public interface Callback {
        void onNetworkChanged();
    }

    private final ConnectivityManager connectivityManager;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private ConnectivityManager.NetworkCallback networkCallback;
    private boolean registered = false;

    public NetworkMonitorManager(Context context) {
        this.connectivityManager = (ConnectivityManager) context
                .getApplicationContext()
                .getSystemService(Context.CONNECTIVITY_SERVICE);
    }

    public void startMonitoring(Callback callback) {
        if (connectivityManager == null || registered) {
            return;
        }
        networkCallback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(@NonNull Network network) {
                mainHandler.post(callback::onNetworkChanged);
            }

            @Override
            public void onLost(@NonNull Network network) {
                mainHandler.post(callback::onNetworkChanged);
            }

            @Override
            public void onCapabilitiesChanged(
                    @NonNull Network network,
                    @NonNull NetworkCapabilities caps
            ) {
                mainHandler.post(callback::onNetworkChanged);
            }
        };

        try {
            NetworkRequest request = new NetworkRequest.Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .build();
            connectivityManager.registerNetworkCallback(request, networkCallback);
            registered = true;
        } catch (Exception ignored) {
            registered = false;
        }
    }

    public void stopMonitoring() {
        if (connectivityManager != null && registered && networkCallback != null) {
            try {
                connectivityManager.unregisterNetworkCallback(networkCallback);
            } catch (Exception ignored) {
            }
            registered = false;
        }
    }
}
