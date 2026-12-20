
package com.facetracking.detection;

import org.opencv.core.Mat;
import org.opencv.core.MatOfRect;
import org.opencv.core.Rect;
import org.opencv.core.Size;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.CascadeClassifier;

public class FaceDetector {

    private final CascadeClassifier classifier;
    private final DetectionSettings settings;

    private static final double SCALE_FACTOR = 1.1;
    private static final Size MIN_FACE_SIZE = new Size(30, 30);

    /**
     * Wider frames are shrunk to this width before searching. Detection cost
     * grows with pixel count, and faces are still easy to find at this size.
     */
    private static final int MAX_DETECTION_WIDTH = 640;

    public FaceDetector(String classifierPath) {
        this(classifierPath, new DetectionSettings());
    }

    public FaceDetector(String classifierPath, DetectionSettings settings) {

        this.settings = settings;
        classifier = new CascadeClassifier(classifierPath);

        if (classifier.empty()) {
            throw new IllegalStateException(
                    "Could not load face detection classifier."
            );
        }
    }

    /** Returns face boxes in the coordinates of the frame that was passed in. */
    public Rect[] detectFaces(Mat frame) {

        Mat greyFrame = new Mat();
        Mat searchFrame = null;
        MatOfRect detections = new MatOfRect();

        try {
            Imgproc.cvtColor(
                    frame,
                    greyFrame,
                    Imgproc.COLOR_BGR2GRAY
            );

            double scale = 1.0;
            searchFrame = greyFrame;

            if (frame.cols() > MAX_DETECTION_WIDTH) {
                scale = (double) MAX_DETECTION_WIDTH / frame.cols();
                searchFrame = new Mat();

                Imgproc.resize(
                        greyFrame,
                        searchFrame,
                        new Size(),
                        scale,
                        scale,
                        Imgproc.INTER_AREA
                );
            }

            Imgproc.equalizeHist(searchFrame, searchFrame);

            classifier.detectMultiScale(
                    searchFrame,
                    detections,
                    SCALE_FACTOR,
                    settings.getStrictness(),
                    0,
                    MIN_FACE_SIZE,
                    new Size()
            );

            Rect[] found = detections.toArray();

            if (scale != 1.0) {
                for (int i = 0; i < found.length; i++) {
                    found[i] = scaleUp(found[i], scale);
                }
            }

            return found;

        } finally {
            greyFrame.release();
            if (searchFrame != null && searchFrame != greyFrame) {
                searchFrame.release();
            }
            detections.release();
        }
    }

    private static Rect scaleUp(Rect rect, double scale) {
        return new Rect(
                (int) Math.round(rect.x / scale),
                (int) Math.round(rect.y / scale),
                (int) Math.round(rect.width / scale),
                (int) Math.round(rect.height / scale)
        );
    }
}
