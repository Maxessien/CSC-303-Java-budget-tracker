package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class BudgetApp extends Application {

    private BudgetTracker budgetTracker;

    @Override
    public void init() {
        budgetTracker = new BudgetTracker();
    }

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/dashboard.fxml"));
        Scene scene = new Scene(loader.load(), 950, 620);

        DashboardController controller = loader.getController();
        controller.setBudgetTracker(budgetTracker);

        stage.setTitle("CSC 303 Budget Tracker");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        if (budgetTracker != null) {
            budgetTracker.budgets.save();
            budgetTracker.categories.save();
            budgetTracker.transactions.save();
            budgetTracker.users.save();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}