import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/** One row of the history table. An object = one finished operation. */
public class CompressionRecord {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm:ss");

    private final long id;
    private final String operation;      // COMPRESS or DECOMPRESS
    private final String fileName;
    private final long originalSize;
    private final long compressedSize;
    private final double percentSaved;
    private final String status;         // COMPLETED / FAILED
    private final String timestamp;

    public CompressionRecord(long id, String operation, String fileName, long originalSize,
                             long compressedSize, double percentSaved, String status) {
        this.id = id;
        this.operation = operation;
        this.fileName = fileName;
        this.originalSize = originalSize;
        this.compressedSize = compressedSize;
        this.percentSaved = percentSaved;
        this.status = status;
        this.timestamp = LocalDateTime.now().format(FORMAT);
    }

    // Constructor OVERLOADING + this(...) chaining: shorter version used for failed operations
    public CompressionRecord(long id, String operation, String fileName, String status) {
        this(id, operation, fileName, 0, 0, 0.0, status);
    }

    public long getId()              { return id; }
    public String getOperation()     { return operation; }
    public long getOriginalSize()    { return originalSize; }
    public long getCompressedSize()  { return compressedSize; }
    public double getPercentSaved()  { return percentSaved; }
    public String getStatus()        { return status; }

    public Map<String, Object> toMap() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id);
        m.put("operation", operation);
        m.put("fileName", fileName);
        m.put("originalSize", originalSize);
        m.put("compressedSize", compressedSize);
        m.put("percentSaved", Math.round(percentSaved * 100.0) / 100.0);
        m.put("status", status);
        m.put("timestamp", timestamp);
        return m;
    }
}
