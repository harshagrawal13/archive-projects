package com.example.intel.cancerx;

import android.annotation.SuppressLint;
import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;
import android.graphics.Bitmap;

import org.tensorflow.lite.Interpreter;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;


public class TensorFlowImageClassifier implements Classifier {
    // Declare all the constants required for the model

    // MAX_RESULTS is the number of results to be displayed on the screen
    private static final int MAX_RESULTS = 3;

    // Batch Size means 1 image per inference
    private static final int BATCH_SIZE = 1;

    // pixel size refers to 1 byte value for all three pixels - rgb
    private static final int PIXEL_SIZE = 3;

    // Threshold decided whether a prediction is worth being displayed
    private static final float THRESHOLD = 0.1f;

    // Declare our interpreter
    private Interpreter interpreter;

    // inputSize is 224 (MobileNets model)
    private int inputSize;

    // Declare a private list labelList to store the labels
    private List<String> labelList;

    private TensorFlowImageClassifier() {

    }
    // Create an asset manager
        static Classifier create(AssetManager assetManager,
                             String modelPath,
                             String labelPath,
                             int inputSize) throws IOException {

        // // Creates a classifier from the given model path and set the features from the required constants
        TensorFlowImageClassifier classifier = new TensorFlowImageClassifier();
        classifier.interpreter = new Interpreter(classifier.loadModelFile(assetManager, modelPath));
        classifier.labelList = classifier.loadLabelList(assetManager, labelPath);
        classifier.inputSize = inputSize;
        // Lastly return the classifier
        return classifier;
    }

    // create a list function to recognize the image by passing the bitmap as the arguement
    @Override
    public List<Recognition> recognizeImage(Bitmap bitmap) {
        // Bitmap is converted to bytebuffer format
        ByteBuffer byteBuffer = convertBitmapToByteBuffer(bitmap);

        // Create a void array by the size of 1 * Label size to store the softmax/confidence values for each class
        byte[][] result = new byte[1][labelList.size()];

        // The converted bytebuffer and the empty array is passed through the interpreter
        interpreter.run(byteBuffer, result);
        // Get sorted results is called to properly sort the results into a list of arrays
        return getSortedResult(result);
    }

    @Override
    public void close() {
        interpreter.close();
        interpreter = null;
    }

    // Create the loadModel function to import the model into the app
    private MappedByteBuffer loadModelFile(AssetManager assetManager, String modelPath) throws IOException {
        AssetFileDescriptor fileDescriptor = assetManager.openFd(modelPath);
        FileInputStream inputStream = new FileInputStream(fileDescriptor.getFileDescriptor());
        FileChannel fileChannel = inputStream.getChannel();
        long startOffset = fileDescriptor.getStartOffset();
        long declaredLength = fileDescriptor.getDeclaredLength();
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
    }

    // The method is to the get the labels and the size
    private List<String> loadLabelList(AssetManager assetManager, String labelPath) throws IOException {
        // Creates a new list
        List<String> labelList = new ArrayList<>();
        BufferedReader reader = new BufferedReader(new InputStreamReader(assetManager.open(labelPath)));
        String line;
        // Add the labels from the line read from the label path
        while ((line = reader.readLine()) != null) {
            labelList.add(line);
        }
        // close the reader and return the generated label list
        reader.close();
        return labelList;
    }

    private ByteBuffer convertBitmapToByteBuffer(Bitmap bitmap) {
        // Create a byte buffer of the computational size of the trainable varables which is batch into input_size into pixel size
        ByteBuffer byteBuffer = ByteBuffer.allocateDirect(BATCH_SIZE * inputSize * inputSize * PIXEL_SIZE);

        byteBuffer.order(ByteOrder.nativeOrder());
        int[] intValues = new int[inputSize * inputSize];
        bitmap.getPixels(intValues, 0, bitmap.getWidth(), 0, 0, bitmap.getWidth(), bitmap.getHeight());
        int pixel = 0;
        for (int i = 0; i < inputSize; ++i) {
            for (int j = 0; j < inputSize; ++j) {
                final int val = intValues[pixel++];
                byteBuffer.put((byte) ((val >> 16) & 0xFF));
                byteBuffer.put((byte) ((val >> 8) & 0xFF));
                byteBuffer.put((byte) (val & 0xFF));
            }
        }
        return byteBuffer;
    }

    // This is the function for getSortedResults
    @SuppressLint("DefaultLocale")
    private List<Recognition> getSortedResult(byte[][] labelProbArray) {

        PriorityQueue<Recognition> pq =
                new PriorityQueue<>(
                        MAX_RESULTS,
                        new Comparator<Recognition>() {
                            @Override
                            public int compare(Recognition lhs, Recognition rhs) {
                                return Float.compare(rhs.getConfidence(), lhs.getConfidence());
                            }
                        });

        for (int i = 0; i < labelList.size(); ++i) {
            float confidence = (labelProbArray[0][i] & 0xff) / 255.0f;
            if (confidence > THRESHOLD) {
                pq.add(new Recognition("" + i,
                        labelList.size() > i ? labelList.get(i) : "unknown",
                        confidence));
            }
        }

        final ArrayList<Recognition> recognitions = new ArrayList<>();
        int recognitionsSize = Math.min(pq.size(), MAX_RESULTS);
        for (int i = 0; i < recognitionsSize; ++i) {
            recognitions.add(pq.poll());
        }

        return recognitions;
    }

}
