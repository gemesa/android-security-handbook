package com.example.test;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

import dalvik.system.InMemoryDexClassLoader;


public class MainActivity extends AppCompatActivity {

    private TextView resultText;
    private TextView certText;

    private TextView jniText;

    static ClassLoader hiddenLoader;
    static Object hidden;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Test.init();
        startService(new Intent(this, Worker1.class));
        startService(new Intent(this, Worker2.class));

        resultText = findViewById(R.id.resultText);
        certText = findViewById(R.id.certText);
        Button fetchButton = findViewById(R.id.fetchButton);
        fetchButton.setOnClickListener(this::onFetchClicked);

        jniText = findViewById(R.id.jniText);
        jniText.setText(Test.stringFromNative());

        try (InputStream in = getAssets().open("hidden.dex")) {
            byte[] bytes = in.readAllBytes();   // API 33+
            hiddenLoader = new InMemoryDexClassLoader(ByteBuffer.wrap(bytes), getClassLoader());
            hidden = hiddenLoader.loadClass("com.example.plugin.Hidden")
                    .getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            Log.e("test", "load failed", e);
        }
    }

    private void onFetchClicked(View v) {
        resultText.setText("");
        certText.setText("");
        new Thread(this::fetchInBackground).start();
        Test.probe();
        try {
            new java.io.FileInputStream("/stackplz_java_marker").close();
        } catch (Exception ignored) {}
    }

    // Runs on the background thread.
    private void fetchInBackground() {
        List<String> result = new ArrayList<>();
        try {
            result = Test.fetch();
        } catch (Exception e) {
            result.add(e.toString());
        }
        String text1 = result.get(0);
        runOnUiThread(() -> resultText.setText(text1));
        String text2 = String.join("\n", result.subList(1, result.size()));
        runOnUiThread(() -> certText.setText(text2));
    }
}