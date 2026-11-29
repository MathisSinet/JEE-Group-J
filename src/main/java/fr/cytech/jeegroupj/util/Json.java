package fr.cytech.jeegroupj.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Small JSON reader/writer for the assistant endpoints; avoids runtime library dependencies. */
public final class Json {
    private Json() {}

    public static Object parse(String text) {
        Parser parser = new Parser(text);
        Object value = parser.value();
        parser.whitespace();
        if (!parser.atEnd()) throw new IllegalArgumentException("Trailing JSON content");
        return value;
    }

    public static String stringify(Object value) {
        if (value == null) return "null";
        if (value instanceof String s) return quote(s);
        if (value instanceof Number || value instanceof Boolean) return value.toString();
        if (value instanceof Map<?, ?> map) {
            StringBuilder out = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                if (!first) out.append(',');
                first = false;
                out.append(quote(String.valueOf(entry.getKey()))).append(':').append(stringify(entry.getValue()));
            }
            return out.append('}').toString();
        }
        if (value instanceof Iterable<?> values) {
            StringBuilder out = new StringBuilder("[");
            boolean first = true;
            for (Object item : values) {
                if (!first) out.append(',');
                first = false;
                out.append(stringify(item));
            }
            return out.append(']').toString();
        }
        throw new IllegalArgumentException("Unsupported JSON value");
    }

    private static String quote(String value) {
        StringBuilder out = new StringBuilder("\"");
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\b' -> out.append("\\b");
                case '\f' -> out.append("\\f");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> { if (c < 0x20) out.append(String.format("\\u%04x", (int) c)); else out.append(c); }
            }
        }
        return out.append('"').toString();
    }

    private static final class Parser {
        private final String text;
        private int index;
        private Parser(String text) { this.text = text == null ? "" : text; }
        private boolean atEnd() { return index >= text.length(); }
        private void whitespace() { while (!atEnd() && Character.isWhitespace(text.charAt(index))) index++; }
        private char take() { if (atEnd()) throw new IllegalArgumentException("Unexpected end of JSON"); return text.charAt(index++); }

        private Object value() {
            whitespace();
            if (atEnd()) throw new IllegalArgumentException("Empty JSON");
            return switch (text.charAt(index)) {
                case '{' -> object();
                case '[' -> array();
                case '"' -> string();
                case 't' -> literal("true", Boolean.TRUE);
                case 'f' -> literal("false", Boolean.FALSE);
                case 'n' -> literal("null", null);
                default -> number();
            };
        }

        private Map<String, Object> object() {
            take(); whitespace();
            Map<String, Object> map = new LinkedHashMap<>();
            if (!atEnd() && text.charAt(index) == '}') { take(); return map; }
            while (true) {
                whitespace();
                if (take() != '"') throw new IllegalArgumentException("Expected JSON object key");
                index--;
                String key = string(); whitespace();
                if (take() != ':') throw new IllegalArgumentException("Expected colon");
                map.put(key, value()); whitespace();
                char separator = take();
                if (separator == '}') return map;
                if (separator != ',') throw new IllegalArgumentException("Expected comma");
            }
        }

        private List<Object> array() {
            take(); whitespace();
            List<Object> list = new ArrayList<>();
            if (!atEnd() && text.charAt(index) == ']') { take(); return list; }
            while (true) {
                list.add(value()); whitespace();
                char separator = take();
                if (separator == ']') return list;
                if (separator != ',') throw new IllegalArgumentException("Expected comma");
            }
        }

        private String string() {
            if (take() != '"') throw new IllegalArgumentException("Expected string");
            StringBuilder out = new StringBuilder();
            while (true) {
                char c = take();
                if (c == '"') return out.toString();
                if (c != '\\') { if (c < 0x20) throw new IllegalArgumentException("Invalid string"); out.append(c); continue; }
                char escaped = take();
                switch (escaped) {
                    case '"', '\\', '/' -> out.append(escaped);
                    case 'b' -> out.append('\b');
                    case 'f' -> out.append('\f');
                    case 'n' -> out.append('\n');
                    case 'r' -> out.append('\r');
                    case 't' -> out.append('\t');
                    case 'u' -> {
                        if (index + 4 > text.length()) throw new IllegalArgumentException("Invalid unicode escape");
                        try { out.append((char) Integer.parseInt(text.substring(index, index + 4), 16)); }
                        catch (NumberFormatException e) { throw new IllegalArgumentException("Invalid unicode escape", e); }
                        index += 4;
                    }
                    default -> throw new IllegalArgumentException("Invalid escape");
                }
            }
        }

        private Object literal(String literal, Object value) {
            if (!text.startsWith(literal, index)) throw new IllegalArgumentException("Invalid JSON token");
            index += literal.length(); return value;
        }

        private Number number() {
            int start = index;
            while (!atEnd() && "-+0123456789.eE".indexOf(text.charAt(index)) >= 0) index++;
            if (start == index) throw new IllegalArgumentException("Invalid JSON value");
            try { return Double.valueOf(text.substring(start, index)); }
            catch (NumberFormatException e) { throw new IllegalArgumentException("Invalid JSON number", e); }
        }
    }
}
