package com.example.cupidbooth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class FrameSelectionActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_frame_selection);

        ImageView frame1 = findViewById(R.id.frame1);
        ImageView frame2 = findViewById(R.id.frame2);
        ImageView frame3 = findViewById(R.id.frame3);
        ImageView frame4 = findViewById(R.id.frame4);

        frame1.setOnClickListener(v -> openCameraWithFrame(R.drawable.frame1));
        frame2.setOnClickListener(v -> openCameraWithFrame(R.drawable.frame2));
        frame3.setOnClickListener(v -> openCameraWithFrame(R.drawable.frame3));
        frame4.setOnClickListener(v -> openCameraWithFrame(R.drawable.frame4));
    }

    private void openCameraWithFrame(int frameResId) {
        Intent intent = new Intent(FrameSelectionActivity.this, CameraPreviewActivity.class);
        intent.putExtra("selectedFrame", frameResId);
        startActivity(intent);

    }
}
