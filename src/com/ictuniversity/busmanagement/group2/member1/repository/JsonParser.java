package com.ictuniversity.busmanagement.group2.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Minimal recursive-descent JSON parser for repository persistence. */
class JsonParser {
    private final String text;
    private int position;

    JsonParser(String text) { this.text = text; }

    Object parse() {
        skipWhitespace();
        Object value = parseValue();
        skipWhitespace();
        if (position != text.length()) throw new IllegalArgumentException("Unexpected JSON content at position " + position);
        return value;
    }

    private Object parseValue() {
        skipWhitespace();
        if (position >= text.length()) throw new IllegalArgumentException("Unexpected end of JSON");
        char c = text.charAt(position);
        if (c == '{') return parseObject();
        if (c == '[') return parseArray();
        if (c == '"') return parseString();
        if (text.startsWith("true", position)) { position += 4; return Boolean.TRUE; }
        if (text.startsWith("false", position)) { position += 5; return Boolean.FALSE; }
        if (text.startsWith("null", position)) { position += 4; return null; }
        if (c == '-' || Character.isDigit(c)) return parseNumber();
        throw new IllegalArgumentException("Invalid JSON at position " + position);
    }

    private Map<String, Object> parseObject() {
        Map<String, Object> map = new LinkedHashMap<>();
        position++;
        skipWhitespace();
        if (consume('}')) return map;
        while (true) {
            skipWhitespace();
            if (position >= text.length() || text.charAt(position) != '"')
                throw new IllegalArgumentException("Expected object key at position " + position);
            String key = parseString();
            skipWhitespace();
            expect(':');
            Object value = parseValue();
            map.put(key, value);
            skipWhitespace();
            if (consume('}')) return map;
            expect(',');
        }
    }

    private List<Object> parseArray() {
        List<Object> list = new ArrayList<>();
        position++;
        skipWhitespace();
        if (consume(']')) return list;
        while (true) {
            list.add(parseValue());
            skipWhitespace();
            if (consume(']')) return list;
            expect(',');
        }
    }

    private String parseString() {
        position++;
        StringBuilder value = new StringBuilder();
        while (position < text.length()) {
            char c = text.charAt(position++);
            if (c == '"') return value.toString();
            if (c == '\\') {
                if (position >= text.length()) throw new IllegalArgumentException("Invalid JSON escape");
                char escaped = text.charAt(position++);
                switch (escaped) {
                    case '"': value.append('"'); break;
                    case '\\': value.append('\\'); break;
                    case '/': value.append('/'); break;
                    case 'b': value.append('\b'); break;
                    case 'f': value.append('\f'); break;
                    case 'n': value.append('\n'); break;
                    case 'r': value.append('\r'); break;
                    case 't': value.append('\t'); break;
                    case 'u':
                        if (position + 4 > text.length()) throw new IllegalArgumentException("Invalid Unicode escape");
                        value.append((char) Integer.parseInt(text.substring(position, position + 4), 16));
                        position += 4;
                        break;
                    default: throw new IllegalArgumentException("Invalid JSON escape: \\" + escaped);
                }
            } else {
                value.append(c);
            }
        }
        throw new IllegalArgumentException("Unterminated JSON string");
    }

    private Number parseNumber() {
        int start = position;
        if (text.charAt(position) == '-') position++;
        while (position < text.length() && Character.isDigit(text.charAt(position))) position++;
        if (position < text.length() && text.charAt(position) == '.') {
            position++;
            while (position < text.length() && Character.isDigit(text.charAt(position))) position++;
        }
        if (position < text.length() && (text.charAt(position) == 'e' || text.charAt(position) == 'E')) {
            position++;
            if (position < text.length() && (text.charAt(position) == '+' || text.charAt(position) == '-')) position++;
            while (position < text.length() && Character.isDigit(text.charAt(position))) position++;
        }
        String number = text.substring(start, position);
        try {
            return number.contains(".") || number.toLowerCase().contains("e")
                    ? Double.valueOf(number) : Long.valueOf(number);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Invalid JSON number", exception);
        }
    }

    private void skipWhitespace() {
        while (position < text.length()) {
            char c = text.charAt(position);
            if (c == ' ' || c == '\n' || c == '\r' || c == '\t') position++;
            else break;
        }
    }

    private boolean consume(char expected) {
        if (position < text.length() && text.charAt(position) == expected) {
            position++;
            return true;
        }
        return false;
    }

    private void expect(char expected) {
        if (!consume(expected)) throw new IllegalArgumentException("Expected '" + expected
                + "' at position " + position);
    }
}
