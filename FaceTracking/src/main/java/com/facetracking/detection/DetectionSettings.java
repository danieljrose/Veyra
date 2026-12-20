package com.facetracking.detection;

/**
 * Settings the user can change while the camera is running.
 *
 * The UI thread writes these and the camera thread reads them, so the fields
 * are volatile.
 */
public class DetectionSettings {

    public static final int MIN_STRICTNESS = 2;
    public static final int MAX_STRICTNESS = 9;
    public static final int DEFAULT_STRICTNESS = 5;

    private volatile boolean mirrored = true;
    private volatile int strictness = DEFAULT_STRICTNESS;

    public boolean isMirrored() {
        return mirrored;
    }

    public void setMirrored(boolean mirrored) {
        this.mirrored = mirrored;
    }

    /**
     * How many neighbouring detections the classifier needs before it accepts
     * a face. Low values find more faces but also more false alarms; high
     * values are pickier.
     */
    public int getStrictness() {
        return strictness;
    }

    public void setStrictness(int strictness) {
        this.strictness = Math.max(
                MIN_STRICTNESS,
                Math.min(MAX_STRICTNESS, strictness)
        );
    }
}
