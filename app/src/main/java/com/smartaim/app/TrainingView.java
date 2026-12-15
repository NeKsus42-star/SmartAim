package com.smartaim.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.*;
import android.view.View;
import android.view.MotionEvent;
import java.util.ArrayList;

public class TrainingView extends View {

    private final Paint p = new Paint(3);
    private final SharedPreferences prefs;

    private final ArrayList<Target> targets = new ArrayList<>();
    private final ArrayList<Bullet> bullets = new ArrayList<>();

    private float joystickX, joystickY;
    private float aimX, aimY;
    private float cooldown = 0;
    private long last = 0;

    private int hits = 0;
    private int shots = 0;

    private boolean auto = true;

    class Target {
        float x, y, vx, vy;

        Target(float x, float y, float vx, float vy) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
        }
    }

    class Bullet {
        float x, y, vx, vy;
        float life = 3;
    }

    public TrainingView(Context context) {
        super(context);

        prefs = context.getSharedPreferences(
            "settings", Context.MODE_PRIVATE
        );
    }

    @Override
    protected void onSizeChanged(
        int w, int h, int oldw, int oldh
    ) {
        joystickX = w * 0.8f;
        joystickY = h * 0.85f;

        targets.clear();
        bullets.clear();

        targets.add(new Target(
            w * 0.3f, h * 0.3f, 230, 160
        ));

        targets.add(new Target(
            w * 0.6f, h * 0.5f, -180, 210
        ));

        targets.add(new Target(
            w * 0.5f, h * 0.2f, 260, -150
        ));
    }

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);

        long now = System.nanoTime();

        float dt = last == 0 ? 0 :
            Math.min((now - last) / 1e9f, 0.05f);

        last = now;

        c.drawColor(Color.rgb(15, 25, 30));

        float sx = getWidth() / 2f;
        float sy = getHeight() * 0.65f;

        float speed = 300 + prefs.getInt(
            "Projectile Speed", 50
        ) * 12;

        Target nearest = null;
        float best = Float.MAX_VALUE;

        for (Target t : targets) {

            t.x += t.vx * dt;
            t.y += t.vy * dt;

            if (t.x < 35 || t.x > getWidth() - 35) {
                t.vx = -t.vx;
                t.x = Math.max(35,
                    Math.min(t.x, getWidth() - 35));
            }

            if (t.y < 120 || t.y > getHeight() * 0.6f) {
                t.vy = -t.vy;
                t.y = Math.max(120,
                    Math.min(t.y, getHeight() * 0.6f));
            }

            float distance = (float)Math.hypot(
                t.x - sx, t.y - sy
            );

            if (distance < best) {
                best = distance;
                nearest = t;
            }

            p.setColor(Color.RED);
            p.setStyle(Paint.Style.FILL);
            c.drawCircle(t.x, t.y, 30, p);
        }

        cooldown -= dt;

        if (nearest != null) {

            float dx = nearest.x - sx;
            float dy = nearest.y - sy;

            float a = nearest.vx * nearest.vx
                + nearest.vy * nearest.vy
                - speed * speed;

            float b = 2 * (
                dx * nearest.vx + dy * nearest.vy
            );

            float cc = dx * dx + dy * dy;

            float time = best / speed;
            float disc = b * b - 4 * a * cc;

            if (disc >= 0 && Math.abs(a) > 0.001f) {
                float root = (float)Math.sqrt(disc);
                float t1 = (-b - root) / (2 * a);
                float t2 = (-b + root) / (2 * a);

                if (t1 > 0 && t2 > 0)
                    time = Math.min(t1, t2);
                else if (t1 > 0)
                    time = t1;
                else if (t2 > 0)
                    time = t2;
            }

            float strength = prefs.getInt(
                "Prediction Strength", 50
            ) / 50f;

            aimX = nearest.x +
                nearest.vx * time * strength;

            aimY = nearest.y +
                nearest.vy * time * strength;

            p.setColor(Color.CYAN);
            p.setStrokeWidth(4);
            p.setStyle(Paint.Style.STROKE);

            c.drawCircle(aimX, aimY, 20, p);
            c.drawLine(sx, sy, aimX, aimY, p);

            p.setStyle(Paint.Style.FILL);

            if (auto && cooldown <= 0) {

                float ax = aimX - sx;
                float ay = aimY - sy;

                float length = (float)Math.hypot(ax, ay);

                if (length > 1) {
                    Bullet bullet = new Bullet();

                    bullet.x = sx;
                    bullet.y = sy;

                    bullet.vx = ax / length * speed;
                    bullet.vy = ay / length * speed;

                    bullets.add(bullet);

                    shots++;
                    cooldown = 0.5f;
                }
            }
        }

        for (int i = bullets.size() - 1; i >= 0; i--) {

            Bullet bullet = bullets.get(i);

            bullet.x += bullet.vx * dt;
            bullet.y += bullet.vy * dt;
            bullet.life -= dt;

            boolean hit = false;

            for (Target t : targets) {
                if (Math.hypot(
                    bullet.x - t.x,
                    bullet.y - t.y
                ) < 38) {
                    hits++;
                    hit = true;
                    break;
                }
            }

            if (hit || bullet.life <= 0) {
                bullets.remove(i);
                continue;
            }

            p.setColor(Color.YELLOW);
            c.drawCircle(bullet.x, bullet.y, 9, p);
        }

        p.setColor(Color.GREEN);
        c.drawCircle(sx, sy, 35, p);

        float radius = 30 + prefs.getInt(
            "Joystick Radius", 50
        );

        p.setColor(0x88777777);
        c.drawCircle(joystickX, joystickY, radius, p);

        p.setColor(Color.CYAN);
        c.drawCircle(joystickX, joystickY, 22, p);

        p.setColor(Color.WHITE);
        p.setTextSize(32);

        c.drawText("SMART AIM TRAINING", 20, 85, p);
        c.drawText("SHOTS: " + shots, 20, 125, p);
        c.drawText("HITS: " + hits, 20, 165, p);

        int accuracy = shots == 0 ? 0 :
            hits * 100 / shots;

        c.drawText("ACCURACY: " + accuracy + "%",
            20, 205, p);

        c.drawText(auto ? "AUTO: ON" : "AUTO: OFF",
            20, getHeight() - 100, p);

        postInvalidateOnAnimation();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {

        if (event.getAction() == MotionEvent.ACTION_DOWN) {

            if (event.getX() < getWidth() * 0.4f
                && event.getY() > getHeight() * 0.8f) {

                auto = !auto;
                return true;
            }
        }

        if (event.getAction() == MotionEvent.ACTION_MOVE) {
            joystickX = event.getX();
            joystickY = event.getY();
        }

        return true;
    }
}
