package utils;

/** "$1,234.50" ya "-$5.00" jaisa text ko number me badalta hai. */
public final class Money {

    private Money() {
    }

    public static double parse(String text) {
        String digits = text.replaceAll("[^0-9.]", "");
        if (digits.isEmpty()) {
            throw new IllegalArgumentException("Paisa nahi mila text me: '" + text + "'");
        }
        double value = Double.parseDouble(digits);
        return text.contains("-") ? -value : value;
    }
}
