import java.util.List;
import java.util.Map;

/** Tiny JSON writer (no external libraries needed). All members are static. */
public final class JsonUtil {

    private JsonUtil() { }

    /** Static nested class: marks a String that is ALREADY valid JSON (e.g. the tree), so it is not quoted again. */
    public static final class Raw {
        final String json;
        public Raw(String json) { this.json = json; }
    }

    public static String quote(String s) {
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"':  sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n");  break;
                case '\r': sb.append("\\r");  break;
                case '\t': sb.append("\\t");  break;
                default:
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
            }
        }
        return sb.append('"').toString();
    }

    /** Converts Map / List / array / String / Number / Boolean / Raw into JSON text. */
    public static String toJson(Object value) {
        if (value == null) return "null";
        if (value instanceof Raw) return ((Raw) value).json;
        if (value instanceof String) return quote((String) value);
        if (value instanceof Double && (((Double) value).isNaN() || ((Double) value).isInfinite())) return "0";
        if (value instanceof Number || value instanceof Boolean) return value.toString();
        StringBuilder sb = new StringBuilder();
        if (value instanceof Map) {
            sb.append('{');
            boolean first = true;
            for (Map.Entry<?, ?> e : ((Map<?, ?>) value).entrySet()) {
                if (!first) sb.append(',');
                first = false;
                sb.append(quote(String.valueOf(e.getKey()))).append(':').append(toJson(e.getValue()));
            }
            return sb.append('}').toString();
        }
        sb.append('[');
        boolean first = true;
        Iterable<?> items;
        if (value instanceof Object[]) items = java.util.Arrays.asList((Object[]) value);
        else if (value instanceof List) items = (List<?>) value;
        else return quote(value.toString());
        for (Object item : items) {
            if (!first) sb.append(',');
            first = false;
            sb.append(toJson(item));
        }
        return sb.append(']').toString();
    }
}
