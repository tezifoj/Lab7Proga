package org.example.network;

import java.util.ArrayList;
import java.util.List;

public class NetworkUtils {

    private static final int CHUNK_SIZE = 16384;

    public static List<byte[]> split(byte[] data) {
        List<byte[]> chunks = new ArrayList<>();
        int offset = 0;
        while (offset < data.length) {
            int len = Math.min(CHUNK_SIZE, data.length - offset);
            byte[] chunk = new byte[len];
            System.arraycopy(data, offset, chunk, 0, len);
            chunks.add(chunk);
            offset += len;
        }
        return chunks;
    }

    public static byte[] assemble(List<byte[]> chunks) {
        if (chunks == null || chunks.isEmpty()) return new byte[0];

        int total = chunks.stream().mapToInt(b -> b.length).sum();
        byte[] result = new byte[total];
        int pos = 0;
        for (byte[] chunk : chunks) {
            System.arraycopy(chunk, 0, result, pos, chunk.length);
            pos += chunk.length;
        }
        return result;
    }
}