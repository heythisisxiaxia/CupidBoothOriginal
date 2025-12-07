package com.example.cupidbooth;

import android.content.Intent;
import android.net.Uri;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public class ImageActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image);

        ImageView imageViewPhoto = findViewById(R.id.imageViewPhoto); // dari layout
        ImageView imageViewFrame = findViewById(R.id.imageViewFrame); // dari layout

        Intent intent = getIntent();
        String photoPath = intent.getStringExtra("photo_path");
        int frameResId = intent.getIntExtra("frame_res_id", -1);
        String photoUriString = intent.getStringExtra("photo_uri");

        if (photoUriString != null) {
            Uri photoUri = Uri.parse(photoUriString);
            imageViewPhoto.setImageURI(photoUri);
        }

        if (frameResId != -1) {
            imageViewFrame.setImageResource(frameResId);
        }
    }
}
