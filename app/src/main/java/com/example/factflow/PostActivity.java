package com.example.factflow;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class PostActivity extends AppCompatActivity {
    private String photo = "";
    private final ActivityResultLauncher<String[]> picker = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri == null) return;
                getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                photo = uri.toString();
                ((ImageView) findViewById(R.id.preview)).setImageURI(uri);
            });

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!LoginActivity.loggedIn) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_post);
        EditText title = findViewById(R.id.headline), details = findViewById(R.id.details);
        RecyclerView list = findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(new NewsAdapter(Store.read(this, "posts"), R.layout.item_news));
        findViewById(R.id.photo).setOnClickListener(v -> picker.launch(new String[]{"image/*"}));
        findViewById(R.id.submit).setOnClickListener(v -> {
            Article a = new Article();
            a.title = title.getText().toString().trim();
            a.description = details.getText().toString().trim();
            if (a.title.isEmpty() || a.description.isEmpty() || photo.isEmpty()) {
                Toast.makeText(this, "Add a photo, headline and description", Toast.LENGTH_SHORT).show();
                return;
            }
            a.source = getSharedPreferences("user", 0).getString("name", "") + " (not verified)";
            a.date = new SimpleDateFormat("MMMM dd, yyyy", Locale.US).format(new Date());
            a.image = photo;
            a.url = "";
            Store.save(this, "posts", Collections.singletonList(a));
            list.setAdapter(new NewsAdapter(Store.read(this, "posts"), R.layout.item_news));
            title.setText("");
            details.setText("");
            photo = "";
            ((ImageView) findViewById(R.id.preview)).setImageDrawable(null);
        });
    }

    @Override protected void onStop() { Speaker.stop(); super.onStop(); }
}
