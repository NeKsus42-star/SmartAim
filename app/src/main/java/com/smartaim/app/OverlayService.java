package com.smartaim.app;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class OverlayService extends Service {

    private WindowManager wm;
    private LinearLayout panel;
    private boolean active = false;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();

        wm = (WindowManager) getSystemService(WINDOW_SERVICE);

        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(20, 20, 20, 20);
        panel.setBackgroundColor(0xDD151923);

        TextView title = new TextView(this);
        title.setText("SMART AIM");
        title.setTextColor(Color.CYAN);
        title.setTextSize(18);
        panel.addView(title);

        Button toggle = new Button(this);
        toggle.setText("START");
        panel.addView(toggle);

        toggle.setOnClickListener(v -> {
            active = !active;
            toggle.setText(active ? "STOP" : "START");
        });

        Button close = new Button(this);
        close.setText("CLOSE");
        panel.addView(close);

        close.setOnClickListener(v -> stopSelf());

        WindowManager.LayoutParams params =
            new WindowManager.LayoutParams(
                280,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
            );

        params.gravity = Gravity.TOP | Gravity.LEFT;
        params.x = 20;
        params.y = 150;

        wm.addView(panel, params);
    }

    @Override
    public void onDestroy() {
        if (wm != null && panel != null) {
            wm.removeView(panel);
        }
        super.onDestroy();
    }
}
