package com.example.cupidbooth;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import android.widget.Button;
import android.graphics.Canvas;
import android.Manifest;
import android.content.pm.PackageManager;
import android.widget.ImageButton;



import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class SelfieActivity extends AppCompatActivity {

    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int TOTAL_PHOTOS = 3;

    private Uri photoUri;
    private File photoFile;

    private ImageView imageViewPhoto;
    private ImageView imageViewFrame;
    private int selectedFrameResId;

    private int photoCount = 0;
    private Bitmap[] capturedPhotos = new Bitmap[3];

    private List<Bitmap> photoList = new ArrayList<>();
    private Button buttonSave;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_selfie);

        int width = capturedPhotos[0].getWidth();
        int height = capturedPhotos[0].getHeight() * 3;
        Bitmap combined = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);

        Canvas canvas = new Canvas(combined);
        canvas.drawBitmap(capturedPhotos[0], 0, 0, null);
        canvas.drawBitmap(capturedPhotos[1], 0, capturedPhotos[0].getHeight(), null);
        canvas.drawBitmap(capturedPhotos[2], 0, capturedPhotos[0].getHeight() * 2, null);


        if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, 100);
            return;
        }

        imageViewPhoto = findViewById(R.id.imageViewPhoto);
        imageViewFrame = findViewById(R.id.imageViewFrame);

        selectedFrameResId = getIntent().getIntExtra("selectedFrame", -1);

        if (selectedFrameResId != -1) {
            imageViewFrame.setImageResource(selectedFrameResId);
        } else {
            Toast.makeText(this, "Frame tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
        }

        openCamera();

        // ➕ Inisialisasi tombol simpan
        buttonSave = findViewById(R.id.buttonSave);
        buttonSave.setEnabled(false);
        buttonSave.setOnClickListener(v -> saveCombinedImage());

    }


    private void openCamera() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (cameraIntent.resolveActivity(getPackageManager()) != null) {
            try {
                photoFile = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "photo.jpg");
                photoUri = FileProvider.getUriForFile(
                        this,
                        "com.example.cupidbooth.provider",
                        photoFile
                );
                cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);
                startActivityForResult(cameraIntent, REQUEST_IMAGE_CAPTURE);
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Gagal membuka kamera", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Kamera tidak tersedia", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK) {
            Bitmap photoBitmap = BitmapFactory.decodeFile(photoFile.getAbsolutePath());
            if (photoBitmap != null) {
                photoList.add(photoBitmap);
                photoCount++;
                imageViewPhoto.setImageBitmap(photoBitmap);
                imageViewFrame.bringToFront();

                if (photoCount < TOTAL_PHOTOS) {
                    openCamera(); // ambil lagi
                } else {
                    Toast.makeText(this, "3 foto berhasil diambil!", Toast.LENGTH_SHORT).show();
                    buttonSave.setEnabled(true);


                }
            } else {
                Toast.makeText(this, "Foto tidak bisa diproses", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void saveCombinedImage() {
        imageViewPhoto.setDrawingCacheEnabled(true);
        imageViewFrame.setDrawingCacheEnabled(true);

        Bitmap photoBitmap = imageViewPhoto.getDrawingCache();
        Bitmap frameBitmap = imageViewFrame.getDrawingCache();

        if (photoBitmap == null || frameBitmap == null) {
            Toast.makeText(this, "Gambar belum tersedia", Toast.LENGTH_SHORT).show();
            return;
        }

        Bitmap combinedBitmap = Bitmap.createBitmap(
                photoBitmap.getWidth(),
                photoBitmap.getHeight(),
                Bitmap.Config.ARGB_8888
        );

        Canvas canvas = new Canvas(combinedBitmap);
        canvas.drawBitmap(photoBitmap, 0, 0, null);
        canvas.drawBitmap(frameBitmap, 0, 0, null);

        String savedImageURL = MediaStore.Images.Media.insertImage(
                getContentResolver(),
                combinedBitmap,
                "CupidBooth_" + System.currentTimeMillis(),
                "Image with frame"
        );
        imageViewPhoto.setDrawingCacheEnabled(false);
        imageViewFrame.setDrawingCacheEnabled(false);

        if (savedImageURL != null) {
            Toast.makeText(this, "Gambar berhasil disimpan", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(SelfieActivity.this, ImageActivity.class);
            intent.putExtra("photo_path", Uri.parse(savedImageURL).getPath()); // path dari URI
            intent.putExtra("frame_res_id", selectedFrameResId);
            intent.putExtra("photo_uri", savedImageURL);
            startActivity(intent);
            finish();

        } else {
            Toast.makeText(this, "Gagal menyimpan gambar", Toast.LENGTH_SHORT).show();
        }

    }
}