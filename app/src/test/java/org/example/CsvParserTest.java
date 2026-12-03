package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CsvParserTest {

    @TempDir
    Path tempDirectory;

    private List<CsvFields> fields() {
        return List.of(
            new CsvFields("Name", false),
            new CsvFields("Note", false)
        );
    }

    @Test
    void savesAndLoadsValuesContainingCommasAndQuotes() {
        CsvParser parser = new CsvParser(
            tempDirectory.resolve("records.csv").toString(),
            fields()
        );
        List<Map<String, String>> records = List.of(
            Map.of("Name", "Ada", "Note", "Lunch, with \"quotes\"")
        );

        assertTrue(parser.saveToCsv(records));
        assertEquals(records, parser.load());
    }

    @Test
    void initializesMissingFileWithHeaderAndLoadsItAsEmpty() throws Exception {
        Path csvPath = tempDirectory.resolve("new-records.csv");
        CsvParser parser = new CsvParser(csvPath.toString(), fields());

        assertTrue(parser.initCsvFile());

        assertTrue(Files.exists(csvPath));
        assertEquals("Name,Note", Files.readAllLines(csvPath).get(0));
        assertTrue(parser.load().isEmpty());
    }

    @Test
    void rejectsInvalidHeadersAndSkipsRowsWithWrongColumnCount() throws Exception {
        Path csvPath = tempDirectory.resolve("invalid.csv");
        CsvParser parser = new CsvParser(csvPath.toString(), fields());
        Files.writeString(csvPath, "Wrong,Header\nAda,Valid\n");

        assertTrue(parser.load().isEmpty());

        Files.writeString(csvPath, "Name,Note\nAda,Valid\nIncomplete\n");
        assertEquals(
            List.of(Map.of("Name", "Ada", "Note", "Valid")),
            parser.load()
        );
    }
}
