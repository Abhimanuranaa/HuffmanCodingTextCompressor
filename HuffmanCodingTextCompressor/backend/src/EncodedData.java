/** Small immutable holder for the result of encoding: packed bytes + padding + a bit preview. */
public class EncodedData {
    private final byte[] bytes;
    private final int padBits;       // unused bits (0-7) in the last byte
    private final long totalBits;    // real number of bits
    private final String preview;    // first part of the bit string, for display

    public EncodedData(byte[] bytes, int padBits, long totalBits, String preview) {
        this.bytes = bytes;
        this.padBits = padBits;
        this.totalBits = totalBits;
        this.preview = preview;
    }
    public byte[] getBytes()   { return bytes; }
    public int getPadBits()    { return padBits; }
    public long getTotalBits() { return totalBits; }
    public String getPreview() { return preview; }
}
