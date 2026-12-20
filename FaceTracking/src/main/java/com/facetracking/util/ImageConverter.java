
package com.facetracking.util;

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;

import org.opencv.core.Mat;

public final class ImageConverter {

    private ImageConverter() {
    }

    public static BufferedImage toBufferedImage(Mat frame) {

        int imageType = switch (frame.channels()) {
            case 1 -> BufferedImage.TYPE_BYTE_GRAY;
            case 3 -> BufferedImage.TYPE_3BYTE_BGR;
            default -> throw new IllegalArgumentException(
        
                "Unsupported image channel count: " + frame.channels()
        
            );
        };

        byte[] pixels = new byte[
                (int) (frame.total() * frame.channels())
        ];

        frame.get(0, 0, pixels);

        BufferedImage image = new BufferedImage(
                frame.cols(),
                frame.rows(),
                imageType
        );

        byte[] targetPixels = (
                (DataBufferByte) image.getRaster().getDataBuffer()
        ).getData();

        System.arraycopy(
                pixels,
                0,
                targetPixels,
                0,
                pixels.length
        );

        return image;
    }
}
