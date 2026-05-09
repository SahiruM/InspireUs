package com.example.inspireus;

import android.Manifest;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;
import java.io.OutputStream;

public class CanvasActivity extends AppCompatActivity {

    private static final int REQUEST_SAVE_IMAGE = 1001;

    CanvasView canvasView;
    private String modeTheme;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_canvas);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        modeTheme = ModeTheme.fromIntent(getIntent());

        canvasView = findViewById(R.id.canvasView);

        ImageButton black = findViewById(R.id.btn_black);
        ImageButton blackColor = findViewById(R.id.btn_black_color);
        ImageButton red = findViewById(R.id.btn_red);
        ImageButton blue = findViewById(R.id.btn_blue);
        ImageButton green = findViewById(R.id.btn_green);
        ImageButton yellow = findViewById(R.id.btn_yellow);
        ImageButton purple = findViewById(R.id.btn_purple);
        ImageButton brushSmall = findViewById(R.id.btn_brush_small);
        ImageButton brushMedium = findViewById(R.id.btn_brush_medium);
        ImageButton brushLarge = findViewById(R.id.btn_brush_large);
        ImageButton eraser = findViewById(R.id.btn_eraser);
        ImageButton undo = findViewById(R.id.btn_undo);
        ImageButton clear = findViewById(R.id.btn_clear);
        ImageButton saveGallery = findViewById(R.id.btn_save_gallery);
        applyModeAccent(saveGallery);

        black.setOnClickListener(v -> canvasView.setColor(Color.WHITE));
        blackColor.setOnClickListener(v -> canvasView.setColor(Color.BLACK));
        red.setOnClickListener(v -> canvasView.setColor(Color.RED));
        blue.setOnClickListener(v -> canvasView.setColor(Color.BLUE));
        green.setOnClickListener(v -> canvasView.setColor(Color.rgb(52, 199, 89)));
        yellow.setOnClickListener(v -> canvasView.setColor(Color.rgb(255, 204, 0)));
        purple.setOnClickListener(v -> canvasView.setColor(Color.rgb(175, 82, 222)));

        brushSmall.setOnClickListener(v -> canvasView.setStrokeWidth(6f));
        brushMedium.setOnClickListener(v -> canvasView.setStrokeWidth(12f));
        brushLarge.setOnClickListener(v -> canvasView.setStrokeWidth(22f));

        eraser.setOnClickListener(v -> canvasView.setEraser());

        undo.setOnClickListener(v -> canvasView.undo());

        clear.setOnClickListener(v -> canvasView.clearCanvas());

        saveGallery.setOnClickListener(v -> saveCanvasToGallery());
    }

    private void applyModeAccent(ImageButton saveGallery) {
        int accentColor = ModeTheme.accentColor(modeTheme);
        findViewById(R.id.screen_root).setBackgroundResource(ModeTheme.screenBorder(modeTheme));
        saveGallery.setColorFilter(accentColor);
    }

    private void saveCanvasToGallery() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q
                && checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQUEST_SAVE_IMAGE);
            return;
        }

        if (canvasView.getWidth() == 0 || canvasView.getHeight() == 0) {
            Toast.makeText(this, "Canvas is not ready yet", Toast.LENGTH_SHORT).show();
            return;
        }

        Bitmap bitmap = canvasView.exportBitmap();
        String fileName = "InspireUs_Drawing_" + System.currentTimeMillis() + ".png";

        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/InspireUs");
            values.put(MediaStore.Images.Media.IS_PENDING, 1);
        }

        Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        if (uri == null) {
            Toast.makeText(this, "Could not save drawing", Toast.LENGTH_SHORT).show();
            return;
        }

        try (OutputStream stream = getContentResolver().openOutputStream(uri)) {
            if (stream == null) {
                Toast.makeText(this, "Could not save drawing", Toast.LENGTH_SHORT).show();
                return;
            }

            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear();
                values.put(MediaStore.Images.Media.IS_PENDING, 0);
                getContentResolver().update(uri, values, null, null);
            }

            Toast.makeText(this, "Saved to gallery", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            getContentResolver().delete(uri, null, null);
            Toast.makeText(this, "Error saving drawing", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_SAVE_IMAGE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                saveCanvasToGallery();
            } else {
                Toast.makeText(this, "Gallery permission is needed to save", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
