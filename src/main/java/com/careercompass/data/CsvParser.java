package com.careercompass.data;

import java.util.ArrayList;
import java.util.List;

/**
 * Utility for parsing standard RFC 4180 CSV lines with quoted fields and escaped quotes.
 */
public class CsvParser {

    /**
     * Parses a single CSV line into its token columns.
     * Handles quoted values containing commas and escaped quotes.
     */
    public static List<String> parseLine(String line) {
        List<String> tokens = new ArrayList<>();
        if (line == null) {
            return tokens;
        }

        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;
        int length = line.length();

        for (int i = 0; i < length; i++) {
            char c = line.charAt(i);

            if (c == '"') {
                // Check for double escaped quote ("")
                if (inQuotes && i + 1 < length && line.charAt(i + 1) == '"') {
                    sb.append('"');
                    i++; // skip next quote
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                tokens.add(sb.toString().trim());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        tokens.add(sb.toString().trim());
        return tokens;
    }
}
