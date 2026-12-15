package com.smartaim.app;

import android.content.Context;
import android.graphics.*;
import android.view.View;

public class TrainingView extends View {

    private final Paint paint = new Paint(3);

    private float x = 150;
    private float y = 150;

    private float vx = 240;
    private float vy = 170;

    private long last = 0;

    public TrainingView(Context context) {
        super(context);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        long now = System.nanoTime();

        float dt = last == 0 ? 0 :
            Math.min((now - last) / 1e9f, 0.05f);

        last = now;

        x += vx * dt;
        y += vy * dt;

        if (x < 35 || x > getWidth() - 35) {
            vx = -vx;
            x = Math.max(35,
                Math.min(x, getWidth() - 35));
        }

        if (y < 35 || y > getHeight() - 35) {
            vy = -vy;
            y = Math.max(35,
                Math.min(y, getHeight() - 35));
        }

        canvas.drawColor(Color.rgb(15, 25, 30));

        float predictionX = x + vx * 0.35f;
        float predictionY = y + vy * 0.35f;

        paint.setColor(Color.RED);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(x, y, 30, paint);

        paint.setColor(Color.CYAN);
        paint.setStrokeWidth(4);
        canvas.drawLine(
            x, y, predictionX, predictionY, paint
        );

        paint.setStyle(Paint.Style.STROKE);
        canvas.drawCircle(
            predictionX, predictionY, 20, paint
        );

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.WHITE);
        paint.setTextSize(30);
        canvas.drawText(
            "SMART AIM TRAINING", 20, 45, paint
        );

        postInvalidateOnAnimation();
    }
}
