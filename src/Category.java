/** Fixed set of categories so "Food" and "food" can never become two groups. */
public enum Category {
    FOOD, TRANSPORT, RENT, UTILITIES, EDUCATION, HEALTH, ENTERTAINMENT, SALARY, OTHER;

    /** Case-insensitive parse; throws IllegalArgumentException listing valid values. */
    public static Category parse(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Category cannot be empty.");
        }
        try {
            return valueOf(text.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Unknown category '" + text + "'. Valid: " + java.util.Arrays.toString(values()));
        }
    }
}
