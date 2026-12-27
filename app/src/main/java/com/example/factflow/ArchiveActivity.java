package com.example.factflow;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class ArchiveActivity extends AppCompatActivity {
    private RecyclerView list;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_archive);
        list = findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(this));
        findViewById(R.id.pick).setOnClickListener(v -> {
            Calendar now = Calendar.getInstance();
            new DatePickerDialog(this, (view, y, m, d) -> {
                String date = new SimpleDateFormat("MMMM dd, yyyy", Locale.US)
                        .format(new GregorianCalendar(y, m, d).getTime());
                show(date);
            }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH)).show();
        });
        findViewById(R.id.all).setOnClickListener(v -> show(null));
        show(null);
    }

    private void show(String date) {
        List<Article> out = new ArrayList<>();
        for (Article a : Store.read(this, "news"))
            if (date == null || date.equals(a.date)) out.add(a);
        list.setAdapter(new NewsAdapter(out, R.layout.item_news));
        if (out.isEmpty()) Toast.makeText(this, "No saved news for this date", Toast.LENGTH_SHORT).show();
    }

    @Override protected void onStop() { Speaker.stop(); super.onStop(); }
}
