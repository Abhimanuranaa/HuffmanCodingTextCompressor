import exceptions.CompressionException;
import exceptions.InvalidTextException;

/**
 * A job that runs on a BACKGROUND THREAD (implements Runnable).
 *
 * Thread life cycle:  NEW -> (start) RUNNABLE -> (sleep) TIMED_WAITING -> RUNNABLE -> TERMINATED
 * The thread is created in Main.runInWorker(): new Thread(task).start() calls run() on a new thread.
 */
public class CompressionTask implements Runnable {

    public enum Mode { COMPRESS, DECOMPRESS }

    private final Mode mode;
    private final String fileName;
    private final String text;           // used for COMPRESS
    private final byte[] fileData;       // used for DECOMPRESS

    private volatile String status = "QUEUED";   // volatile: other threads always see the latest value
    private CompressionResult compressionResult;
    private DecompressionResult decompressionResult;
    private Exception error;

    // Constructor OVERLOADING: one for compressing text, one for decompressing bytes
    public CompressionTask(String text, String fileName) {
        this.mode = Mode.COMPRESS;
        this.text = text;
        this.fileData = null;
        this.fileName = fileName;
    }

    public CompressionTask(byte[] fileData, String fileName) {
        this.mode = Mode.DECOMPRESS;
        this.text = null;
        this.fileData = fileData;
        this.fileName = fileName;
    }

    @Override
    public void run() {
        CompressionHistory history = CompressionHistory.getInstance();
        long id = history.nextId();
        String op = mode.name();
        status = "RUNNING";
        try {
            Thread.sleep(20);   // short pause: lets the thread enter TIMED_WAITING (shows the life cycle)

            if (mode == Mode.COMPRESS) {
                Compressor compressor = new TextCompressor();          // interface reference = polymorphism
                compressionResult = compressor.compress(text, fileName);
                history.addRecord(new CompressionRecord(id, op, fileName,
                        compressionResult.getOriginalSize(), compressionResult.getCompressedSize(),
                        compressionResult.getPercentSaved(), "COMPLETED"));
            } else {
                decompressionResult = new TextDecompressor().decompress(fileData);
                long restored = decompressionResult.getRestoredSize();
                long packed = decompressionResult.getCompressedSize();
                double percent = restored == 0 ? 0 : (restored - packed) * 100.0 / restored;
                history.addRecord(new CompressionRecord(id, op, fileName, restored, packed, percent, "COMPLETED"));
            }
            status = "COMPLETED";
        } catch (InterruptedException e) {
            // interrupt() was called by Main because the job took too long
            status = "CANCELLED";
            error = new CompressionException("The operation was cancelled (timeout).");
            Thread.currentThread().interrupt();
        } catch (InvalidTextException | CompressionException e) {     // MULTI-CATCH
            status = "FAILED";
            error = e;
            history.addRecord(new CompressionRecord(id, op, fileName, "FAILED"));
        } finally {
            // finally ALWAYS runs: good place for clean-up / logging
            System.out.println("[" + Thread.currentThread().getName() + "] " + op + " " + fileName + " -> " + status);
        }
    }

    public String getStatus()                       { return status; }
    public Exception getError()                     { return error; }
    public CompressionResult getCompressionResult() { return compressionResult; }
    public DecompressionResult getDecompressionResult() { return decompressionResult; }
}
