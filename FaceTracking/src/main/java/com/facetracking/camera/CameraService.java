
package com.facetracking.camera;

import java.awt.image.BufferedImage;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.SwingUtilities;

import org.opencv.core.Mat;

import com.facetracking.detection.DetectionResult;
import com.facetracking.detection.FrameProcessor;
import com.facetracking.ui.VideoPanel;
import com.facetracking.util.ImageConverter;

/**
 * Runs the capture, detect and draw loop on a background thread so the window
 * stays responsive.
 */
public class CameraService {

    /** Called on the Swing thread, so it is safe to touch the UI from here. */
    public interface Listener {

        /** The camera opened and frames are flowing. */
        void onStarted();

        /** The loop has ended. The error is null for a normal Stop. */
        void onStopped(String error);
    }

    private static final Logger LOGGER =
            Logger.getLogger(CameraService.class.getName());

    /** About one second of failed reads at the 10 ms retry interval. */
    private static final int MAX_FAILED_READS = 100;

    private final CameraManager camera;
    private final FrameProcessor processor;
    private final VideoPanel videoPanel;
    private final int cameraIndex;
    private final Listener listener;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private volatile boolean running;

    /** True from start() until the loop has fully finished. Guarded by this. */
    private boolean active;

    public CameraService(
            CameraManager camera,
            FrameProcessor processor,
            VideoPanel videoPanel,
            int cameraIndex,
            Listener listener
    ) {
        this.camera = camera;
        this.processor = processor;
        this.videoPanel = videoPanel;
        this.cameraIndex = cameraIndex;
        this.listener = listener;
    }

    /**
     * Starts the camera in the background. Returns false if it is already
     * running or still shutting down. Opening can take a second or two, so
     * success or failure is reported through the listener, not here.
     */
    public synchronized boolean start() {

        if (active || executor.isShutdown()) {
            return false;
        }

        active = true;
        running = true;

        try {
            executor.submit(this::captureLoop);
        } catch (RejectedExecutionException exception) {
            active = false;
            running = false;
            return false;
        }

        return true;
    }

    public void stop() {
        running = false;
    }

    public boolean isRunning() {
        return running;
    }

    public void close() {

        stop();

        executor.shutdown();

        try {
            if (!executor.awaitTermination(2, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }

        } catch (InterruptedException exception) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    private void captureLoop() {

        String error = null;

        try {
            if (!camera.open(cameraIndex)) {
                error = "Could not open camera " + cameraIndex
                        + ". Is another app using it?";
                return;
            }

            processor.reset();

            SwingUtilities.invokeLater(listener::onStarted);

            int failedReads = 0;

            while (running) {

                Mat frame = camera.readFrame();

                if (frame == null) {

                    if (++failedReads >= MAX_FAILED_READS) {
                        error = "Lost connection to the camera.";
                        return;
                    }

                    LockSupport.parkNanos(10_000_000);
                    continue;
                }

                failedReads = 0;

                try {
                    DetectionResult result = processor.process(frame);

                    BufferedImage image =
                            ImageConverter.toBufferedImage(result.getFrame());

                    SwingUtilities.invokeLater(() ->
                            videoPanel.updateFrame(image)
                    );

                } finally {
                    frame.release();
                }
            }

        } catch (Exception exception) {
            LOGGER.log(Level.SEVERE, "Camera processing failed.", exception);
            error = "Camera processing failed: " + exception.getMessage();

        } finally {
            running = false;
            camera.release();

            synchronized (this) {
                active = false;
            }

            String finalError = error;

            SwingUtilities.invokeLater(() -> {
                videoPanel.clear();
                listener.onStopped(finalError);
            });
        }
    }
}
