package com.example.inspireus;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;

public class CanvasView extends View {

    private static final int CANVAS_BACKGROUND_COLOR = Color.rgb(21, 21, 21);
    private static final float DEFAULT_STROKE_WIDTH = 12f;
    private static final float ERASER_STROKE_WIDTH = 36f;

    private Paint paint = new Paint();
    private Path path = new Path();

    private ArrayList<Path> paths = new ArrayList<>();
    private ArrayList<Paint> paints = new ArrayList<>();

    private int currentColor = Color.WHITE;
    private float strokeWidth = DEFAULT_STROKE_WIDTH;
    private boolean eraserMode = false;

    public CanvasView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setupPaint();
    }

    private void setupPaint() {
        paint.setColor(currentColor);
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(strokeWidth);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        for (int i = 0; i < paths.size(); i++) {
            canvas.drawPath(paths.get(i), paints.get(i));
        }
        canvas.drawPath(path, paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {

        float x = event.getX();
        float y = event.getY();

        switch (event.getAction()) {

            case MotionEvent.ACTION_DOWN:
                path = new Path();
                path.moveTo(x, y);
                invalidate();
                return true;

            case MotionEvent.ACTION_MOVE:
                path.lineTo(x, y);
                invalidate();
                break;

            case MotionEvent.ACTION_UP:
                paths.add(path);

                Paint newPaint = new Paint(paint);
                paints.add(newPaint);

                path = new Path();
                break;
        }

        return true;
    }

    public void setColor(int color) {
        currentColor = color;
        eraserMode = false;
        paint.setColor(color);
        paint.setStrokeWidth(strokeWidth);
    }

    public void setEraser() {
        eraserMode = true;
        paint.setColor(CANVAS_BACKGROUND_COLOR);
        paint.setStrokeWidth(ERASER_STROKE_WIDTH);
    }

    public void setStrokeWidth(float width) {
        strokeWidth = width;
        if (eraserMode) {
            paint.setStrokeWidth(ERASER_STROKE_WIDTH);
        } else {
            paint.setColor(currentColor);
            paint.setStrokeWidth(width);
        }
    }

    public void clearCanvas() {
        paths.clear();
        paints.clear();
        path.reset();
        invalidate();
    }

    public void undo() {
        if (paths.size() > 0) {
            paths.remove(paths.size() - 1);
            paints.remove(paints.size() - 1);
            invalidate();
        }
    }

    public Bitmap exportBitmap() {
        Bitmap bitmap = Bitmap.createBitmap(getWidth(), getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(CANVAS_BACKGROUND_COLOR);

        for (int i = 0; i < paths.size(); i++) {
            canvas.drawPath(paths.get(i), paints.get(i));
        }

        return bitmap;
    }
}
