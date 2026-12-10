package com.darkmods.aboutdev;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.Toast;

public class MainActivity extends Activity {

    private static final int MAX_CONTENT_WIDTH_DP = 520;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configureSystemBars();
        setContentView(R.layout.activity_main);

        applyWindowInsets();
        applyResponsiveMaxWidth();
        setupActions();
    }

    @SuppressWarnings("deprecation")
    private void configureSystemBars() {
        Window window = getWindow();
        if (window != null && Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            int bgColor = getColor(R.color.bg_obsidian);
            window.setStatusBarColor(bgColor);
            window.setNavigationBarColor(bgColor);
        }
    }

    private void applyWindowInsets() {
        final View rootView = findViewById(R.id.root_scroll);
        if (rootView == null) {
            return;
        }
        rootView.setOnApplyWindowInsetsListener((view, insets) -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                android.graphics.Insets systemBars = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()
                );
                view.setPadding(
                        systemBars.left,
                        systemBars.top,
                        systemBars.right,
                        systemBars.bottom
                );
            } else {
                view.setPadding(
                        insets.getSystemWindowInsetLeft(),
                        insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(),
                        insets.getSystemWindowInsetBottom()
                );
            }
            return insets;
        });
        rootView.requestApplyInsets();
    }

    private void applyResponsiveMaxWidth() {
        View contentContainer = findViewById(R.id.content_container);
        if (contentContainer == null) {
            return;
        }
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        int maxWidthPx = Math.round(MAX_CONTENT_WIDTH_DP * metrics.density);
        int horizontalPaddingPx = Math.round(48 * metrics.density);
        int availableWidth = metrics.widthPixels - horizontalPaddingPx;

        ViewGroup.LayoutParams params = contentContainer.getLayoutParams();
        if (params != null) {
            params.width = availableWidth > maxWidthPx
                    ? maxWidthPx
                    : ViewGroup.LayoutParams.MATCH_PARENT;
            contentContainer.setLayoutParams(params);
        }
    }

    private void setupActions() {
        View btnJoinTelegram = findViewById(R.id.btn_join_telegram);
        View btnContactDeveloper = findViewById(R.id.btn_contact_developer);
        View btnShareApp = findViewById(R.id.btn_share_app);

        btnJoinTelegram.setOnClickListener(
                v -> openUrl(getString(R.string.url_telegram_channel))
        );

        btnContactDeveloper.setOnClickListener(
                v -> openUrl(getString(R.string.url_contact_developer))
        );

        btnShareApp.setOnClickListener(v -> shareApp());
    }

    private void openUrl(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.error_no_browser, Toast.LENGTH_SHORT).show();
        }
    }

    private void shareApp() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.share_subject));
        shareIntent.putExtra(Intent.EXTRA_TEXT, getString(R.string.share_text));

        Intent chooser = Intent.createChooser(
                shareIntent,
                getString(R.string.share_chooser_title)
        );
        try {
            startActivity(chooser);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.error_no_browser, Toast.LENGTH_SHORT).show();
        }
    }
}
