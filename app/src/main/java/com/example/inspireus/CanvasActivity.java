package com.example.inspireus;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class CanvasActivity extends AppCompatActivity {

    CanvasView canvasView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_canvas);

        canvasView = findViewById(R.id.canvasView);

        TextView black = findViewById(R.id.btn_black);
        TextView red = findViewById(R.id.btn_red);
        TextView blue = findViewById(R.id.btn_blue);
        TextView eraser = findViewById(R.id.btn_eraser);
        TextView undo = findViewById(R.id.btn_undo);
        TextView clear = findViewById(R.id.btn_clear);

        black.setOnClickListener(v -> canvasView.setColor(Color.WHITE));
        red.setOnClickListener(v -> canvasView.setColor(Color.RED));
        blue.setOnClickListener(v -> canvasView.setColor(Color.BLUE));

        eraser.setOnClickListener(v -> canvasView.setColor(Color.BLACK));

        undo.setOnClickListener(v -> canvasView.undo());

        clear.setOnClickListener(v -> canvasView.clearCanvas());
    }
}