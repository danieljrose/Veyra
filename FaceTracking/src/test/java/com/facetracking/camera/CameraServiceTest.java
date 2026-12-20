package com.facetracking.camera;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.opencv.core.Mat;
import org.opencv.imgcodecs.Imgcodecs;

import com.facetracking.detection.DetectionSettings;
import com.facetracking.detection.FaceDetector;
import com.facetracking.detection.FrameProcessor;
import com.facetracking.ui.VideoPanel;
import com.facetracking.util.OpenCvLoader;
import com.facetracking.util.ResourceExtractor;

/**
 * Tests the camera thread's lifecycle with a fake camera, so no webcam is needed.
 */
class CameraServiceTest {

    private static String classifier;
    private static String photoPath;

    private CameraService service;

    /** A stand-in webcam that replays the test photo. */
    private static final class FakeCamera extends CameraManager {

        private final boolean canOpen;
        private final int framesBeforeFailure;

        final AtomicInteger framesServed = new AtomicInteger();
        final AtomicInteger releases = new AtomicInteger();

        FakeCamera(boolean canOpen, int framesBeforeFailure) {
            this.canOpen = canOpen;
            this.framesBeforeFailure = framesBeforeFailure;
        }

        @Override
        public boolean open(int cameraIndex) {
            return canOpen;
        }

        @Override
        public Mat readFrame() {
            if (framesBeforeFailure >= 0 && framesServed.get() >= framesBeforeFailure) {
                return null;
            }
            framesServed.incrementAndGet();
            return Imgcodecs.imread(photoPath);
        }

        @Override
        public void release() {
            releases.incrementAndGet();
        }
    }

    /** Collects listener callbacks (delivered on the Swing thread) in order. */
    private static final class Events implements CameraService.Listener {

        final LinkedBlockingQueue<String> queue = new LinkedBlockingQueue<>();

        @Override
        public void onStarted() {
            queue.add("started");
        }

        @Override
        public void onStopped(String error) {
            queue.add(error == null ? "stopped" : "stopped:" + error);
        }

        String next() throws InterruptedException {
            String event = queue.poll(10, TimeUnit.SECONDS);
            assertNotNull(event, "timed out waiting for a camera event");
            return event;
        }
    }

    @BeforeAll
    static void setUp() throws IOException {
        OpenCvLoader.load();
        classifier = ResourceExtractor.extractToTempFile(
                "/classifiers/haarcascade_frontalface_default.xml", "cascade", ".xml");
        photoPath = ResourceExtractor.extractToTempFile(
                "/images/sample_face.jpg", "sample_face", ".jpg");
    }

    @AfterEach
    void closeService() {
        if (service != null) {
            service.close();
        }
    }

    private CameraService serviceFor(FakeCamera camera, Events events) {
        DetectionSettings settings = new DetectionSettings();
        FrameProcessor processor =
                new FrameProcessor(new FaceDetector(classifier, settings), settings);

        service = new CameraService(camera, processor, new VideoPanel(), 0, events);
        return service;
    }

    @Test
    void startsProcessesFramesAndStopsCleanly() throws InterruptedException {
        FakeCamera camera = new FakeCamera(true, -1);
        Events events = new Events();

        assertTrue(serviceFor(camera, events).start());
        assertEquals("started", events.next());

        // Let a few frames flow through detection, tracking and drawing.
        long deadline = System.currentTimeMillis() + 10_000;
        while (camera.framesServed.get() < 3 && System.currentTimeMillis() < deadline) {
            Thread.sleep(20);
        }
        assertTrue(camera.framesServed.get() >= 3, "frames should be flowing");

        service.stop();

        assertEquals("stopped", events.next());
        assertFalse(service.isRunning());
        assertTrue(camera.releases.get() >= 1, "camera must be released on stop");
    }

    @Test
    void canBeRestartedAfterStopping() throws InterruptedException {
        FakeCamera camera = new FakeCamera(true, -1);
        Events events = new Events();
        serviceFor(camera, events);

        for (int round = 0; round < 3; round++) {
            assertTrue(service.start(), "start should work on round " + round);
            assertEquals("started", events.next());

            service.stop();
            assertEquals("stopped", events.next());
        }
    }

    @Test
    void refusesToStartTwice() throws InterruptedException {
        FakeCamera camera = new FakeCamera(true, -1);
        Events events = new Events();

        assertTrue(serviceFor(camera, events).start());
        assertFalse(service.start(), "second start while running must be refused");

        assertEquals("started", events.next());
        service.stop();
        assertEquals("stopped", events.next());
    }

    @Test
    void reportsAnErrorWhenTheCameraCannotBeOpened() throws InterruptedException {
        FakeCamera camera = new FakeCamera(false, -1);
        Events events = new Events();

        assertTrue(serviceFor(camera, events).start());

        String event = events.next();
        assertTrue(event.startsWith("stopped:Could not open camera 0"), event);
    }

    @Test
    void reportsAnErrorWhenTheCameraDisappears() throws InterruptedException {
        FakeCamera camera = new FakeCamera(true, 5);
        Events events = new Events();

        assertTrue(serviceFor(camera, events).start());
        assertEquals("started", events.next());

        assertEquals("stopped:Lost connection to the camera.", events.next());
        assertTrue(camera.releases.get() >= 1);
    }

    @Test
    void cannotStartAfterClose() {
        FakeCamera camera = new FakeCamera(true, -1);

        serviceFor(camera, new Events()).close();

        assertFalse(service.start());
        // close() runs again in @AfterEach, so calling it twice must be safe too.
    }
}
