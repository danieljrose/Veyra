package com.facetracking.detection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.opencv.core.Rect;

import com.facetracking.model.Face;

/** The tracker is plain Java, so none of these tests need a webcam or OpenCV natives. */
class FaceTrackerTest {

    private static final Rect[] NONE = new Rect[0];

    private static Rect[] boxes(Rect... rects) {
        return rects;
    }

    /** Feeds the same detection until the tracker confirms it. */
    private static List<Face> confirm(FaceTracker tracker, Rect... rects) {
        List<Face> faces = List.of();
        for (int i = 0; i < 3; i++) {
            faces = tracker.update(rects);
        }
        return faces;
    }

    @Test
    void newFaceIsHiddenUntilSeenSeveralFramesInARow() {
        FaceTracker tracker = new FaceTracker();
        Rect face = new Rect(100, 100, 80, 80);

        assertTrue(tracker.update(boxes(face)).isEmpty());
        assertTrue(tracker.update(boxes(face)).isEmpty());
        assertEquals(1, tracker.update(boxes(face)).size());
    }

    @Test
    void oneFrameFlickerNeverBecomesAFace() {
        FaceTracker tracker = new FaceTracker();
        Rect falseAlarm = new Rect(300, 50, 60, 60);

        for (int i = 0; i < 10; i++) {
            assertTrue(tracker.update(boxes(falseAlarm)).isEmpty());
            assertTrue(tracker.update(NONE).isEmpty());
        }
    }

    @Test
    void confirmedFaceSurvivesShortDropoutsThenDisappears() {
        FaceTracker tracker = new FaceTracker();
        int id = confirm(tracker, new Rect(100, 100, 80, 80)).get(0).id();

        for (int i = 0; i < 8; i++) {
            List<Face> faces = tracker.update(NONE);
            assertEquals(1, faces.size(), "should persist on missed frame " + (i + 1));
            assertEquals(id, faces.get(0).id());
        }

        assertTrue(tracker.update(NONE).isEmpty(), "should be dropped after too many misses");
    }

    @Test
    void faceKeepsItsIdAfterAShortDropout() {
        FaceTracker tracker = new FaceTracker();
        Rect face = new Rect(100, 100, 80, 80);
        int id = confirm(tracker, face).get(0).id();

        tracker.update(NONE);
        tracker.update(NONE);
        tracker.update(NONE);

        List<Face> faces = tracker.update(boxes(face));

        assertEquals(1, faces.size());
        assertEquals(id, faces.get(0).id());
    }

    @Test
    void idStaysTheSameWhileTheFaceMoves() {
        FaceTracker tracker = new FaceTracker();
        int id = confirm(tracker, new Rect(100, 100, 80, 80)).get(0).id();

        for (int step = 1; step <= 20; step++) {
            List<Face> faces = tracker.update(boxes(new Rect(100 + step * 6, 100, 80, 80)));

            assertEquals(1, faces.size());
            assertEquals(id, faces.get(0).id());
        }
    }

    @Test
    void smoothingReducesJitter() {
        FaceTracker tracker = new FaceTracker();
        confirm(tracker, new Rect(100, 100, 80, 80));

        // The detector flips between two positions 10px apart.
        double previous = Double.NaN;
        double largestStep = 0;

        for (int i = 0; i < 20; i++) {
            int x = (i % 2 == 0) ? 110 : 100;
            double shown = tracker.update(boxes(new Rect(x, 100, 80, 80))).get(0).x();

            if (!Double.isNaN(previous)) {
                largestStep = Math.max(largestStep, Math.abs(shown - previous));
            }
            previous = shown;
        }

        assertTrue(largestStep < 5, "shown box moved " + largestStep + "px, raw jitter was 10px");
    }

    @Test
    void twoFacesAreTrackedSeparately() {
        FaceTracker tracker = new FaceTracker();
        Rect left = new Rect(50, 100, 80, 80);
        Rect right = new Rect(400, 100, 80, 80);

        List<Face> faces = confirm(tracker, left, right);

        assertEquals(2, faces.size());
        assertNotEquals(faces.get(0).id(), faces.get(1).id());

        // Detections arriving in the opposite order must not swap the ids.
        int leftId = faces.stream().filter(f -> f.x() < 200).findFirst().orElseThrow().id();
        List<Face> again = tracker.update(boxes(right, left));

        assertEquals(leftId, again.stream().filter(f -> f.x() < 200).findFirst().orElseThrow().id());
    }

    @Test
    void aFaceThatLeavesAndAnotherThatArrivesGetDifferentIds() {
        FaceTracker tracker = new FaceTracker();
        int firstId = confirm(tracker, new Rect(50, 100, 80, 80)).get(0).id();

        for (int i = 0; i < 10; i++) {
            tracker.update(NONE);
        }

        int secondId = confirm(tracker, new Rect(400, 100, 80, 80)).get(0).id();

        assertNotEquals(firstId, secondId);
    }

    @Test
    void resetForgetsEverything() {
        FaceTracker tracker = new FaceTracker();
        confirm(tracker, new Rect(100, 100, 80, 80));

        tracker.reset();

        assertTrue(tracker.update(NONE).isEmpty());
    }
}
