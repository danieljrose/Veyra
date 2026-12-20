package com.facetracking.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * OpenCV loads files by path, but files inside a jar have no path. This copies
 * a classpath resource to a temporary file that OpenCV can open.
 */
public final class ResourceExtractor {

    private ResourceExtractor() {
    }

    public static String extractToTempFile(
            String resourcePath,
            String prefix,
            String suffix
    ) throws IOException {

        try (InputStream input =
                     ResourceExtractor.class.getResourceAsStream(resourcePath)) {

            if (input == null) {
                throw new IOException(
                        "Resource was not found: " + resourcePath
                );
            }

            Path temporaryFile = Files.createTempFile(prefix, suffix);

            Files.copy(input, temporaryFile, StandardCopyOption.REPLACE_EXISTING);

            temporaryFile.toFile().deleteOnExit();

            return temporaryFile.toAbsolutePath().toString();
        }
    }
}
