package com.facetracking.detection;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.Scalar;

import com.facetracking.model.Face;
import com.facetracking.util.OpenCvLoader;

class FaceDrawerTest {

    @BeforeAll
    static void loadOpenCv() {
        OpenCvLoader.load();
    }

    @Test
    void drawsAGreenBoxAroundTheFace() {
        Mat frame = Mat.zeros(200, 200, CvType.CV_8UC3);

        new FaceDrawer().drawFaces(frame, List.of(new Face(1, 50, 80, 60, 60)));

        // Middle of the left edge is green (BGR 0, 255, 0).
        assertArrayEquals(new double[] {0, 255, 0}, frame.get(110, 50));
        // The inside of the box is left untouched.
        assertArrayEquals(new double[] {0, 0, 0}, frame.get(110, 80));

        frame.release();
    }

    @Test
    void doesNotDrawAnythingWhenThereAreNoFaces() {
        Mat frame = Mat.zeros(100, 100, CvType.CV_8UC3);
        Mat untouched = frame.clone();

        new FaceDrawer().drawFaces(frame, List.of());

        Mat difference = new Mat();
        org.opencv.core.Core.absdiff(frame, untouched, difference);
        org.junit.jupiter.api.Assertions.assertEquals(
                0.0, org.opencv.core.Core.sumElems(difference).val[1]);

        frame.release();
        untouched.release();
        difference.release();
    }

    @Test
    void handlesFacesPartlyOutsideTheFrame() {
        Mat frame = new Mat(100, 100, CvType.CV_8UC3, new Scalar(0, 0, 0));
        FaceDrawer drawer = new FaceDrawer();

        assertDoesNotThrow(() -> drawer.drawFaces(frame, List.of(
                new Face(1, -30, -30, 80, 80),
                new Face(2, 70, 70, 80, 80),
                new Face(3, 0, 0, 40, 40)
        )));
        assertDoesNotThrow(() -> drawer.drawInfo(frame, 29.97, 3));

        frame.release();
    }
}
