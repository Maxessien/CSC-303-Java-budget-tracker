package org.example;

import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Arrays;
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

    String filePath;
    List<CsvFields> validFields;

    public CsvParser(String path, List<CsvFields> validFieldsList) {
        filePath = path;
        validFields = validFieldsList;
    }

    private Boolean validateFields(List<String> fields) {
        if (fields.size() != validFields.size()) return false;
        for (int i = 0; i < fields.size(); i++) {
            int idx = i;
            if (
                validFields
                    .stream()
                    .anyMatch(
                        val -> val.name == fields.get(idx) || val.isNullable
                    )
            ) return false;
        }
        return true;
    }

    public List<Map<String, String>> load() {
        List<Map<String, String>> list = new ArrayList<>();
        try {
            FileReader reader = new FileReader(filePath);
            List<String> lines = new ArrayList<>(reader.readAllLines());

            if (lines.size() <= 1) {
                reader.close();
                System.out.println("Invalid length");
                return list;
            }

            String[] fields = lines.removeFirst().split(",");

            if (!validateFields(Arrays.asList(fields))) {
                System.out.println("validation fails");
                reader.close();
                return list;
            }

            for (String line : lines) {
                System.out.println(line);
                Map<String, String> map = new HashMap<String, String>();
                String[] lineSplit = line.split(",");

                for (int j = 0; j < lineSplit.length; j++) {
                    map.put(fields[j], lineSplit[j]);
                }

                list.add(map);
            }

            reader.close();

            return list;
        } catch (Exception e) {
            e.printStackTrace();
            // throw e;
            return list;
        }
    }

    public boolean saveToCsv(List<Map<String, String>> content) {
        try {
            FileWriter writer = new FileWriter(filePath);
            String tableHeader = "";

            for (int i = 0; i < validFields.size(); i++) tableHeader +=
                (i != 0 ? ",\"" : "\"") + validFields.get(i).name + "\"";

            writer.write(tableHeader);
            writer.append("\n");

            for (Map<String, String> map : content) {
                String mapString = "";
                for (int i = 0; i < validFields.size(); i++) {
                    String mapVal = map.get(validFields.get(i).name);
                    mapString +=
                        (i != 0 ? ",\"" : "\"") + (mapVal != null ? mapVal : "") + "\"";
                }
                writer.write(mapString);
                writer.append("\n");
            }

            try {
                writer.flush();
            } catch (Exception e) {
                return false;
            }finally{
                writer.close();
            }
            
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
