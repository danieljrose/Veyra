
package com.facetracking.detection;

import java.util.List;
import java.util.Locale;

import org.opencv.core.Mat;
import org.opencv.core.Point;
import org.opencv.core.Scalar;
import org.opencv.imgproc.Imgproc;

import com.facetracking.model.Face;

public class FaceDrawer {

    // OpenCV colours are BGR, so (0, 255, 0) is green.
    private static final Scalar BOX_COLOUR = new Scalar(0, 255, 0);
    private static final Scalar OUTLINE_COLOUR = new Scalar(0, 0, 0);

    private static final int BOX_THICKNESS = 2;
    private static final int FONT = Imgproc.FONT_HERSHEY_SIMPLEX;
    private static final double FONT_SCALE = 0.6;

    public void drawFaces(Mat frame, List<Face> faces) {

        for (Face face : faces) {

            Imgproc.rectangle(
                    frame,
                    new Point(face.left(), face.top()),
                    new Point(face.right(), face.bottom()),
                    BOX_COLOUR,
                    BOX_THICKNESS
            );

            // Label sits above the box, or just inside it if there is no room.
            int labelY = face.top() > 24 ? face.top() - 8 : face.top() + 22;

            drawText(frame, "Face " + face.id(), face.left(), labelY);
        }
    }

    public void drawInfo(Mat frame, double fps, int faceCount) {

        String text = String.format(
                Locale.ROOT,
                "FPS: %.1f   Faces: %d",
                fps,
                faceCount
        );

        drawText(frame, text, 10, 25);
    }

    /** Green text with a dark outline so it stays readable on any background. */
    private void drawText(Mat frame, String text, int x, int y) {

        Point origin = new Point(x, y);

        Imgproc.putText(frame, text, origin, FONT, FONT_SCALE, OUTLINE_COLOUR, 4);
        Imgproc.putText(frame, text, origin, FONT, FONT_SCALE, BOX_COLOUR, 1);
    }
}
