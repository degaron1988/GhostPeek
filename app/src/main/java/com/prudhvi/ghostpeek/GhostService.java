package com.prudhvi.ghostpeek;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;

public class GhostService extends Service {
    private static final long INTERVAL = 10 * 60 * 1000L;
    private static final long VISIBLE = 4000L;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private WindowManager windowManager;
    private FrameLayout overlay;
    private final Runnable hide = this::hideGhost;
    private final Runnable show = new Runnable() {
        @Override public void run() {
            PowerManager power = (PowerManager) getSystemService(POWER_SERVICE);
            if (power.isInteractive() && Settings.canDrawOverlays(GhostService.this)) showGhost();
            handler.postDelayed(this, INTERVAL);
        }
    };
    @Override public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        nm.createNotificationChannel(new NotificationChannel("ghost", "Ghost Peek active", NotificationManager.IMPORTANCE_LOW));
        Intent open = new Intent(this, MainActivity.class);
        PendingIntent pending = PendingIntent.getActivity(this, 0, open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Notification notification = new Notification.Builder(this, "ghost")
                .setSmallIcon(android.R.drawable.ic_menu_view)
                .setContentTitle("Ghost Peek is on")
                .setContentText("Tap to open and stop the ghost")
                .setContentIntent(pending).setOngoing(true).build();
        startForeground(1, notification);
        handler.postDelayed(show, INTERVAL);
    }
    @Override public int onStartCommand(Intent intent, int flags, int startId) { return START_STICKY; }
    private void showGhost() {
        if (overlay != null) return;
        overlay = new FrameLayout(this);
        overlay.setBackgroundColor(Color.argb(90, 9, 13, 44));
        TextView ghost = new TextView(this);
        ghost.setText("👻\nBoo! Time for a little break?");
        ghost.setGravity(Gravity.CENTER); ghost.setTextColor(Color.WHITE); ghost.setTextSize(34);
        overlay.addView(ghost, new FrameLayout.LayoutParams(-1, -1));
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(-1, -1,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.CENTER;
        try { windowManager.addView(overlay, params); handler.postDelayed(hide, VISIBLE); }
        catch (Exception ex) { overlay = null; }
    }
    private void hideGhost() {
        if (overlay != null) {
            try { windowManager.removeView(overlay); } catch (Exception ignored) { }
            overlay = null;
        }
    }
    @Override public void onDestroy() {
        handler.removeCallbacksAndMessages(null); hideGhost(); super.onDestroy();
    }
    @Override public IBinder onBind(Intent intent) { return null; }
}
