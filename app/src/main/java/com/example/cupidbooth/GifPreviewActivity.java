package com.example.cupidbooth;

import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class GifPreviewActivity extends AppCompatActivity {

    private ImageView gifImageView;
    private ArrayList<Uri> imageUris;
    private int currentIndex = 0;
    private final Handler handler = new Handler();
    private final int delayMillis = 1000; // 1 detik

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gif_preview);

        gifImageView = findViewById(R.id.gifImageView);

        // Ambil URI dari Intent
        imageUris = getIntent().getParcelableArrayListExtra("image_uris");

        if (imageUris != null && !imageUris.isEmpty()) {
            startImageAnimation();
        }
    }

    private void startImageAnimation() {
        Runnable changeImageRunnable = new Runnable() {
            int count = 0;

            @Override
            public void run() {
                if (count < imageUris.size()) {
                    gifImageView.setImageURI(imageUris.get(count));
                    count++;
                    handler.postDelayed(this, delayMillis);
                }
            }
        };
        handler.post(changeImageRunnable);
    }
}
