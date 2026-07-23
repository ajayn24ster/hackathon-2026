package com.ai.document_summary_generator;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class SensitiveDataMasker {

    private static final Map<Pattern, String> PATTERNS = new LinkedHashMap<>();

    static {

        // Email
        PATTERNS.put(
                Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}"),
                "[EMAIL]"
        );

        // Indian phone number (+91 9876543210, 9876543210)
        PATTERNS.put(
                Pattern.compile("(\\+91[- ]?)?[6-9]\\d{9}"),
                "[PHONE]"
        );

        // LinkedIn URL
        PATTERNS.put(
                Pattern.compile("https?://(www\\.)?linkedin\\.com/[^\\s]+",
                        Pattern.CASE_INSENSITIVE),
                "[LINKEDIN]"
        );

        // GitHub URL
        PATTERNS.put(
                Pattern.compile("https?://(www\\.)?github\\.com/[^\\s]+",
                        Pattern.CASE_INSENSITIVE),
                "[GITHUB]"
        );

        // URL (optional - catches other websites)
        PATTERNS.put(
                Pattern.compile("https?://\\S+"),
                "[URL]"
        );

        // Aadhaar (12 digits with optional spaces)
        PATTERNS.put(
                Pattern.compile("\\b\\d{4}\\s?\\d{4}\\s?\\d{4}\\b"),
                "[AADHAAR]"
        );

        // PAN
        PATTERNS.put(
                Pattern.compile("\\b[A-Z]{5}[0-9]{4}[A-Z]\\b"),
                "[PAN]"
        );

        // Passport (India)
        PATTERNS.put(
                Pattern.compile("\\b[A-PR-WYa-pr-wy][0-9]{7}\\b"),
                "[PASSPORT]"
        );

        // Credit Card
        PATTERNS.put(
                Pattern.compile("\\b(?:\\d[ -]*?){13,19}\\b"),
                "[CARD]"
        );

        // Bank Account (9-18 digits)
        PATTERNS.put(
                Pattern.compile("\\b\\d{9,18}\\b"),
                "[ACCOUNT]"
        );

        // IFSC
        PATTERNS.put(
                Pattern.compile("\\b[A-Z]{4}0[A-Z0-9]{6}\\b"),
                "[IFSC]"
        );

        // Date formats
        PATTERNS.put(
                Pattern.compile("\\b\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4}\\b"),
                "[DATE]"
        );

        PATTERNS.put(
                Pattern.compile("\\b\\d{1,2}\\s+(Jan|January|Feb|February|Mar|March|Apr|April|May|Jun|June|Jul|July|Aug|August|Sep|September|Oct|October|Nov|November|Dec|December)\\s+\\d{2,4}\\b",
                        Pattern.CASE_INSENSITIVE),
                "[DATE]"
        );

        // PIN Code
        PATTERNS.put(
                Pattern.compile("\\b\\d{6}\\b"),
                "[PINCODE]"
        );
    }

    private SensitiveDataMasker() {
    }

    public static String mask(String text) {

        if (text == null || text.isBlank()) {
            return text;
        }

        String result = text;

        for (Map.Entry<Pattern, String> entry : PATTERNS.entrySet()) {
            result = entry.getKey()
                    .matcher(result)
                    .replaceAll(entry.getValue());
        }

        return result;
    }
}