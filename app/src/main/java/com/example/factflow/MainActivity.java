package com.example.factflow;

import android.content.*;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.*;
import java.util.*;

public class MainActivity extends AppCompatActivity {
    private ViewPager2 pager;
    private List<Article> news = new ArrayList<>();
    private long loadedAt;

    private final ActivityResultLauncher<Intent> voice = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getData() == null) return;
                ArrayList<String> words = result.getData()
                        .getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                if (words != null && !words.isEmpty()) run(words.get(0).toLowerCase(Locale.US));
            });

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);
        animateScreen();
        pager = findViewById(R.id.pager);
        pager.setOffscreenPageLimit(2);
        pager.setPageTransformer(new MarginPageTransformer(24));
        RecyclerView inner = (RecyclerView) pager.getChildAt(0);
        inner.setPadding(80, 0, 80, 0);
        inner.setClipToPadding(false);
        findViewById(R.id.root).setOnClickListener(v -> readAll());
        findViewById(R.id.voice).setOnClickListener(v -> listen());
        findViewById(R.id.categories).setOnClickListener(v -> open(CategoriesActivity.class));
        findViewById(R.id.archive).setOnClickListener(v -> open(ArchiveActivity.class));
        findViewById(R.id.post).setOnClickListener(v -> open(PostActivity.class));
    }

    // fetch again when the app is reopened after an hour
    @Override protected void onResume() {
        super.onResume();
        if (System.currentTimeMillis() - loadedAt < 3600000) return;
        NewsApi.load(this, NewsApi.BBC, list -> {
            news = list;
            if (!list.isEmpty()) loadedAt = System.currentTimeMillis();
            pager.setAdapter(new NewsAdapter(list, R.layout.item_slide));
        });
    }

    @Override protected void onStop() { Speaker.stop(); super.onStop(); }

    private void open(Class<?> screen) { startActivity(new Intent(this, screen)); }

    private void listen() {
        Speaker.stop();
        try {
            voice.launch(new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    .putExtra(RecognizerIntent.EXTRA_PROMPT, "Say: read, stop, categories, old news, report"));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Voice input is not available on this phone", Toast.LENGTH_LONG).show();
        }
    }

    private void run(String command) {
        if (command.contains("stop")) Speaker.stop();
        else if (command.contains("old")) open(ArchiveActivity.class);
        else if (command.contains("report") || command.contains("post")) open(PostActivity.class);
        else if (command.contains("categor")) open(CategoriesActivity.class);
        else if (command.contains("read") || command.contains("news")) readAll();
        else Speaker.say(this, "Sorry, say read, stop, categories, old news, or report");
    }

    private void readAll() {
        StringBuilder text = new StringBuilder("Top headlines. ");
        for (int i = 0; i < news.size() && i < 10; i++) text.append(news.get(i).title).append(". ");
        Speaker.say(this, news.isEmpty() ? "News is not loaded yet" : text.toString());
    }

    private final android.os.Handler slider = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable slide = new Runnable() {
        @Override public void run() {
            if (pager.getAdapter() != null && pager.getAdapter().getItemCount() > 1)
                pager.setCurrentItem((pager.getCurrentItem() + 1) % pager.getAdapter().getItemCount());
            slider.postDelayed(this, 4000);
        }
    };

    @Override protected void onPostResume() {
        super.onPostResume();
        android.view.accessibility.AccessibilityManager am =
                (android.view.accessibility.AccessibilityManager) getSystemService(ACCESSIBILITY_SERVICE);
        // no auto-sliding while TalkBack is in use
        if (!am.isTouchExplorationEnabled()) slider.postDelayed(slide, 4000);
    }

    @Override protected void onPause() { slider.removeCallbacks(slide); super.onPause(); }

    private void animateScreen() {
        android.view.ViewGroup root = findViewById(R.id.root);
        for (int i = 0; i < root.getChildCount(); i++) {
            android.view.View v = root.getChildAt(i);
            v.setAlpha(0f);
            v.setTranslationY(120f);
            v.animate().alpha(1f).translationY(0f).setStartDelay(i * 130L).setDuration(600)
                    .setInterpolator(new android.view.animation.DecelerateInterpolator(2f));
        }

        // heading types itself, then the red line grows
        android.widget.TextView heading = findViewById(R.id.heading);
        String title = "Fact Flow";
        android.animation.ValueAnimator typing = android.animation.ValueAnimator.ofInt(0, title.length());
        typing.addUpdateListener(a -> heading.setText(title.substring(0, (int) a.getAnimatedValue())));
        typing.setDuration(900);
        typing.start();
        android.view.View line = findViewById(R.id.underline);
        line.setPivotX(0f);
        line.setScaleX(0f);
        line.animate().scaleX(2.5f).setStartDelay(900).setDuration(600);

        pulse(findViewById(R.id.live), "alpha", 0.3f);
        pulse(findViewById(R.id.mic), "scaleX", 1.25f);
        pulse(findViewById(R.id.mic), "scaleY", 1.25f);
        for (int id : new int[]{R.id.voice, R.id.categories, R.id.archive, R.id.post}) bounce(findViewById(id));
    }

    private void pulse(android.view.View v, String property, float to) {
        android.animation.ObjectAnimator a = android.animation.ObjectAnimator.ofFloat(v, property, 1f, to);
        a.setDuration(800);
        a.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        a.setRepeatMode(android.animation.ValueAnimator.REVERSE);
        a.start();
    }

    // shrink while pressed, spring back on release
    private void bounce(android.view.View v) {
        v.setOnTouchListener((view, e) -> {
            int action = e.getAction();
            if (action == android.view.MotionEvent.ACTION_DOWN)
                view.animate().scaleX(0.93f).scaleY(0.93f).setStartDelay(0).setDuration(100);
            else if (action == android.view.MotionEvent.ACTION_UP || action == android.view.MotionEvent.ACTION_CANCEL)
                view.animate().scaleX(1f).scaleY(1f).setStartDelay(0).setDuration(250)
                        .setInterpolator(new android.view.animation.OvershootInterpolator(4f));
            return false;
        });
    }
}
