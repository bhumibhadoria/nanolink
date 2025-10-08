package url.shortener.util;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class HashUtil {
    public static long sha256ToLong(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            ByteBuffer buf = ByteBuffer.wrap(digest);
            long val = buf.getLong(); // take first 8 bytes as a long
            return Math.abs(val);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
