/**
 * Small console demo (printed when the server starts) for viva questions about Strings.
 */
public class StringDemo {
    public static void run() {
        // String pool: identical literals share ONE object
        String a = "huffman";
        String b = "huffman";
        String c = new String("huffman");           // forces a new object on the heap
        System.out.println("[StringDemo] a == b            : " + (a == b));            // true  (same pool object)
        System.out.println("[StringDemo] a == c            : " + (a == c));            // false (different object)
        System.out.println("[StringDemo] a.equals(c)       : " + a.equals(c));         // true  (same content)
        System.out.println("[StringDemo] c.intern() == a   : " + (c.intern() == a));   // true  (pool again)

        // Immutability: toUpperCase() returns a NEW String, 'a' is unchanged
        String upper = a.toUpperCase();
        System.out.println("[StringDemo] a = " + a + ", upper = " + upper);

        // StringBuilder (fast, not thread-safe) vs StringBuffer (synchronized, thread-safe)
        StringBuilder sb = new StringBuilder("code");
        sb.append("0").append("1");
        StringBuffer sf = new StringBuffer("code");
        sf.append("1").append("0");
        System.out.println("[StringDemo] StringBuilder = " + sb + ", StringBuffer = " + sf);
    }
}
