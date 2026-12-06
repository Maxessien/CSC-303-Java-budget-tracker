package org.example;

import java.time.LocalDate;

class User {
    int id;
    String name;

    User(int id, String name) {
        this.id = id;
        this.name = name;
    }
}

class Transaction {
    int id;
    String type;
    double amount;
    int categoryId;
    LocalDate date;
    String description;

    Transaction(int id, String type, double amount, int categoryId,
                LocalDate date, String description) {
        this.id = id;
        this.type = type;
        this.amount = amount;
        this.categoryId = categoryId;
        this.date = date;
        this.description = description;
    }
}

class Budget {
    int id;
    int categoryId;
    double amount;
    String period;

    Budget(int id, int categoryId, double amount, String period) {
        this.id = id;
        this.categoryId = categoryId;
        this.amount = amount;
        this.period = period;
    }
}

class Category {
    int id;
    String name;
    String type;

    Category(int id, String name, String type) {
        this.id = id;
        this.name = name;
        this.type = type;
    }
}
