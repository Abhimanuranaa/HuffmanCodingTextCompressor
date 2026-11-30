import java.util.LinkedHashMap;
import java.util.Map;

/** Data class holding the outcome of a decompression. */
public class DecompressionResult {
    private final String text;
    private final long compressedSize, restoredSize;
    private final int totalChars, distinctChars;
    private final long millis;

    public DecompressionResult(String text, long compressedSize, long restoredSize,
                               int totalChars, int distinctChars, long millis) {
        this.text = text;
        this.compressedSize = compressedSize;
        this.restoredSize = restoredSize;
        this.totalChars = totalChars;
        this.distinctChars = distinctChars;
        this.millis = millis;
    }

    public long getCompressedSize() { return compressedSize; }
    public long getRestoredSize()   { return restoredSize; }

    public Map<String, Object> toMap() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("text", text);
        m.put("compressedSize", compressedSize);
        m.put("restoredSize", restoredSize);
        m.put("chars", totalChars);
        m.put("distinctChars", distinctChars);
        m.put("timeMs", millis);
        return m;
    }
}
