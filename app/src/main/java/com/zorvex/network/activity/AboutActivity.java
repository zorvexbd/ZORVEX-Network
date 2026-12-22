package com.zorvex.network.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import com.zorvex.network.BuildConfig;
import com.zorvex.network.R;
import com.zorvex.network.databinding.ActivityAboutBinding;
import com.zorvex.network.utils.Constants;

public class AboutActivity extends AppCompatActivity {

    private ActivityAboutBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        binding = ActivityAboutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootAbout, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        binding.tvAboutVersion.setText(getString(R.string.version_label, BuildConfig.VERSION_NAME));
        binding.tvAboutPackage.setText(getPackageName());

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnVisitWebsite.setOnClickListener(v -> {
            try {
                Intent browser = new Intent(Intent.ACTION_VIEW, Uri.parse(Constants.WEBSITE_URL));
                startActivity(browser);
            } catch (Exception e) {
                Toast.makeText(this, R.string.about_open_error, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
