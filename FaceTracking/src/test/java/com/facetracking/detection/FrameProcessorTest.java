package com.facetracking.detection;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.imgcodecs.Imgcodecs;

import com.facetracking.util.OpenCvLoader;
import com.facetracking.util.ResourceExtractor;

class FrameProcessorTest {

    private static String classifier;
    private static String photoPath;

    @BeforeAll
    static void setUp() throws IOException {
        OpenCvLoader.load();
        classifier = ResourceExtractor.extractToTempFile(
                "/classifiers/haarcascade_frontalface_default.xml", "cascade", ".xml");
        photoPath = ResourceExtractor.extractToTempFile(
                "/images/sample_face.jpg", "sample_face", ".jpg");
    }

    private static FrameProcessor processor(DetectionSettings settings) {
        return new FrameProcessor(new FaceDetector(classifier, settings), settings);
    }

    @Test
    void mirrorSettingFlipsTheFrameLeftToRight() {
        DetectionSettings settings = new DetectionSettings();
        FrameProcessor processor = processor(settings);

        Mat frame = Mat.zeros(100, 200, CvType.CV_8UC3);
        frame.put(90, 5, 255, 255, 255); // white pixel near the bottom-left

        settings.setMirrored(true);
        Mat result = processor.process(frame).getFrame();

        assertArrayEquals(new double[] {255, 255, 255}, result.get(90, 194));
        assertArrayEquals(new double[] {0, 0, 0}, result.get(90, 5));

        frame.release();
    }

    @Test
    void leavesTheFrameUnflippedWhenMirrorIsOff() {
        DetectionSettings settings = new DetectionSettings();
        settings.setMirrored(false);
        FrameProcessor processor = processor(settings);

        Mat frame = Mat.zeros(100, 200, CvType.CV_8UC3);
        frame.put(90, 5, 255, 255, 255);

        Mat result = processor.process(frame).getFrame();

        assertArrayEquals(new double[] {255, 255, 255}, result.get(90, 5));

        frame.release();
    }

    @Test
    void trackedFaceAppearsAfterAFewFramesOfAPhoto() {
        DetectionSettings settings = new DetectionSettings();
        settings.setMirrored(false);
        FrameProcessor processor = processor(settings);

        int faces = 0;

        // A webcam feed is the same scene over and over, so feed the photo repeatedly.
        for (int i = 0; i < 4; i++) {
            Mat frame = Imgcodecs.imread(photoPath);
            faces = processor.process(frame).getFaces().size();
            frame.release();
        }

        assertTrue(faces >= 1, "face should be confirmed after a few frames");
    }

    @Test
    void resetClearsTrackedFaces() {
        DetectionSettings settings = new DetectionSettings();
        settings.setMirrored(false);
        FrameProcessor processor = processor(settings);

        for (int i = 0; i < 4; i++) {
            Mat frame = Imgcodecs.imread(photoPath);
            processor.process(frame);
            frame.release();
        }

        processor.reset();

        Mat frame = Imgcodecs.imread(photoPath);
        assertEquals(0, processor.process(frame).getFaces().size(),
                "a fresh track needs to be confirmed again");
        frame.release();
    }
}
