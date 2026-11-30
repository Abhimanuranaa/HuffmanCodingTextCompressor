import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Quick self-test (run: java -cp backend/out HuffmanSelfTest). Not used by the website. */
public class HuffmanSelfTest {
    public static void main(String[] args) throws Exception {
        String[] samples = {
            "a", "aaaaaaaaaa", "ab", "hello world", "abracadabra",
            "Unicode: नमस्ते 你好 😀😀 café", "line1\r\nline2\n\ttab", "   ",
            "The quick brown fox jumps over the lazy dog. ".repeat(200)
        };
        int pass = 0;
        for (String s : samples) {
            CompressionResult c = new TextCompressor().compress(s, "t.txt");
            DecompressionResult d = new TextDecompressor().decompress(c.getFileBytes());
            String back = (String) d.toMap().get("text");
            boolean ok = back.equals(s);
            if (ok) pass++;
            System.out.printf("%-6s orig=%5d comp=%5d saved=%7.2f%%%n", ok ? "PASS" : "FAIL",
                    c.getOriginalSize(), c.getCompressedSize(), c.getPercentSaved());
        }
        Random rnd = new Random(1);
        for (int i = 0; i < 300; i++) {
            StringBuilder sb = new StringBuilder();
            int len = 1 + rnd.nextInt(500), alpha = 1 + rnd.nextInt(60);
            for (int j = 0; j < len; j++) sb.appendCodePoint(0x20 + rnd.nextInt(alpha) * (i % 3 == 0 ? 97 : 1));
            String s = sb.toString();
            String back = (String) new TextDecompressor()
                    .decompress(new TextCompressor().compress(s).getFileBytes()).toMap().get("text");
            if (!back.equals(s)) throw new AssertionError("random round-trip failed");
        }
        // errors
        try { new TextCompressor().compress(""); throw new AssertionError(); }
        catch (exceptions.InvalidTextException e) { System.out.println("PASS empty rejected: " + e.getMessage()); }
        try { new TextDecompressor().decompress("not a file at all".getBytes()); throw new AssertionError(); }
        catch (exceptions.CompressionException e) { System.out.println("PASS bad file rejected: " + e.getMessage()); }
        byte[] good = new TextCompressor().compress("hello world hello").getFileBytes();
        byte[] cut = java.util.Arrays.copyOf(good, good.length - 3);
        try { new TextDecompressor().decompress(cut); System.out.println("note: truncated decoded"); }
        catch (exceptions.CompressionException e) { System.out.println("PASS truncated rejected: " + e.getMessage()); }
        // concurrency on history
        List<Thread> ts = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            Thread t = new Thread(new CompressionTask("thread test text " + i, "f" + i + ".txt"));
            ts.add(t); t.start();
        }
        for (Thread t : ts) t.join();
        System.out.println((CompressionHistory.getInstance().size() == 20 ? "PASS" : "FAIL")
                + " concurrent history size = " + CompressionHistory.getInstance().size());
        System.out.println(pass + "/" + samples.length + " round-trips passed");
    }
}
