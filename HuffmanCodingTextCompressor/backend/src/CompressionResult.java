import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Base64;

/**
 * Plain data class (a "model"): everything the website needs to show after a compression.
 * Fields are private and exposed through getters (encapsulation).
 */
public class CompressionResult {
    private final String fileName;
    private final int totalChars, distinctChars;
    private final long originalSize, compressedSize, headerSize, totalBits;
    private final String bitsPreview, uniqueSorted, uniqueInOrder, treeJson;
    private final int[] nodeStats;
    private final String[][] table;       // 2-D array: rows = characters, columns = details
    private final byte[] fileBytes;
    private final long millis;

    public CompressionResult(String fileName, int totalChars, int distinctChars, long originalSize,
                             long compressedSize, long headerSize, long totalBits, String bitsPreview,
                             String uniqueSorted, String uniqueInOrder, String treeJson, int[] nodeStats,
                             String[][] table, byte[] fileBytes, long millis) {
        this.fileName = fileName;
        this.totalChars = totalChars;
        this.distinctChars = distinctChars;
        this.originalSize = originalSize;
        this.compressedSize = compressedSize;
        this.headerSize = headerSize;
        this.totalBits = totalBits;
        this.bitsPreview = bitsPreview;
        this.uniqueSorted = uniqueSorted;
        this.uniqueInOrder = uniqueInOrder;
        this.treeJson = treeJson;
        this.nodeStats = nodeStats;
        this.table = table;
        this.fileBytes = fileBytes;
        this.millis = millis;
    }

    public String getFileName()      { return fileName; }
    public long getOriginalSize()    { return originalSize; }
    public long getCompressedSize()  { return compressedSize; }
    public int getDistinctChars()    { return distinctChars; }
    public byte[] getFileBytes()     { return fileBytes; }
    public long getSavedBytes()      { return originalSize - compressedSize; }

    /** Percentage saved. Negative means the compressed file is BIGGER (happens for tiny texts: header cost). */
    public double getPercentSaved() {
        return originalSize == 0 ? 0.0 : (originalSize - compressedSize) * 100.0 / originalSize;
    }

    /** LinkedHashMap keeps keys in the order we insert them -> neat JSON. */
    public Map<String, Object> toMap(boolean includeFile) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("fileName", fileName);
        m.put("originalChars", totalChars);
        m.put("distinctChars", distinctChars);
        m.put("originalSize", originalSize);
        m.put("compressedSize", compressedSize);
        m.put("headerSize", headerSize);
        m.put("payloadSize", compressedSize - headerSize);
        m.put("savedBytes", getSavedBytes());
        m.put("percentSaved", Math.round(getPercentSaved() * 100.0) / 100.0);
        m.put("totalBits", totalBits);
        m.put("avgBitsPerChar", totalChars == 0 ? 0 : Math.round(totalBits * 100.0 / totalChars) / 100.0);
        m.put("bitsPreview", bitsPreview);
        m.put("bitsTruncated", totalBits > bitsPreview.length());
        m.put("uniqueSorted", uniqueSorted);
        m.put("uniqueInOrder", uniqueInOrder);
        m.put("leafNodes", nodeStats[0]);
        m.put("internalNodes", nodeStats[1]);
        m.put("treeHeight", nodeStats[2]);
        m.put("table", table);
        m.put("tree", new JsonUtil.Raw(treeJson));
        m.put("timeMs", millis);
        if (includeFile) m.put("fileBase64", Base64.getEncoder().encodeToString(fileBytes));
        return m;
    }
}
