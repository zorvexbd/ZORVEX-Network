package com.zorvex.network.activity;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import com.zorvex.network.R;
import com.zorvex.network.databinding.ActivityMainBinding;
import com.zorvex.network.fragment.HistoryFragment;
import com.zorvex.network.fragment.HomeFragment;
import com.zorvex.network.fragment.NetworkInfoFragment;
import com.zorvex.network.fragment.SettingsFragment;
import com.zorvex.network.fragment.SpeedTestFragment;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_START_TEST = "extra_start_test";
    private static final String KEY_SELECTED_TAB = "selected_tab";

    private ActivityMainBinding binding;
    private int currentTabId = R.id.nav_home;
    private boolean autoStartSpeedTest = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Edge-to-edge WindowInsets handling for status bar & gesture/3-button nav bar
        ViewCompat.setOnApplyWindowInsetsListener(binding.rootMain, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            binding.fragmentContainer.setPadding(bars.left, bars.top, bars.right, 0);
            binding.bottomNavigation.setPadding(bars.left, 0, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == currentTabId && getSupportFragmentManager().findFragmentById(R.id.fragment_container) != null) {
                return true;
            }
            switchToTab(id, false);
            return true;
        });

        if (savedInstanceState != null) {
            currentTabId = savedInstanceState.getInt(KEY_SELECTED_TAB, R.id.nav_home);
        } else {
            switchToTab(R.id.nav_home, false);
        }

        if (getIntent() != null && getIntent().getBooleanExtra(EXTRA_START_TEST, false)) {
            openSpeedTestAndStart();
        }
    }

    @Override
    protected void onNewIntent(android.content.Intent intent) {
        super.onNewIntent(intent);
        if (intent != null && intent.getBooleanExtra(EXTRA_START_TEST, false)) {
            openSpeedTestAndStart();
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_SELECTED_TAB, currentTabId);
    }

    public void openSpeedTestAndStart() {
        autoStartSpeedTest = true;
        currentTabId = R.id.nav_test;
        binding.bottomNavigation.setSelectedItemId(R.id.nav_test);
        switchToTab(R.id.nav_test, true);
    }

    public void openNetworkTab() {
        binding.bottomNavigation.setSelectedItemId(R.id.nav_network);
    }

    public boolean consumeAutoStartFlag() {
        boolean val = autoStartSpeedTest;
        autoStartSpeedTest = false;
        return val;
    }

    private void switchToTab(int tabId, boolean startTestImmediately) {
        currentTabId = tabId;
        Fragment target;
        if (tabId == R.id.nav_test) {
            target = SpeedTestFragment.newInstance(startTestImmediately);
        } else if (tabId == R.id.nav_history) {
            target = new HistoryFragment();
        } else if (tabId == R.id.nav_network) {
            target = new NetworkInfoFragment();
        } else if (tabId == R.id.nav_settings) {
            target = new SettingsFragment();
        } else {
            target = new HomeFragment();
        }

        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.fragment_container, target)
                .commit();
    }
}
