package com.example.inspireus;

import android.content.Context;

import org.tensorflow.lite.Interpreter;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;

public class MoodPredictor {

    private Interpreter interpreter;

    public MoodPredictor(Context context) throws IOException {
        interpreter = new Interpreter(loadModelFile(context));
    }

    private MappedByteBuffer loadModelFile(Context context) throws IOException {

        FileInputStream inputStream =
                new FileInputStream(context.getAssets()
                        .openFd("InspireUs_Model.tflite")
                        .getFileDescriptor());

        FileChannel fileChannel = inputStream.getChannel();

        long startOffset = context.getAssets()
                .openFd("InspireUs_Model.tflite")
                .getStartOffset();

        long declaredLength = context.getAssets()
                .openFd("InspireUs_Model.tflite")
                .getDeclaredLength();

        return fileChannel.map(FileChannel.MapMode.READ_ONLY,
                startOffset,
                declaredLength);
    }

    public String predictMood(float[] inputValues) {

        float[][] input = new float[1][5];
        input[0] = inputValues;

        float[][] output = new float[1][4];

        interpreter.run(input, output);

        int maxIndex = 0;
        float maxValue = output[0][0];

        for (int i = 1; i < 4; i++) {
            if (output[0][i] > maxValue) {
                maxValue = output[0][i];
                maxIndex = i;
            }
        }

        switch (maxIndex) {
            case 0:
                return "Bored";
            case 1:
                return "Lazy";
            case 2:
                return "Sad";
            case 3:
                return "Stressed";
            default:
                return "Unknown";
        }
    }
}