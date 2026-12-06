package org.example;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

class UserList {

    private static final String FILE_NAME = "user.csv";
    private final CsvParser parser;
    private List<User> users;
    private int lastId = 0;

    UserList(Path dataDirectory) {
        parser = new CsvParser(
            dataDirectory.resolve(FILE_NAME).toAbsolutePath().toString(),
            List.of(new CsvFields("Name", false), new CsvFields("ID", false))
        );
        initializeFile();
        users = new ArrayList<>();
        for (Map<String, String> row : parser.load()) {
            int id = Integer.parseInt(row.get("ID"));
            if (id > lastId) lastId = id;
            users.add(new User(id, row.get("Name")));
        }
    }

    List<User> getAll() {
        return List.copyOf(users);
    }

    Optional<User> findById(int id) {
        return users.stream().filter(user -> user.id == id).findFirst();
    }

    void add(User user) {
        lastId++;
        User addedUser = new User(lastId, user.name);
        List<User> updatedUsers = new ArrayList<>(users);
        updatedUsers.add(addedUser);
        save(updatedUsers);
        users = updatedUsers;
    }

    boolean update(User updatedUser) {
        int index = indexOf(updatedUser.id);
        if (index < 0) return false;

        List<User> updatedUsers = new ArrayList<>(users);
        updatedUsers.set(index, new User(updatedUser.id, updatedUser.name));
        save(updatedUsers);
        users = updatedUsers;
        return true;
    }

    boolean delete(int id) {
        int index = indexOf(id);
        if (index < 0) return false;

        List<User> updatedUsers = new ArrayList<>(users);
        updatedUsers.remove(index);
        save(updatedUsers);
        users = updatedUsers;
        return true;
    }

    private int indexOf(int id) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).id == id) return i;
        }
        return -1;
    }

    private void initializeFile() {
        if (!parser.initCsvFile()) {
            throw new IllegalStateException("Could not initialize " + FILE_NAME);
        }
    }

    private void save(List<User> records) {
        boolean saved = parser.saveToCsv(
            records.stream()
                .map(user -> Map.of(
                    "Name", user.name,
                    "ID", Integer.toString(user.id)
                ))
                .toList()
        );
        if (!saved) throw new IllegalStateException("Could not save " + FILE_NAME);
    }
    
    public void save(){
        this.save(this.users);;
    }
}
