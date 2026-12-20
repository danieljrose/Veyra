package com.facetracking.detection;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.opencv.core.Rect;

import com.facetracking.model.Face;

/**
 * Turns the raw, jittery output of the face detector into stable faces.
 *
 * A Haar cascade answers "where are faces in THIS frame?" with no memory, so
 * boxes wobble by a few pixels and a face can vanish for a frame or two. The
 * tracker adds memory:
 *
 * - Matching: each detection is paired with the closest existing track, so a
 *   face keeps the same id while it moves.
 * - Smoothing: a box moves only part of the way towards each new detection.
 * - Confirmation: a brand-new track must be seen several frames in a row
 *   before it is shown, which hides one-frame false positives.
 * - Persistence: a confirmed face stays on screen for a few frames after the
 *   detector loses it, which hides flicker.
 *
 * This class is pure Java (it only reads OpenCV's Rect), so it can be tested
 * without a webcam.
 */
public class FaceTracker {

    /** How far a box moves towards a new detection (0 = frozen, 1 = no smoothing). */
    private static final double SMOOTHING = 0.5;

    /** Minimum overlap for a detection to count as the same face as a track. */
    private static final double MIN_IOU = 0.2;

    /** Fallback match: centres closer than this fraction of the box width. */
    private static final double MAX_CENTRE_DISTANCE = 0.6;

    private static final int FRAMES_TO_CONFIRM = 3;
    private static final int MAX_MISSED_FRAMES = 8;

    private final List<Track> tracks = new ArrayList<>();
    private int nextId = 1;

    /**
     * Feeds one frame's raw detections in and returns the faces to display.
     */
    public List<Face> update(Rect[] detections) {

        boolean[] detectionUsed = new boolean[detections.length];
        boolean[] trackMatched = new boolean[tracks.size()];

        List<Match> candidates = new ArrayList<>();

        for (int t = 0; t < tracks.size(); t++) {
            for (int d = 0; d < detections.length; d++) {

                double score = matchScore(tracks.get(t), detections[d]);

                if (score > 0) {
                    candidates.add(new Match(t, d, score));
                }
            }
        }

        // Best overlaps first, so two nearby faces do not steal each other's track.
        candidates.sort(Comparator.comparingDouble(Match::score).reversed());

        for (Match match : candidates) {

            if (trackMatched[match.track()] || detectionUsed[match.detection()]) {
                continue;
            }

            tracks.get(match.track()).hit(detections[match.detection()]);
            trackMatched[match.track()] = true;
            detectionUsed[match.detection()] = true;
        }

        // Walk backwards so removing a track does not shift indexes still to visit.
        for (int t = tracks.size() - 1; t >= 0; t--) {

            if (trackMatched[t]) {
                continue;
            }

            Track track = tracks.get(t);
            track.missed++;

            if (!track.confirmed || track.missed > MAX_MISSED_FRAMES) {
                tracks.remove(t);
            }
        }

        for (int d = 0; d < detections.length; d++) {
            if (!detectionUsed[d]) {
                tracks.add(new Track(nextId++, detections[d]));
            }
        }

        List<Face> faces = new ArrayList<>();

        for (Track track : tracks) {
            if (track.confirmed) {
                faces.add(track.toFace());
            }
        }

        return faces;
    }

    /** Forgets every face, for example when the camera is restarted. */
    public void reset() {
        tracks.clear();
    }

    private static double matchScore(Track track, Rect detection) {

        double iou = intersectionOverUnion(track, detection);

        if (iou >= MIN_IOU) {
            return iou;
        }

        // A fast-moving face can leave no overlap between frames, so also accept
        // a nearby centre. This always scores below any real overlap.
        double dx = track.centreX() - (detection.x + detection.width / 2.0);
        double dy = track.centreY() - (detection.y + detection.height / 2.0);
        double distance = Math.hypot(dx, dy);
        double limit = MAX_CENTRE_DISTANCE * track.width;

        if (distance < limit) {
            return 0.01 * (1.0 - distance / limit);
        }

        return 0;
    }

    private static double intersectionOverUnion(Track track, Rect detection) {

        double left = Math.max(track.x, detection.x);
        double top = Math.max(track.y, detection.y);
        double right = Math.min(track.x + track.width, detection.x + detection.width);
        double bottom = Math.min(track.y + track.height, detection.y + detection.height);

        double overlapWidth = right - left;
        double overlapHeight = bottom - top;

        if (overlapWidth <= 0 || overlapHeight <= 0) {
            return 0;
        }

        double intersection = overlapWidth * overlapHeight;
        double union = track.width * track.height
                + (double) detection.width * detection.height
                - intersection;

        return intersection / union;
    }

    private record Match(int track, int detection, double score) {
    }

    private static final class Track {

        final int id;
        double x;
        double y;
        double width;
        double height;
        int hits = 1;
        int missed;
        boolean confirmed;

        Track(int id, Rect first) {
            this.id = id;
            this.x = first.x;
            this.y = first.y;
            this.width = first.width;
            this.height = first.height;
        }

        void hit(Rect detection) {
            x += SMOOTHING * (detection.x - x);
            y += SMOOTHING * (detection.y - y);
            width += SMOOTHING * (detection.width - width);
            height += SMOOTHING * (detection.height - height);

            missed = 0;
            hits++;

            if (hits >= FRAMES_TO_CONFIRM) {
                confirmed = true;
            }
        }

        double centreX() {
            return x + width / 2.0;
        }

        double centreY() {
            return y + height / 2.0;
        }

        Face toFace() {
            return new Face(id, x, y, width, height);
        }
    }
}
