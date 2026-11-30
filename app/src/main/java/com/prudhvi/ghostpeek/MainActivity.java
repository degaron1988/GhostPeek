package com.prudhvi.ghostpeek;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    TextView status;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(48, 64, 48, 48);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView title = new TextView(this);
        title.setText("👻 Ghost Peek"); title.setTextSize(30);
        box.addView(title);
        TextView details = new TextView(this);
        details.setText("A friendly ghost appears for 4 seconds every 10 minutes while the screen is on. You can stop it any time.");
        details.setTextSize(17); details.setPadding(0, 32, 0, 32);
        box.addView(details);
        status = new TextView(this); status.setTextSize(16); box.addView(status);
        Button start = new Button(this); start.setText("Start ghost"); box.addView(start);
        Button stop = new Button(this); stop.setText("Stop ghost"); box.addView(stop);
        start.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent permission = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivity(permission);
            } else {
                startForegroundService(new Intent(this, GhostService.class));
                refresh();
            }
        });
        stop.setOnClickListener(v -> { stopService(new Intent(this, GhostService.class)); refresh(); });
        setContentView(box); refresh();
    }
    @Override protected void onResume() { super.onResume(); if (status != null) refresh(); }
    void refresh() { status.setText(Settings.canDrawOverlays(this) ? "Overlay permission granted" : "Tap Start and allow Display over other apps"); }
}
