package com.example.factflow;

import android.content.Intent;
import android.os.*;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable next = () -> {
        startActivity(new Intent(this, MainActivity.class));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    };

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_splash);
        slideIn(findViewById(R.id.appName), 700);
        slideIn(findViewById(R.id.tagline), 1200);
        // tap to skip
        findViewById(R.id.splashRoot).setOnClickListener(v -> {
            handler.removeCallbacks(next);
            next.run();
        });
    }

    private void slideIn(View v, long delay) {
        v.setAlpha(0f);
        v.setTranslationY(60f);
        v.animate().alpha(1f).translationY(0f).setStartDelay(delay).setDuration(700);
    }

    @Override protected void onStart() { super.onStart(); handler.postDelayed(next, 3500); }
    @Override protected void onStop() { handler.removeCallbacks(next); super.onStop(); }
}
