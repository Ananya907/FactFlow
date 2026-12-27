package com.example.factflow;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;

public class CategoriesActivity extends AppCompatActivity {
    private final String[] names = {"General", "Entertainment", "Health", "Sports", "Business", "Technology", "Science"};
    private LinearLayout chips;
    private RecyclerView list;
    private int selected;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_categories);
        chips = findViewById(R.id.chips);
        list = findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(this));
        findViewById(R.id.back).setOnClickListener(v -> finish());
        float dp = getResources().getDisplayMetrics().density;
        for (int i = 0; i < names.length; i++) {
            TextView t = new TextView(this);
            t.setText(names[i]);
            t.setTextColor(Color.WHITE);
            t.setTextSize(15);
            int h = (int) (14 * dp), v = (int) (10 * dp);
            t.setPadding(h, v, h, v);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            lp.setMarginEnd((int) (10 * dp));
            int index = i;
            t.setOnClickListener(x -> select(index));
            chips.addView(t, lp);
        }
        select(0);
    }

    @Override protected void onStop() { Speaker.stop(); super.onStop(); }

    private void select(int index) {
        selected = index;
        for (int i = 0; i < chips.getChildCount(); i++) {
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(16 * getResources().getDisplayMetrics().density);
            bg.setColor(Color.parseColor(i == index ? "#00FFFF" : "#AAAAAA"));
            chips.getChildAt(i).setBackground(bg);
        }
        list.setAdapter(null);
        String query = index == 0 ? NewsApi.BBC
                : "country=us&category=" + names[index].toLowerCase(java.util.Locale.US);
        NewsApi.load(this, query, result -> {
            if (selected == index) list.setAdapter(new NewsAdapter(result, R.layout.item_news));
        });
    }
}
