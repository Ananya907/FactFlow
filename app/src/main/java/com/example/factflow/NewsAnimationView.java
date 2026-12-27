package com.example.factflow;

import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;

public class NewsAnimationView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private final String[] labels = {"BREAKING", "WORLD", "SPORTS", "HEALTH", "TECH"};
    private final long start = SystemClock.uptimeMillis();

    public NewsAnimationView(Context c, AttributeSet a) { super(c, a); }

    @Override protected void onDraw(Canvas c) {
        float t = (SystemClock.uptimeMillis() - start) / 1000f;
        float x = getWidth() / 2f, y = getHeight() / 2f;
        float u = Math.min(getWidth(), getHeight()) / 100f;
        float grow = Math.min(1f, t);
        grow = 1 - (1 - grow) * (1 - grow) * (1 - grow);
        float r = 22 * u * grow;

        // broadcast rings
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(0.6f * u);
        for (int i = 0; i < 3; i++) {
            float k = (t * 0.6f + i / 3f) % 1f;
            p.setColor(Color.argb((int) (180 * (1 - k)), 23, 227, 204));
            c.drawCircle(x, y, r + k * 26 * u, p);
        }

        // rotating globe
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.rgb(10, 110, 135));
        c.drawCircle(x, y, r, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(0.4f * u);
        p.setColor(Color.rgb(150, 245, 235));
        c.drawCircle(x, y, r, p);
        for (int i = 0; i < 6; i++) {
            float w = (float) Math.abs(Math.cos(t + i * Math.PI / 6)) * r;
            box.set(x - w, y - r, x + w, y + r);
            c.drawOval(box, p);
        }
        for (int i = -2; i <= 2; i++) {
            float dy = i * r / 3f;
            float w = (float) Math.sqrt(r * r - dy * dy);
            c.drawLine(x - w, y + dy, x + w, y + dy, p);
        }

        // headline cards orbiting the globe
        p.setStyle(Paint.Style.FILL);
        p.setTextSize(3.6f * u);
        p.setTextAlign(Paint.Align.CENTER);
        p.setFakeBoldText(true);
        for (int i = 0; i < labels.length; i++) {
            double angle = t * 0.8 + i * 2 * Math.PI / labels.length;
            float cx = x + (float) Math.cos(angle) * 37 * u * grow;
            float cy = y + (float) Math.sin(angle) * 37 * u * grow;
            box.set(cx - 12 * u, cy - 4.5f * u, cx + 12 * u, cy + 4.5f * u);
            p.setColor(i == 0 ? Color.rgb(255, 82, 96) : Color.WHITE);
            c.drawRoundRect(box, 2 * u, 2 * u, p);
            p.setColor(i == 0 ? Color.WHITE : Color.rgb(8, 45, 65));
            c.drawText(labels[i], cx, cy + 1.3f * u, p);
        }
        postInvalidateOnAnimation();
    }
}
