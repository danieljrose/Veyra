
package com.facetracking.camera;

import org.opencv.core.Mat;
import org.opencv.videoio.VideoCapture;
import org.opencv.videoio.Videoio;

public class CameraManager implements AutoCloseable {

    private static final boolean WINDOWS =
            System.getProperty("os.name", "").toLowerCase().contains("win");

    private final VideoCapture capture = new VideoCapture();

    public boolean open(int cameraIndex) {

        // DirectShow starts much faster than the default backend on Windows,
        // but it does not exist on macOS or Linux.
        if (WINDOWS) {
            capture.open(cameraIndex, Videoio.CAP_DSHOW);
        }

        if (!capture.isOpened()) {
            capture.release();
            capture.open(cameraIndex);
        }

        return capture.isOpened();
    }

    public Mat readFrame() {

        Mat frame = new Mat();

        if (!capture.read(frame) || frame.empty()) {
            frame.release();
            return null;
        }

        return frame;
    }

    public boolean isOpened() {
        return capture.isOpened();
    }

    public void release() {
        capture.release();
    }

    @Override
    public void close() {
        capture.release();
    }

}
