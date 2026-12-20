
package com.facetracking.detection;

import java.util.List;

import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.core.Rect;

import com.facetracking.model.Face;
import com.facetracking.util.FpsCounter;

public class FrameProcessor {

    private final FaceDetector detector;
    private final FaceTracker tracker;
    private final FaceDrawer drawer;
    private final DetectionSettings settings;
    private final FpsCounter fpsCounter;

    public FrameProcessor(FaceDetector detector, DetectionSettings settings) {
        this.detector = detector;
        this.settings = settings;
        this.tracker = new FaceTracker();
        this.drawer = new FaceDrawer();
        this.fpsCounter = new FpsCounter();
    }

    /** Detects, tracks and draws on the frame in place. */
    public DetectionResult process(Mat frame) {

        // Mirror first, so boxes and text are drawn the right way round.
        if (settings.isMirrored()) {
            Core.flip(frame, frame, 1);
        }

        Rect[] detections = detector.detectFaces(frame);

        List<Face> faces = tracker.update(detections);

        double fps = fpsCounter.tick();

        drawer.drawFaces(frame, faces);
        drawer.drawInfo(frame, fps, faces.size());

        return new DetectionResult(frame, faces, fps);
    }

    /** Clears tracking and FPS history, e.g. when the camera restarts. */
    public void reset() {
        tracker.reset();
        fpsCounter.reset();
    }
}
