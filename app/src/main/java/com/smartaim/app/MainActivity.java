package com.smartaim.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Switch;
import android.widget.SeekBar;

public class MainActivity extends Activity {

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 60, 40, 40);
        layout.setBackgroundColor(Color.rgb(15, 18, 25));

        TextView title = new TextView(this);
        title.setText("SMART AIM ROOT");
        title.setTextSize(28);
        title.setTextColor(Color.CYAN);
        layout.addView(title);

        addSwitch(layout, "Motion Tracking");
        addSwitch(layout, "Prediction");
        addSwitch(layout, "Show Target");

        addSlider(layout, "Sensitivity");
        addSlider(layout, "Prediction Strength");
        addSlider(layout, "Joystick Radius");
        addSlider(layout, "Projectile Speed");

        setContentView(layout);
    }

    private void addSwitch(LinearLayout layout, String name) {
        Switch s = new Switch(this);
        s.setText(name);
        s.setTextColor(Color.WHITE);
        s.setTextSize(18);
        layout.addView(s);
    }

    private void addSlider(LinearLayout layout, String name) {
        TextView label = new TextView(this);
        label.setText(name);
        label.setTextColor(Color.WHITE);
        label.setTextSize(16);
        layout.addView(label);

        SeekBar slider = new SeekBar(this);
        slider.setMax(100);
        slider.setProgress(50);
        layout.addView(slider);
    }
}
