package com.example.factflow;

import android.content.*;
import android.os.Bundle;
import android.util.Base64;
import android.util.Patterns;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.security.*;

public class LoginActivity extends AppCompatActivity {
    static boolean loggedIn;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_login);
        SharedPreferences user = getSharedPreferences("user", 0);
        boolean isNew = !user.contains("hash");
        EditText name = findViewById(R.id.name), phone = findViewById(R.id.phone),
                email = findViewById(R.id.email), password = findViewById(R.id.password);
        if (!isNew) {
            findViewById(R.id.nameBox).setVisibility(android.view.View.GONE);
            findViewById(R.id.phoneBox).setVisibility(android.view.View.GONE);
        }
        Button go = findViewById(R.id.go);
        go.setText(isNew ? "Register" : "Log in");
        go.setOnClickListener(v -> {
            String mail = email.getText().toString().trim();
            String pass = password.getText().toString();
            if (isNew) {
                String n = name.getText().toString().trim();
                String ph = phone.getText().toString().trim();
                if (n.isEmpty() || !ph.matches("\\d{10}")
                        || !Patterns.EMAIL_ADDRESS.matcher(mail).matches() || pass.length() < 8) {
                    toast("Enter name, 10-digit phone, valid email and 8+ character password");
                    return;
                }
                user.edit().putString("name", n).putString("phone", ph)
                        .putString("email", mail).putString("hash", hash(mail + pass)).apply();
            } else if (!hash(mail + pass).equals(user.getString("hash", ""))) {
                toast("Wrong email or password");
                return;
            }
            loggedIn = true;
            startActivity(new Intent(this, PostActivity.class));
            finish();
        });
    }

    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }

    private String hash(String s) {
        try {
            return Base64.encodeToString(MessageDigest.getInstance("SHA-256").digest(s.getBytes()), Base64.NO_WRAP);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
