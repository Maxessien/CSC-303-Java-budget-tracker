package org.example;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class CsvFields {

    String name;
    Boolean isNullable;

    public CsvFields(String fieldName, Boolean nullable) {
        name = fieldName;
        isNullable = nullable;
    }
}

/**
 * CsvParser
 */
public class CsvParser {

    private String filePath;
    private List<CsvFields> validFields;

    CsvParser(String path, List<CsvFields> validFieldsList) {
        filePath = path;
        validFields = validFieldsList;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public void setValidFields(List<CsvFields> validFields) {
        this.validFields = validFields;
    }

    private Boolean validateFields(List<String> fields) {
        if (fields.size() != validFields.size()) return false;
        for (int i = 0; i < fields.size(); i++) {
            int idx = i;
            if (
                !validFields
                    .stream()
                    .anyMatch(
                        val -> val.name.equals(fields.get(idx)) || val.isNullable
                    )
            ) return false;
        }
        return true;
    }

    private String normalizeColVal(String colVal) {
        if (colVal == null) return "";
        String newColVal = colVal.replace("\"\"", "\"");

        if (newColVal.isBlank()) return newColVal;

        if (newColVal.startsWith("\"")) newColVal = newColVal.substring(1, newColVal.length());
        if (newColVal.endsWith("\"")) newColVal = newColVal.substring(0, newColVal.length() - 1);

        return newColVal;
    }

    private String denormalizeColVal(String colVal) {
        if (colVal == null) return "";
        String newColVal = colVal.replace("\"", "\"\"");

        if (newColVal.contains(",") || newColVal.contains("\"\""))
            newColVal = "\"" + newColVal + "\"";

        return newColVal;
    }

    private List<String> parseRow(String rowString){
        List<String> parsedRow = new ArrayList<>();

        String currentParsingVal = "";
        List<String> quotes = new ArrayList<>();

        for (String v: rowString.split("")){
            if (
                !v.equals(",") ||
                (v.equals(",") && quotes.size() != 0)
            )
            currentParsingVal += v;
            else if (v.equals(",") && quotes.size() == 0) {
                parsedRow.add(normalizeColVal(currentParsingVal));
                currentParsingVal = "";
            };

            if (v.equals("\"")) {
                if (quotes.contains("\"")) quotes.clear();
                else quotes.add("\"");
            };
        }

        parsedRow.add(normalizeColVal(currentParsingVal));

        return parsedRow;
    }

    public Boolean initCsvFile(){
        File file = new File(filePath);

        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
            saveToCsv(List.of());
        };

        return true;
    }

    public List<Map<String, String>> load() {
        List<Map<String, String>> list = new ArrayList<>();
        try {
            FileReader reader = new FileReader(filePath);
            List<String> lines = new ArrayList<>(reader.readAllLines());

            if (lines.size() <= 1) {
                reader.close();
                System.out.println("Empty Csv file");
                return list;
            }

            List<String> fields = parseRow(lines.removeFirst());

            if (!validateFields(fields)) {
                System.out.println("validation fails");
                reader.close();
                return list;
            }

            for (String line : lines) {
                Map<String, String> map = new HashMap<String, String>();
                List<String> lineSplit = parseRow(line);

                if (lineSplit.size() != fields.size()) continue;

                for (int j = 0; j < lineSplit.size(); j++) {
                    map.put(fields.get(j), lineSplit.get(j));
                }

                list.add(map);
            }

            reader.close();

            return list;
        } catch (Exception e) {
            e.printStackTrace();
            return list;
        }
    }

    public boolean saveToCsv(List<Map<String, String>> content) {
        try (FileWriter writer = new FileWriter(filePath)) {
            List<String> headers = new ArrayList<>();
            for (CsvFields field : validFields) {
                headers.add(denormalizeColVal(field.name));
            }
            writer.write(String.join(",", headers));
            writer.write(System.lineSeparator());

            for (Map<String, String> map : content) {
                List<String> values = new ArrayList<>();
                for (CsvFields field : validFields) {
                    values.add(denormalizeColVal(map.get(field.name)));
                }
                writer.write(String.join(",", values));
                writer.write(System.lineSeparator());
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
