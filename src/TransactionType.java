/** Whether money came in or went out. Amounts are always stored as positive numbers. */
public enum TransactionType {
    INCOME, EXPENSE;

    /** Accepts "income", "expense", "i" or "e" in any letter case. */
    public static TransactionType parse(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Type cannot be empty.");
        }
        switch (text.trim().toLowerCase()) {
            case "i":
            case "income":
                return INCOME;
            case "e":
            case "expense":
                return EXPENSE;
            default:
                throw new IllegalArgumentException("Type must be 'income' or 'expense' (or i / e).");
        }
    }
}
