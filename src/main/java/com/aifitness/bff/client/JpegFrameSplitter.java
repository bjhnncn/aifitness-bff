package com.aifitness.bff.client;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Stateful splitter that extracts complete JPEG images (SOI {@code FF D8} to
 * EOI {@code FF D9}) from an MJPEG byte stream. Handles frames that span
 * several chunks. Not thread-safe: use one instance per stream.
 */
public class JpegFrameSplitter {

    private final ByteArrayOutputStream current = new ByteArrayOutputStream();
    private boolean inFrame = false;
    private int previous = -1;

    public List<byte[]> feed(byte[] chunk) {
        List<byte[]> frames = new ArrayList<>();
        for (byte b : chunk) {
            int value = b & 0xFF;
            if (!inFrame) {
                if (previous == 0xFF && value == 0xD8) {
                    inFrame = true;
                    current.reset();
                    current.write(0xFF);
                    current.write(0xD8);
                }
            } else {
                current.write(value);
                if (previous == 0xFF && value == 0xD9) {
                    frames.add(current.toByteArray());
                    current.reset();
                    inFrame = false;
                    previous = -1;
                    continue;
                }
            }
            previous = value;
        }
        return frames;
    }
}

