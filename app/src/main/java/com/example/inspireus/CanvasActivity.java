package com.example.inspireus;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;

public class CanvasActivity extends AppCompatActivity {

    private DrawingView drawingView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_canvas);

        drawingView = findViewById(R.id.drawing_view);

        SeekBar seekBar = findViewById(R.id.brush_size);
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                drawingView.setStrokeWidth(progress);
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    public void undo(View v) { drawingView.undo(); }
    public void redo(View v) { drawingView.redo(); }
    public void clear(View v) { drawingView.clearCanvas(); }

    public void black(View v) { drawingView.setColor(android.graphics.Color.BLACK); }
    public void red(View v) { drawingView.setColor(android.graphics.Color.RED); }
    public void blue(View v) { drawingView.setColor(android.graphics.Color.BLUE); }

    public void eraser(View v) { drawingView.enableEraser(); }

    public void save(View v) {
        try {
            Bitmap bitmap = drawingView.getBitmap();

            File file = new File(
                    getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                    "drawing_" + System.currentTimeMillis() + ".png"
            );

            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.close();

            Toast.makeText(this, "Saved: " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Save failed", Toast.LENGTH_SHORT).show();
        }
    }
}