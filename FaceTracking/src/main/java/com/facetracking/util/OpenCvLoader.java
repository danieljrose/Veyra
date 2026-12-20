
package com.facetracking.util;

import nu.pattern.OpenCV;

public final class OpenCvLoader {

    private static boolean loaded;

    private OpenCvLoader() {
    }

    /** Loads OpenCV's native library once; later calls do nothing. */
    public static synchronized void load() {

        if (loaded) {
            return;
        }

        OpenCV.loadLocally();
        loaded = true;

        System.out.println("OpenCV loaded successfully!");
    }
}
