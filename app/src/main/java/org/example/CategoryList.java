package org.example;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

class CategoryList {

    private static final String FILE_NAME = "categories.csv";
    private final CsvParser parser;
    private List<Category> categories;

    CategoryList(Path dataDirectory) {
        parser = new CsvParser(
            dataDirectory.resolve(FILE_NAME).toAbsolutePath().toString(),
            List.of(
                new CsvFields("Name", false),
                new CsvFields("Type", false),
                new CsvFields("ID", false)
            )
        );
        initializeFile();
        categories = new ArrayList<>();
        for (Map<String, String> row : parser.load()) {
            categories.add(
                new Category(
                    Integer.parseInt(row.get("ID")),
                    row.get("Name"),
                    row.get("Type")
                )
            );
        }
    }

    List<Category> getAll() {
        return List.copyOf(categories);
    }

    Optional<Category> findById(int id) {
        return categories.stream()
            .filter(category -> category.id == id)
            .findFirst();
    }

    Optional<Category> findByName(String name) {
        return categories.stream()
            .filter(category -> category.name.equals(name))
            .findFirst();
    }

    boolean update(Category updatedCategory) {
        int index = indexOf(updatedCategory.id);
        if (index < 0) return false;

        List<Category> updatedCategories = new ArrayList<>(categories);
        updatedCategories.set(
            index,
            new Category(updatedCategory.id, updatedCategory.name, updatedCategory.type)
        );
        save(updatedCategories);
        categories = updatedCategories;
        return true;
    }

    boolean delete(int id) {
        int index = indexOf(id);
        if (index < 0) return false;

        List<Category> updatedCategories = new ArrayList<>(categories);
        updatedCategories.remove(index);
        save(updatedCategories);
        categories = updatedCategories;
        return true;
    }

    private int indexOf(int id) {
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).id == id) return i;
        }
        return -1;
    }

    private void initializeFile() {
        if (!parser.initCsvFile()) {
            throw new IllegalStateException("Could not initialize " + FILE_NAME);
        }
    }

    private void save(List<Category> records) {
        boolean saved = parser.saveToCsv(
            records.stream()
                .map(category -> Map.of(
                    "Name", category.name,
                    "Type", category.type,
                    "ID", Integer.toString(category.id)
                ))
                .toList()
        );
        if (!saved) throw new IllegalStateException("Could not save " + FILE_NAME);
    }
}
