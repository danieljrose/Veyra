
package com.facetracking.detection;

import java.util.List;

import org.opencv.core.Mat;

import com.facetracking.model.Face;

public class DetectionResult {

    private final Mat frame;
    private final List<Face> faces;
    private final double fps;

    public DetectionResult(Mat frame, List<Face> faces, double fps) {
        this.frame = frame;
        this.faces = faces;
        this.fps = fps;
    }

    /** The frame with boxes and overlay already drawn on it. */
    public Mat getFrame() {
        return frame;
    }

    public List<Face> getFaces() {
        return faces;
    }

    public double getFps() {
        return fps;
    }
}
