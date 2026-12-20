package com.facetracking.detection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.Rect;
import org.opencv.core.Size;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;

import com.facetracking.util.OpenCvLoader;
import com.facetracking.util.ResourceExtractor;

/**
 * Runs the real classifier on a still photo (NASA's portrait of astronaut
 * Eileen Collins, public domain), so detection is tested without a webcam.
 */
class FaceDetectorTest {

    private static FaceDetector detector;
    private static Mat photo;

    @BeforeAll
    static void setUp() throws IOException {
        OpenCvLoader.load();

        String classifier = ResourceExtractor.extractToTempFile(
                "/classifiers/haarcascade_frontalface_default.xml", "cascade", ".xml");
        detector = new FaceDetector(classifier);

        String image = ResourceExtractor.extractToTempFile(
                "/images/sample_face.jpg", "sample_face", ".jpg");
        photo = Imgcodecs.imread(image);

        assertFalse(photo.empty(), "test photo should load");
    }

    @AfterAll
    static void tearDown() {
        photo.release();
    }

    @Test
    void findsNothingInAnEmptyFrame() {
        Mat blank = Mat.zeros(480, 640, CvType.CV_8UC3);

        assertEquals(0, detector.detectFaces(blank).length);

        blank.release();
    }

    @Test
    void findsTheFaceInAPhoto() {
        Rect[] faces = detector.detectFaces(photo);

        assertTrue(faces.length >= 1, "expected at least one face");

        Rect face = faces[0];
        assertTrue(face.x >= 0 && face.y >= 0, "box should start inside the photo");
        assertTrue(face.x + face.width <= photo.cols(), "box should end inside the photo");
        assertTrue(face.y + face.height <= photo.rows(), "box should end inside the photo");
    }

    @Test
    void boxesStayAccurateWhenLargeFramesAreShrunkForSpeed() {
        Rect[] original = detector.detectFaces(photo);

        // 1536px wide is above the detector's 640px search width, so it is
        // shrunk internally and the boxes must be scaled back up.
        Mat large = new Mat();
        Imgproc.resize(photo, large, new Size(), 3, 3, Imgproc.INTER_CUBIC);

        Rect[] scaled = detector.detectFaces(large);

        assertTrue(original.length >= 1 && scaled.length >= 1, "face expected in both");

        double expectedX = original[0].x * 3.0;
        double expectedY = original[0].y * 3.0;
        double expectedWidth = original[0].width * 3.0;

        assertEquals(expectedX, scaled[0].x, expectedWidth * 0.25);
        assertEquals(expectedY, scaled[0].y, expectedWidth * 0.25);
        assertEquals(expectedWidth, scaled[0].width, expectedWidth * 0.25);

        large.release();
    }

    @Test
    void strictnessSettingChangesHowPickyTheDetectorIs() {
        DetectionSettings lenient = new DetectionSettings();
        lenient.setStrictness(DetectionSettings.MIN_STRICTNESS);

        DetectionSettings strict = new DetectionSettings();
        strict.setStrictness(DetectionSettings.MAX_STRICTNESS);

        // Same classifier file, different settings.
        String classifier;
        try {
            classifier = ResourceExtractor.extractToTempFile(
                    "/classifiers/haarcascade_frontalface_default.xml", "cascade", ".xml");
        } catch (IOException exception) {
            throw new AssertionError(exception);
        }

        int lenientCount = new FaceDetector(classifier, lenient).detectFaces(photo).length;
        int strictCount = new FaceDetector(classifier, strict).detectFaces(photo).length;

        assertTrue(lenientCount >= strictCount,
                "lenient found " + lenientCount + ", strict found " + strictCount);
    }

    @Test
    void settingsClampStrictnessToAValidRange() {
        DetectionSettings settings = new DetectionSettings();

        settings.setStrictness(-5);
        assertEquals(DetectionSettings.MIN_STRICTNESS, settings.getStrictness());

        settings.setStrictness(999);
        assertEquals(DetectionSettings.MAX_STRICTNESS, settings.getStrictness());
    }
}
