package com.aifitness.bff.client;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JpegFrameSplitterTest {

    private static byte[] bytes(int... values) {
        byte[] out = new byte[values.length];
        for (int i = 0; i < values.length; i++) {
            out[i] = (byte) values[i];
        }
        return out;
    }

    @Test
    void extractsFrameSpanningTwoChunks() {
        JpegFrameSplitter splitter = new JpegFrameSplitter();
        byte[] header = "--frame\r\nContent-Type: image/jpeg\r\n\r\n".getBytes();

        byte[] part1 = concat(header, bytes(0xFF, 0xD8, 0x01, 0x02));
        byte[] part2 = bytes(0x03, 0xFF, 0xD9, 0x0D, 0x0A);

        assertTrue(splitter.feed(part1).isEmpty());
        List<byte[]> frames = splitter.feed(part2);

        assertEquals(1, frames.size());
        assertArrayEquals(bytes(0xFF, 0xD8, 0x01, 0x02, 0x03, 0xFF, 0xD9), frames.get(0));
    }

    @Test
    void handlesMarkerSplitAcrossChunks() {
        JpegFrameSplitter splitter = new JpegFrameSplitter();
        assertTrue(splitter.feed(bytes(0xFF)).isEmpty());
        assertTrue(splitter.feed(bytes(0xD8, 0x05, 0xFF)).isEmpty());
        List<byte[]> frames = splitter.feed(bytes(0xD9));
        assertEquals(1, frames.size());
        assertArrayEquals(bytes(0xFF, 0xD8, 0x05, 0xFF, 0xD9), frames.get(0));
    }

    private static byte[] concat(byte[] a, byte[] b) {
        byte[] out = Arrays.copyOf(a, a.length + b.length);
        System.arraycopy(b, 0, out, a.length, b.length);
        return out;
    }
}

