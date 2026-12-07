package com.finalsignin.backend;

/**
 * Originally backend/MagData.java: parses the text a magnetic card reader types.
 * The layout it expects (kept from the original) is: %FIRST LAST?;xxxxxxUINxx?
 * The UIN is what sits after "?;" plus six characters, minus the last three.
 *
 * Changes from the original: it takes a String instead of char[], it can no longer throw on a
 * short or odd string, and the digit check is fixed (the old test, charAt(i) >= 0 || charAt(i) <= 9,
 * compared a character to 0 and 9 and was always true).
 */
public class MagData {

    private String fName = "";
    private String lName = "";
    private String UIN = "";
    private boolean isValidCard = false;
    private boolean isMultiSwipe = false;
    private final String cardDump;

    public MagData(String rawData) {
        cardDump = rawData == null ? "" : rawData.trim();
        isMultiSwipe = CheckSwipeCount();
        isValidCard = isCardValid();
        if (isValidCard) {
            fName = setFirstName();
            lName = setLastName();
            UIN = setUIN();
            isValidCard = !UIN.isEmpty();
        }
    }

    private boolean CheckSwipeCount() {
        int questionCount = 0;
        int semicolonCount = 0;
        int percentCount = 0;
        for (int i = 0; i < cardDump.length(); i++) {
            char c = cardDump.charAt(i);
            if (c == '?') questionCount++;
            if (c == ';') semicolonCount++;
            if (c == '%') percentCount++;
        }
        // exactly one swipe has two '?', one ';' and one '%'
        return !(questionCount == 2 && semicolonCount == 1 && percentCount == 1);
    }

    private boolean isCardValid() {
        if (cardDump.length() <= 14 || isMultiSwipe) {
            return false;
        }
        if (!cardDump.startsWith("%") || !cardDump.endsWith("?") || !cardDump.contains("?;")) {
            return false;
        }
        int q1 = cardDump.indexOf('?');
        int semi = cardDump.indexOf(';');
        int q2 = cardDump.lastIndexOf('?');
        if (q1 < 2 || semi < q1 || q2 - 1 <= semi + 1) {
            return false;
        }
        // name part has a space, number part does not
        if (!cardDump.substring(0, q1).contains(" ")) {
            return false;
        }
        String digits = cardDump.substring(semi + 1, q2 - 1);
        if (digits.contains(" ")) {
            return false;
        }
        return numericsCheck(digits);
    }

    private boolean numericsCheck(String digits) {
        for (int i = 0; i < digits.length(); i++) {
            if (!Character.isDigit(digits.charAt(i))) {
                return false;
            }
        }
        return !digits.isEmpty();
    }

    private String setFirstName() {
        return cardDump.substring(1, cardDump.indexOf(' '));
    }

    private String setLastName() {
        return cardDump.substring(cardDump.indexOf(' ') + 1, cardDump.indexOf('?'));
    }

    private String setUIN() {
        int start = cardDump.indexOf("?;") + 8;
        if (start >= cardDump.length()) {
            return "";
        }
        String result = cardDump.substring(start);
        if (result.length() <= 3) {
            return "";
        }
        result = result.substring(0, result.length() - 3);
        return numericsCheck(result) ? result : "";
    }

    public String getFName() { return fName; }
    public String getLName() { return lName; }
    public String getUIN() { return UIN; }
    public boolean getIsValid() { return isValidCard; }
    public boolean getIsMultiSwipe() { return isMultiSwipe; }
}
