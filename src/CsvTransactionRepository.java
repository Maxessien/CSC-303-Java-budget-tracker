import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Stores transactions in a CSV file: date,type,category,amount,description
 *
 * Descriptions are quoted when they contain a comma or a quote (RFC 4180 style), so
 * text like: Lunch, with "friends"  survives a save/load round trip.
 * A malformed line makes loadAll() fail with its line number rather than being silently skipped.
 */
public class CsvTransactionRepository implements TransactionRepository {
    private static final String HEADER = "date,type,category,amount,description";
    private static final int FIELD_COUNT = 5;

    private final Path file;

    public CsvTransactionRepository(Path file) {
        this.file = Objects.requireNonNull(file, "File path cannot be null.");
    }

    @Override
    public List<Transaction> loadAll() throws IOException {
        List<Transaction> result = new ArrayList<>();
        if (!Files.exists(file)) {
            return result;
        }
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        boolean firstContentLine = true;
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (i == 0 && line.startsWith("﻿")) {
                line = line.substring(1); // byte-order mark added by some editors/Excel
            }
            if (line.isBlank()) {
                continue;
            }
            if (firstContentLine) {
                firstContentLine = false;
                if (line.trim().equalsIgnoreCase(HEADER)) {
                    continue;
                }
            }
            try {
                result.add(parseLine(line));
            } catch (IllegalArgumentException e) {
                throw new IOException("Line " + (i + 1) + " of " + file + ": " + e.getMessage(), e);
            }
        }
        return result;
    }

    @Override
    public void saveAll(List<Transaction> transactions) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (Transaction t : transactions) {
            lines.add(String.join(",",
                    t.getDate().toString(),
                    t.getType().name(),
                    t.getCategory().name(),
                    t.getAmount().toPlainString(),
                    escape(t.getDescription())));
        }
        // Write to a temp file first, then swap it in, so a crash mid-write cannot corrupt the real file.
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.write(tmp, lines, StandardCharsets.UTF_8);
        try {
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static Transaction parseLine(String line) {
        List<String> f = splitCsvLine(line);
        if (f.size() != FIELD_COUNT) {
            throw new IllegalArgumentException("expected " + FIELD_COUNT + " fields but found " + f.size());
        }
        LocalDate date;
        try {
            date = LocalDate.parse(f.get(0).trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("bad date '" + f.get(0) + "' (expected yyyy-MM-dd)");
        }
        TransactionType type = TransactionType.parse(f.get(1));
        Category category = Category.parse(f.get(2));
        BigDecimal amount;
        try {
            amount = new BigDecimal(f.get(3).trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("bad amount '" + f.get(3) + "'");
        }
        return new Transaction(date, type, category, amount, f.get(4));
    }

    /** Wraps a value in quotes (doubling any inner quotes) only if it needs it. */
    static String escape(String value) {
        if (value.indexOf(',') >= 0 || value.indexOf('"') >= 0) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    /** Splits one CSV line into fields, honouring quoted fields and "" as an escaped quote. */
    static List<String> splitCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else if (c == '"') {
                inQuotes = true;
            } else if (c == ',') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        if (inQuotes) {
            throw new IllegalArgumentException("unterminated quote");
        }
        fields.add(current.toString());
        return fields;
    }
}
