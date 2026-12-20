package com.facetracking.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.awt.image.BufferedImage;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.opencv.core.CvType;
import org.opencv.core.Mat;

class ImageConverterTest {

    @BeforeAll
    static void loadOpenCv() {
        OpenCvLoader.load();
    }

    @Test
    void convertsBgrPixelsToTheCorrectColours() {
        Mat mat = new Mat(1, 2, CvType.CV_8UC3);
        // OpenCV stores blue, green, red.
        mat.put(0, 0, 10, 20, 30, 200, 150, 100);

        BufferedImage image = ImageConverter.toBufferedImage(mat);

        assertEquals(2, image.getWidth());
        assertEquals(1, image.getHeight());
        assertEquals(0xFF1E140A, image.getRGB(0, 0), "R=30 G=20 B=10");
        assertEquals(0xFF6496C8, image.getRGB(1, 0), "R=100 G=150 B=200");

        mat.release();
    }

    @Test
    void convertsGreyscaleImages() {
        Mat mat = new Mat(2, 2, CvType.CV_8UC1);
        mat.put(0, 0, 0, 255, 128, 64);

        BufferedImage image = ImageConverter.toBufferedImage(mat);

        assertEquals(BufferedImage.TYPE_BYTE_GRAY, image.getType());
        assertEquals(2, image.getWidth());
        assertEquals(2, image.getHeight());

        mat.release();
    }

    @Test
    void rejectsUnsupportedChannelCounts() {
        Mat mat = new Mat(2, 2, CvType.CV_8UC4);

        assertThrows(IllegalArgumentException.class,
                () -> ImageConverter.toBufferedImage(mat));

        mat.release();
    }
}
