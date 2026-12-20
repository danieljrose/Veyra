package com.facetracking.model;

/**
 * A tracked face: a stable id plus its (smoothed) bounding box in frame pixels.
 *
 * Coordinates are doubles because the tracker averages positions over several
 * frames; they are rounded only when something is actually drawn.
 */
public record Face(int id, double x, double y, double width, double height) {

    public double centreX() {
        return x + width / 2.0;
    }

    public double centreY() {
        return y + height / 2.0;
    }

    public int left() {
        return (int) Math.round(x);
    }

    public int top() {
        return (int) Math.round(y);
    }

    public int right() {
        return (int) Math.round(x + width);
    }

    public int bottom() {
        return (int) Math.round(y + height);
    }
}
