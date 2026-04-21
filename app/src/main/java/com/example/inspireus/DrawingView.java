package com.example.inspireus;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.Stack;

public class DrawingView extends View {

    private Paint currentPaint;
    private Path currentPath;

    private ArrayList<Stroke> strokes = new ArrayList<>();
    private Stack<Stroke> undoneStrokes = new Stack<>();

    private int currentColor = Color.BLACK;
    private float currentStrokeWidth = 10f;

    public DrawingView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        currentPaint = createPaint(currentColor, currentStrokeWidth);
    }

    private Paint createPaint(int color, float width) {
        Paint p = new Paint();
        p.setColor(color);
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setStrokeWidth(width);
        return p;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        for (Stroke stroke : strokes) {
            canvas.drawPath(stroke.path, stroke.paint);
        }

        if (currentPath != null) {
            canvas.drawPath(currentPath, currentPaint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {

        float x = event.getX();
        float y = event.getY();

        switch (event.getAction()) {

            case MotionEvent.ACTION_DOWN:
                currentPath = new Path();
                currentPath.moveTo(x, y);

                currentPaint = createPaint(currentColor, currentStrokeWidth);
                undoneStrokes.clear();
                break;

            case MotionEvent.ACTION_MOVE:
                currentPath.lineTo(x, y);
                break;

            case MotionEvent.ACTION_UP:
                strokes.add(new Stroke(currentPath, currentPaint));
                currentPath = null;
                break;
        }

        invalidate();
        return true;
    }

    // 🔹 Undo
    public void undo() {
        if (!strokes.isEmpty()) {
            undoneStrokes.push(strokes.remove(strokes.size() - 1));
            invalidate();
        }
    }

    // 🔹 Redo
    public void redo() {
        if (!undoneStrokes.isEmpty()) {
            strokes.add(undoneStrokes.pop());
            invalidate();
        }
    }

    // 🔹 Clear
    public void clearCanvas() {
        strokes.clear();
        undoneStrokes.clear();
        invalidate();
    }

    // 🔹 Set Color
    public void setColor(int color) {
        currentColor = color;
    }

    // 🔹 Brush Size
    public void setStrokeWidth(float width) {
        currentStrokeWidth = width;
    }

    // 🔹 Eraser
    public void enableEraser() {
        currentColor = Color.WHITE;
    }

    // 🔹 Export Bitmap (for saving)
    public Bitmap getBitmap() {
        Bitmap bitmap = Bitmap.createBitmap(getWidth(), getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        draw(canvas);
        return bitmap;
    }

    // 🔹 Stroke class
    private static class Stroke {
        Path path;
        Paint paint;

        Stroke(Path p, Paint paint) {
            this.path = p;
            this.paint = paint;
        }
    }
}