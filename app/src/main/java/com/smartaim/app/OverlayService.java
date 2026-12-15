package com.smartaim.app;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.WindowManager;
import android.widget.*;

public class OverlayService extends Service {

    private WindowManager wm;
    private LinearLayout panel;
    private LinearLayout controls;
    private WindowManager.LayoutParams params;

    private boolean active = false;
    private boolean minimized = false;

    private float startX, startY;
    private int oldX, oldY;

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
        panel.setPadding(12, 12, 12, 12);
        panel.setBackgroundColor(0xDD101820);

        TextView title = new TextView(this);
        title.setText("SMART AIM");
        title.setTextColor(Color.CYAN);
        title.setTextSize(16);
        title.setGravity(Gravity.CENTER);
        title.setPadding(12, 20, 12, 20);
        panel.addView(title);

        controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.VERTICAL);
        panel.addView(controls);

        TextView status = new TextView(this);
        status.setText("OFFLINE");
        status.setTextColor(Color.RED);
        status.setGravity(Gravity.CENTER);
        controls.addView(status);

        Button toggle = new Button(this);
        toggle.setText("START");
        controls.addView(toggle);

        toggle.setOnClickListener(v -> {
            active = !active;
            toggle.setText(active ? "STOP" : "START");
            status.setText(active ? "TEST MODE" : "OFFLINE");
            status.setTextColor(active ? Color.GREEN : Color.RED);
        });

        Button minimize = new Button(this);
        minimize.setText("СВЕРНУТЬ");
        controls.addView(minimize);

        minimize.setOnClickListener(v -> {
            minimized = true;
            controls.setVisibility(android.view.View.GONE);
            title.setText("SA");
            params.width = 120;
            wm.updateViewLayout(panel, params);
        });

        Button close = new Button(this);
        close.setText("CLOSE");
        controls.addView(close);
        close.setOnClickListener(v -> stopSelf());

        params = new WindowManager.LayoutParams(
            320,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        );

        params.gravity = Gravity.TOP | Gravity.LEFT;
        params.x = 20;
        params.y = 150;

        title.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {

                case MotionEvent.ACTION_DOWN:
                    oldX = params.x;
                    oldY = params.y;
                    startX = event.getRawX();
                    startY = event.getRawY();
                    return true;

                case MotionEvent.ACTION_MOVE:
                    params.x = oldX +
                        (int)(event.getRawX() - startX);

                    params.y = oldY +
                        (int)(event.getRawY() - startY);

                    wm.updateViewLayout(panel, params);
                    return true;

                case MotionEvent.ACTION_UP:
                    if (Math.abs(event.getRawX() - startX) < 10
                        && Math.abs(event.getRawY() - startY) < 10
                        && minimized) {

                        minimized = false;
                        controls.setVisibility(
                            android.view.View.VISIBLE
                        );

                        title.setText("SMART AIM");
                        params.width = 320;
                        wm.updateViewLayout(panel, params);
                    }
                    return true;
            }
            return false;
        });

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
