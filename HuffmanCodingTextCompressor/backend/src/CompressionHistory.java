import java.util.*;

/**
 * SHARED DATA: many worker threads add records at the same time, and the website reads them.
 * Without protection two threads could corrupt the ArrayList (RACE CONDITION).
 * Every method that touches 'records' is therefore 'synchronized' (a CRITICAL SECTION):
 * only one thread at a time can run inside it.
 *
 * Singleton pattern: one shared instance created with a static field + static getInstance().
 */
public class CompressionHistory {

    private static final CompressionHistory INSTANCE = new CompressionHistory();
    public static CompressionHistory getInstance() { return INSTANCE; }

    private final List<CompressionRecord> records = new ArrayList<>();   // ArrayList for history
    private final StringBuffer activityLog = new StringBuffer();         // StringBuffer = thread-safe text buffer
    private final Object idLock = new Object();
    private long nextId = 1;

    private CompressionHistory() { }

    /** synchronized BLOCK on a private lock object: gives out unique ids safely. */
    public long nextId() {
        synchronized (idLock) {
            return nextId++;
        }
    }

    /** synchronized METHOD: locks the whole object while it runs. */
    public synchronized void addRecord(CompressionRecord record) {
        records.add(record);
        activityLog.append(record.getOperation()).append(' ').append(record.getStatus()).append('\n');
    }

    /** Returns a COPY (snapshot), newest first, so callers can loop without holding the lock. */
    public synchronized List<CompressionRecord> snapshotNewestFirst() {
        List<CompressionRecord> copy = new ArrayList<>(records);
        List<CompressionRecord> result = new LinkedList<>();             // LinkedList used as output list
        ListIterator<CompressionRecord> it = copy.listIterator(copy.size());   // ListIterator goes BACKWARDS
        while (it.hasPrevious()) {
            result.add(it.previous());
        }
        return result;
    }

    public synchronized void clear() {
        records.clear();
        activityLog.setLength(0);
    }

    public synchronized int size() { return records.size(); }

    /** Dashboard numbers. LinkedHashMap keeps the order we insert. */
    public synchronized Map<String, Object> getStats() {
        long files = 0, decompressed = 0, original = 0, compressed = 0, failed = 0;
        double bestPercent = 0, sumPercent = 0;
        for (CompressionRecord r : records) {
            if (!"COMPLETED".equals(r.getStatus())) { failed++; continue; }
            if ("COMPRESS".equals(r.getOperation())) {
                files++;
                original += r.getOriginalSize();
                compressed += r.getCompressedSize();
                sumPercent += r.getPercentSaved();
                bestPercent = Math.max(bestPercent, r.getPercentSaved());
            } else {
                decompressed++;
            }
        }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("filesProcessed", files);
        m.put("decompressions", decompressed);
        m.put("failedOperations", failed);
        m.put("totalOriginal", original);
        m.put("totalCompressed", compressed);
        m.put("totalSaved", original - compressed);
        m.put("averagePercent", files == 0 ? 0 : Math.round(sumPercent / files * 100.0) / 100.0);
        m.put("bestPercent", Math.round(bestPercent * 100.0) / 100.0);
        return m;
    }
}
