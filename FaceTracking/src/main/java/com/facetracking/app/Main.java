
package com.facetracking.app;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.facetracking.camera.CameraManager;
import com.facetracking.camera.CameraService;
import com.facetracking.detection.DetectionSettings;
import com.facetracking.detection.FaceDetector;
import com.facetracking.detection.FrameProcessor;
import com.facetracking.ui.MainWindow;
import com.facetracking.util.OpenCvLoader;
import com.facetracking.util.ResourceExtractor;

public final class Main {

    private static final Logger LOGGER =
        Logger.getLogger(Main.class.getName());

    private static final String CLASSIFIER_RESOURCE =
            "/classifiers/haarcascade_frontalface_default.xml";

    /**
     * Which webcam to use. Index 0 is the default camera. If you have several
     * (or a virtual camera such as OBS), run with -Dcamera.index=1 and so on.
     */
    private static final int CAMERA_INDEX = Integer.getInteger("camera.index", 0);

    private Main() {
    }

    public static void main(String[] args) {

        System.out.println("Starting Face Tracking...");

        try {
            OpenCvLoader.load();

            String classifierPath = ResourceExtractor.extractToTempFile(
                    CLASSIFIER_RESOURCE,
                    "haarcascade_frontalface_default",
                    ".xml"
            );

            DetectionSettings settings = new DetectionSettings();

            FaceDetector detector = new FaceDetector(classifierPath, settings);
            FrameProcessor processor = new FrameProcessor(detector, settings);

            SwingUtilities.invokeLater(() -> showWindow(processor, settings));

        } catch (IOException | IllegalStateException | UnsatisfiedLinkError exception) {
            LOGGER.log(Level.SEVERE, "Could not initialise face tracking.", exception);

            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                    null,
                    "Face Tracking could not start:\n" + exception.getMessage(),
                    "Face Tracking",
                    JOptionPane.ERROR_MESSAGE
            ));
        }
    }

    private static void showWindow(
            FrameProcessor processor,
            DetectionSettings settings
    ) {

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception exception) {
            // The default look and feel is fine if the native one is unavailable.
        }

        MainWindow window = new MainWindow(settings);

        CameraService cameraService = new CameraService(
                new CameraManager(),
                processor,
                window.getVideoPanel(),
                CAMERA_INDEX,
                new CameraService.Listener() {

                    @Override
                    public void onStarted() {
                        window.setStatus("Camera running");
                    }

                    @Override
                    public void onStopped(String error) {
                        window.setCameraRunning(false);
                        window.setStatus(error != null ? error : "Camera stopped");
                    }
                }
        );

        window.getStartButton().addActionListener(event -> {

            if (cameraService.start()) {
                window.setCameraRunning(true);
                window.setStatus("Opening camera...");
            }
        });

        window.getStopButton().addActionListener(event -> {

            cameraService.stop();

            window.getStopButton().setEnabled(false);
            window.setStatus("Stopping camera...");
        });

        window.addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent event) {

                cameraService.close();
                window.close();
            }
        });

        window.show();
    }
}
