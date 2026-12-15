package com.smartaim.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.provider.Settings;
import android.net.Uri;
import android.graphics.Color;
import android.widget.*;

public class MainActivity extends Activity {

    private SharedPreferences prefs;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        prefs = getSharedPreferences("settings", MODE_PRIVATE);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 100, 40, 40);
        layout.setBackgroundColor(Color.rgb(15, 18, 25));

        TextView title = new TextView(this);
        title.setText("SMART AIM v1.2");
        title.setTextSize(28);
        title.setTextColor(Color.CYAN);
        layout.addView(title);

        Button permission = new Button(this);
        permission.setText("РАЗРЕШЕНИЕ OVERLAY");
        layout.addView(permission);

        permission.setOnClickListener(v -> {
            Intent intent = new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName())
            );
            startActivity(intent);
        });

        Button start = new Button(this);
        start.setText("START OVERLAY");
        layout.addView(start);

        start.setOnClickListener(v -> {
            if (Settings.canDrawOverlays(this)) {
                startService(new Intent(this, OverlayService.class));
            } else {
                Toast.makeText(this,
                    "Сначала выдай разрешение",
                    Toast.LENGTH_SHORT).show();
            }
        });

        Button stop = new Button(this);
        stop.setText("STOP OVERLAY");
        layout.addView(stop);

        stop.setOnClickListener(v ->
            stopService(new Intent(this, OverlayService.class))
        );

        addSwitch(layout, "Motion Tracking");
        addSwitch(layout, "Prediction");
        addSwitch(layout, "Show Target");

        addSlider(layout, "Sensitivity");
        addSlider(layout, "Prediction Strength");
        addSlider(layout, "Joystick Radius");
        addSlider(layout, "Projectile Speed");
Button training = new Button(this);
training.setText("ТРЕНИРОВКА");
layout.addView(training);

training.setOnClickListener(v -> {
    setContentView(new TrainingView(this));
});
        ScrollView scroll = new ScrollView(this);
        scroll.addView(layout);
        setContentView(scroll);
    }

    private void addSwitch(LinearLayout layout, String name) {
        Switch s = new Switch(this);
        s.setText(name);
        s.setTextColor(Color.WHITE);
        s.setTextSize(18);
        s.setChecked(prefs.getBoolean(name, false));

        s.setOnCheckedChangeListener((button, checked) ->
            prefs.edit().putBoolean(name, checked).apply()
        );

        layout.addView(s);
    }

    private void addSlider(LinearLayout layout, String name) {
        TextView label = new TextView(this);
        label.setTextColor(Color.WHITE);
        layout.addView(label);

        SeekBar slider = new SeekBar(this);
        slider.setMax(100);
        slider.setProgress(prefs.getInt(name, 50));

        label.setText(name + ": " + slider.getProgress());

        slider.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {

                public void onProgressChanged(
                    SeekBar bar, int value, boolean user) {
                    label.setText(name + ": " + value);
                    prefs.edit().putInt(name, value).apply();
                }

                public void onStartTrackingTouch(SeekBar bar) {}

                public void onStopTrackingTouch(SeekBar bar) {}
            }
        );

        layout.addView(slider);
    }
}
